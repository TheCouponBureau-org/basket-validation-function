package org.thecouponbureau.validate.basket.Services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpRequest;
import java.util.concurrent.atomic.AtomicInteger;

import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.Test;

public class TcbApiServiceTest {

    @Test
    void classifiesOnlyTransientHttpStatusesAsRetryable() {
        assertTrue(TcbApiService.isRetryableStatusCode(408));
        assertTrue(TcbApiService.isRetryableStatusCode(429));
        assertTrue(TcbApiService.isRetryableStatusCode(500));
        assertTrue(TcbApiService.isRetryableStatusCode(503));

        assertFalse(TcbApiService.isRetryableStatusCode(400));
        assertFalse(TcbApiService.isRetryableStatusCode(401));
        assertFalse(TcbApiService.isRetryableStatusCode(403));
        assertFalse(TcbApiService.isRetryableStatusCode(404));
        assertFalse(TcbApiService.isRetryableStatusCode(600));
    }

    @Test
    void nonRetryableClientErrorIsAttemptedOnce() throws IOException {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(400, requestCount);

        try {
            TcbApiService.TcbApiException exception = assertThrows(
                    TcbApiService.TcbApiException.class,
                    () -> TcbApiService.sendWithRetry(request(server), "test"));

            assertEquals(1, requestCount.get());
            assertEquals(400, exception.getStatusCode());
            assertTrue(exception.getMessage().contains("without retry with HTTP 400"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void serverErrorUsesInitialAttemptAndThreeRetries() throws IOException {
        AtomicInteger requestCount = new AtomicInteger();
        HttpServer server = createServer(503, requestCount);

        try {
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> TcbApiService.sendWithRetry(request(server), "test"));

            assertEquals(4, requestCount.get());
            assertTrue(exception.getMessage().contains("after retries with HTTP 503"));
        } finally {
            server.stop(0);
        }
    }

    private static HttpServer createServer(int statusCode, AtomicInteger requestCount)
            throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/", exchange -> {
            requestCount.incrementAndGet();
            exchange.sendResponseHeaders(statusCode, -1);
            exchange.close();
        });
        server.start();
        return server;
    }

    private static HttpRequest request(HttpServer server) {
        return HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/"))
                .GET()
                .build();
    }
}
