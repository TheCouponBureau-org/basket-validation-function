package org.thecouponbureau.validate.basket.Services;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TcbCouponRedeemServiceTest {

    @Test
    void chunkGs1sSplitsAtFifteen() {
        List<String> gs1s = new ArrayList<>();
        for (int index = 1; index <= 31; index++) {
            gs1s.add("gs1-" + index);
        }

        List<List<String>> chunks = TcbCouponRedeemService.chunkGs1s(gs1s, 15);

        assertEquals(3, chunks.size());
        assertEquals(15, chunks.get(0).size());
        assertEquals(15, chunks.get(1).size());
        assertEquals(1, chunks.get(2).size());
        assertEquals("gs1-1", chunks.get(0).get(0));
        assertEquals("gs1-16", chunks.get(1).get(0));
        assertEquals("gs1-31", chunks.get(2).get(0));
    }

    @Test
    void mergeRedeemResponsesAggregatesChunkResults() throws Exception {
        String responseOne = "{"
                + "\"status\":\"success\","
                + "\"status_code\":\"FULL_REDEMPTION\","
                + "\"newly_redeemed\":[{\"gs1\":\"a1\",\"master_offer_file\":\"base-a\"}],"
                + "\"already_redeemed\":[{\"gs1\":\"a0\"}],"
                + "\"expired\":[],"
                + "\"total_gs1s_processed\":1,"
                + "\"message\":\"Redeemed 1 gs1(s)\","
                + "\"emailDomain\":\"test.example.org\","
                + "\"master_offer_files\":{\"base-a\":{\"primary_purchase_requirements\":1}},"
                + "\"execution_id\":\"exec-1\","
                + "\"execution_time_in_ms\":25,"
                + "\"execution_start_time\":100,"
                + "\"event_timestamp\":200"
                + "}";

        String responseTwo = "{"
                + "\"status\":\"success\","
                + "\"status_code\":\"FULL_REDEMPTION\","
                + "\"newly_redeemed\":["
                + "{\"gs1\":\"b1\",\"master_offer_file\":\"base-b\"},"
                + "{\"gs1\":\"b2\",\"master_offer_file\":\"base-b\"}],"
                + "\"already_redeemed\":[{\"gs1\":\"b0\"}],"
                + "\"expired\":[{\"gs1\":\"expired-1\"}],"
                + "\"total_gs1s_processed\":2,"
                + "\"message\":\"Redeemed 2 gs1(s)\","
                + "\"emailDomain\":\"test.example.org\","
                + "\"master_offer_files\":{\"base-b\":{\"primary_purchase_requirements\":2}},"
                + "\"execution_id\":\"exec-2\","
                + "\"execution_time_in_ms\":40,"
                + "\"execution_start_time\":110,"
                + "\"event_timestamp\":250"
                + "}";

        JSONObject merged = new JSONObject(
                TcbCouponRedeemService.mergeRedeemResponses(List.of(responseOne, responseTwo)));

        assertEquals("success", merged.getString("status"));
        assertEquals("FULL_REDEMPTION", merged.getString("status_code"));
        assertEquals(3, merged.getInt("total_gs1s_processed"));
        assertEquals(65, merged.getLong("execution_time_in_ms"));
        assertEquals(100, merged.getLong("execution_start_time"));
        assertEquals(250, merged.getLong("event_timestamp"));
        assertEquals("test.example.org", merged.getString("emailDomain"));

        JSONArray newlyRedeemed = merged.getJSONArray("newly_redeemed");
        assertEquals(3, newlyRedeemed.length());
        assertEquals("a1", newlyRedeemed.getJSONObject(0).getString("gs1"));
        assertEquals("b1", newlyRedeemed.getJSONObject(1).getString("gs1"));
        assertEquals("b2", newlyRedeemed.getJSONObject(2).getString("gs1"));

        JSONArray alreadyRedeemed = merged.getJSONArray("already_redeemed");
        assertEquals(2, alreadyRedeemed.length());
        assertEquals("a0", alreadyRedeemed.getJSONObject(0).getString("gs1"));
        assertEquals("b0", alreadyRedeemed.getJSONObject(1).getString("gs1"));

        JSONArray expired = merged.getJSONArray("expired");
        assertEquals(1, expired.length());
        assertEquals("expired-1", expired.getJSONObject(0).getString("gs1"));

        JSONObject masterOfferFiles = merged.getJSONObject("master_offer_files");
        assertTrue(masterOfferFiles.has("base-a"));
        assertTrue(masterOfferFiles.has("base-b"));

        assertFalse(merged.has("execution_id"));
        JSONArray executionIds = merged.getJSONArray("execution_ids");
        assertEquals(2, executionIds.length());
        assertEquals("exec-1", executionIds.getString(0));
        assertEquals("exec-2", executionIds.getString(1));
    }

    @Test
    void noRedemptionResponseIncludesEmptyClassificationArrays() throws Exception {
        String tcbResponse = "{"
                + "\"status\":\"error\","
                + "\"status_code\":\"NO_REDEMPTION\","
                + "\"newly_redeemed\":[],"
                + "\"total_gs1s_processed\":1,"
                + "\"message\":\"Redeemed 0 gs1(s)\","
                + "\"master_offer_files\":{}"
                + "}";

        JSONObject merged = new JSONObject(
                TcbCouponRedeemService.mergeRedeemResponses(List.of(tcbResponse)));

        assertEquals(0, merged.getJSONArray("newly_redeemed").length());
        assertEquals(0, merged.getJSONArray("already_redeemed").length());
        assertEquals(0, merged.getJSONArray("expired").length());
    }

    @Test
    void forbiddenResponseReturnsInvalidAuthWithoutRetry() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createErrorServer(
                403,
                "{\"status\":\"error\",\"message\":\"Forbidden\"}",
                requestCount);

        try {
            String response = TcbCouponRedeemService.redeemCoupons(
                    baseUrl(server),
                    "invalid-key",
                    "invalid-token",
                    List.of("8112007654320000019777529134616546"));

            JSONObject error = new JSONObject(response);
            assertEquals(1, requestCount.get());
            assertEquals("error", error.getString("status"));
            assertEquals("INVALID_AUTH", error.getString("status_code"));
            assertEquals("Forbidden", error.getString("message"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void forbiddenMessageIsInvalidAuthForAnotherClientError() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createErrorServer(
                401,
                "{\"message\":\"Forbidden\"}",
                requestCount);

        try {
            JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                    baseUrl(server),
                    "invalid-key",
                    "invalid-token",
                    List.of("8112007654320000019777529134616546")));

            assertEquals(1, requestCount.get());
            assertEquals("error", error.getString("status"));
            assertEquals("INVALID_AUTH", error.getString("status_code"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void expiredTokenBadRequestReturnsInvalidAuthWithoutRetry() throws Exception {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createErrorServer(
                400,
                "{\"status\":\"error\","
                        + "\"code\":\"UNKNOWN\","
                        + "\"message\":\"TokenExpiredError\","
                        + "\"execution_id\":\"exec-1\","
                        + "\"execution_start_time\":100,"
                        + "\"execution_time_in_ms\":5}",
                requestCount);

        try {
            JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                    baseUrl(server),
                    "key",
                    "expired-token",
                    List.of("8112007654320000019777529134616546")));

            assertEquals(1, requestCount.get());
            assertEquals("error", error.getString("status"));
            assertEquals("INVALID_AUTH", error.getString("status_code"));
            assertEquals("TokenExpiredError", error.getString("message"));
            assertFalse(error.has("code"));
            assertFalse(error.has("execution_id"));
            assertFalse(error.has("execution_start_time"));
            assertFalse(error.has("execution_time_in_ms"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void missingAccessKeyReturnsInvalidAuthWithoutHttpRequest() throws Exception {
        JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                "https://example.invalid",
                null,
                "token",
                List.of("8112007654320000019777529134616546")));

        assertEquals("error", error.getString("status"));
        assertEquals("INVALID_AUTH", error.getString("status_code"));
        assertEquals("Missing x-api-key.", error.getString("message"));
    }

    @Test
    void missingAccessTokenReturnsInvalidAuthWithoutHttpRequest() throws Exception {
        JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                "https://example.invalid",
                "key",
                " ",
                List.of("8112007654320000019777529134616546")));

        assertEquals("error", error.getString("status"));
        assertEquals("INVALID_AUTH", error.getString("status_code"));
        assertEquals("Missing x-access-token.", error.getString("message"));
    }

    @Test
    void missingCouponReturnsStructuredErrorWithoutHttpRequest() throws Exception {
        JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                "https://example.invalid",
                "key",
                "token",
                List.of()));

        assertEquals("error", error.getString("status"));
        assertEquals("missing gs1", error.getString("message"));
        assertEquals("MISSING_COUPON", error.getString("status_code"));
    }

    @Test
    void blankCouponReturnsStructuredErrorWithoutHttpRequest() throws Exception {
        JSONObject error = new JSONObject(TcbCouponRedeemService.redeemCoupons(
                "https://example.invalid",
                "key",
                "token",
                List.of(" ")));

        assertEquals("MISSING_COUPON", error.getString("status_code"));
    }

    private static HttpServer createErrorServer(
            int statusCode,
            String responseBody,
            AtomicInteger requestCount) throws IOException {

        byte[] responseBytes = responseBody.getBytes(StandardCharsets.UTF_8);
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/retailer/redeem", exchange -> {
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
