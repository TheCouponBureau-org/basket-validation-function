package org.thecouponbureau.validate.basket.Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

public class TcbCouponRollbackServiceTest {

    private static final String GS1 = "8112007654320000019777852744776501";

    @Test
    void alreadyRolledBackReturnsIdempotentSuccessWithoutRetry() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(
                400,
                "{\"status\":\"error\","
                        + "\"status_code\":\"ALREADY_ROLLED_BACK\","
                        + "\"execution_id\":\"exec-1\","
                        + "\"message\":\"Coupon already rolled back\"}",
                requestCount);

        try {
            JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                    baseUrl(server), "key", "token", List.of(GS1)));
            JSONObject response = responses.getJSONObject(GS1);

            assertEquals(1, requestCount.get());
            assertEquals("success", response.getString("status"));
            assertEquals("ROLLBACK_SUCCESS", response.getString("status_code"));
            assertEquals("Successfully rolled back", response.getString("message"));
            assertEquals(GS1, response.getString("gs1"));
            assertFalse(response.has("execution_id"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void missingDataStringReturnsIdempotentSuccessWithoutRetry() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(
                400,
                "{\"status\":\"error\",\"message\":\"Data string not found\"}",
                requestCount);

        try {
            JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                    baseUrl(server), "key", "token", List.of(GS1)));
            JSONObject response = responses.getJSONObject(GS1);

            assertEquals(1, requestCount.get());
            assertEquals("ROLLBACK_SUCCESS", response.getString("status_code"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void rollbackBadRequestReturnsIdempotentSuccessWithoutInspectingBody() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(
                400,
                "",
                requestCount);

        try {
            JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                    baseUrl(server), "key", "token", List.of(GS1)));
            JSONObject response = responses.getJSONObject(GS1);

            assertEquals(1, requestCount.get());
            assertEquals("success", response.getString("status"));
            assertEquals("ROLLBACK_SUCCESS", response.getString("status_code"));
            assertFalse(response.has("execution_id"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void forbiddenResponseReturnsInvalidAuthWithoutRetry() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(
                403,
                "{\"status\":\"error\",\"message\":\"Forbidden\"}",
                requestCount);

        try {
            JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                    baseUrl(server), "invalid-key", "invalid-token", List.of(GS1)));
            JSONObject response = responses.getJSONObject(GS1);

            assertEquals(1, requestCount.get());
            assertEquals("error", response.getString("status"));
            assertEquals("INVALID_AUTH", response.getString("status_code"));
            assertEquals("Forbidden", response.getString("message"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void expiredTokenBadRequestReturnsInvalidAuthInsteadOfRollbackSuccess() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(
                400,
                "{\"status\":\"error\","
                        + "\"code\":\"UNKNOWN\","
                        + "\"message\":\"TokenExpiredError\","
                        + "\"execution_id\":\"exec-1\","
                        + "\"execution_start_time\":100,"
                        + "\"execution_time_in_ms\":5}",
                requestCount);

        try {
            JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                    baseUrl(server), "key", "expired-token", List.of(GS1)));
            JSONObject response = responses.getJSONObject(GS1);

            assertEquals(1, requestCount.get());
            assertEquals("error", response.getString("status"));
            assertEquals("INVALID_AUTH", response.getString("status_code"));
            assertEquals("TokenExpiredError", response.getString("message"));
            assertFalse(response.has("code"));
            assertFalse(response.has("execution_id"));
            assertFalse(response.has("execution_start_time"));
            assertFalse(response.has("execution_time_in_ms"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void missingAccessKeyReturnsInvalidAuthWithoutHttpRequest() throws Exception {
        JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                "https://example.invalid", null, "token", List.of(GS1)));
        JSONObject response = responses.getJSONObject(GS1);

        assertEquals("error", response.getString("status"));
        assertEquals("INVALID_AUTH", response.getString("status_code"));
        assertEquals("Missing x-api-key.", response.getString("message"));
    }

    @Test
    void missingAccessTokenReturnsInvalidAuthWithoutHttpRequest() throws Exception {
        JSONObject responses = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                "https://example.invalid", "key", " ", List.of(GS1)));
        JSONObject response = responses.getJSONObject(GS1);

        assertEquals("error", response.getString("status"));
        assertEquals("INVALID_AUTH", response.getString("status_code"));
        assertEquals("Missing x-access-token.", response.getString("message"));
    }

    @Test
    void missingCouponReturnsStructuredErrorWithoutHttpRequest() throws Exception {
        String responseJson = TcbCouponRollbackService.rollbackCoupons(
                "https://example.invalid", "key", "token", List.of());
        JSONObject response = new JSONObject(responseJson);

        assertEquals(
                "{\"status\":\"error\",\"message\":\"missing gs1\",\"status_code\":\"MISSING_COUPON\"}",
                responseJson);
        assertEquals("error", response.getString("status"));
        assertEquals("missing gs1", response.getString("message"));
        assertEquals("MISSING_COUPON", response.getString("status_code"));
    }

    @Test
    void blankCouponReturnsJsonInsteadOfThrowing() throws Exception {
        JSONObject response = new JSONObject(TcbCouponRollbackService.rollbackCoupons(
                "https://example.invalid", "key", "token", List.of(" ")));

        assertEquals("error", response.getString("status"));
        assertEquals("MISSING_COUPON", response.getString("status_code"));
    }

    private static HttpServer createServer(
            int statusCode,
            String responseBody,
            AtomicInteger requestCount)
            throws IOException {
        byte[] responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/retailer/rollback/" + GS1, exchange -> {
            requestCount.incrementAndGet();
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(statusCode, responseBytes.length);
            exchange.getResponseBody().write(responseBytes);
            exchange.close();
        });
        server.start();
        return server;
    }

    private static String baseUrl(HttpServer server) {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }
}
