package org.thecouponbureau.validate.basket.Services;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;

public class TcbApiService {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final long[] RETRY_BACKOFF_MS = new long[] {50L, 100L, 200L};

    private TcbApiService() {
    }

    /**
     * Executes a TCB HTTP request with shared retry handling.
     *
     * <p>The SDK retries network failures, HTTP 408, HTTP 429, and HTTP 5xx
     * responses up to three times after the initial attempt. Retry backoffs are
     * 50ms, 100ms, and 200ms. Other HTTP 4xx responses fail immediately because
     * repeating the same request cannot normally correct the client error.
     */
    public static HttpResponse<String> sendWithRetry(
            HttpRequest request,
            String operationName) {

        int attempts = RETRY_BACKOFF_MS.length + 1;
        Exception lastException = null;
        int lastStatusCode = -1;

        for (int attempt = 0; attempt < attempts; attempt++) {
            try {
                HttpResponse<String> response =
                        HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    return response;
                }

                lastStatusCode = response.statusCode();
                lastException = null;

                if (!isRetryableStatusCode(lastStatusCode)) {
                    throw httpFailure(
                            operationName,
                            lastStatusCode,
                            response.body(),
                            false);
                }

            } catch (IOException exception) {
                lastException = exception;
                lastStatusCode = -1;
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException(
                        "Interrupted during TCB API call for " + operationName + ".", exception);
            }

            if (attempt < RETRY_BACKOFF_MS.length) {
                sleep(RETRY_BACKOFF_MS[attempt], operationName);
            }
        }

        if (lastException != null) {
            throw new IllegalStateException(
                    "TCB API call failed for " + operationName + " after retries.",
                    lastException);
        }

        throw httpFailure(operationName, lastStatusCode, null, true);
    }

    public static HttpRequest buildPostJsonRequest(
            String url,
            String accessKey,
            String accessToken,
            String requestBody) {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("x-api-key", accessKey);

        if (accessToken != null) {
            builder.header("x-access-token", accessToken);
        }

        return builder.POST(HttpRequest.BodyPublishers.ofString(requestBody)).build();
    }

    public static HttpRequest buildDeleteRequest(
            String url,
            String accessKey,
            String accessToken) {

        return HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .header("x-api-key", accessKey)
                .header("x-access-token", accessToken)
                .DELETE()
                .build();
    }

    private static void sleep(long millis, String operationName) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Interrupted during retry backoff for " + operationName + ".", exception);
        }
    }

    static boolean isRetryableStatusCode(int statusCode) {
        return statusCode == 408
                || statusCode == 429
                || (statusCode >= 500 && statusCode <= 599);
    }

    static boolean isAuthenticationFailure(TcbApiException exception) {
        if (exception == null) {
            return false;
        }

        if (exception.getStatusCode() == 401 || exception.getStatusCode() == 403) {
            return true;
        }

        String responseBody = exception.getResponseBody();
        if (responseBody == null) {
            return false;
        }

        String normalizedBody = responseBody.toLowerCase(Locale.ROOT);
        return normalizedBody.contains("forbidden")
                || normalizedBody.contains("unauthorized")
                || (normalizedBody.contains("token")
                        && (normalizedBody.contains("expired")
                                || normalizedBody.contains("invalid")))
                || normalizedBody.contains("invalid access key")
                || normalizedBody.contains("invalid api key");
    }

    private static TcbApiException httpFailure(
            String operationName,
            int statusCode,
            String responseBody,
            boolean retriesExhausted) {

        String retryDescription = retriesExhausted
                ? " after retries"
                : " without retry";

        return new TcbApiException(
                "TCB API call failed for " + operationName
                        + retryDescription
                        + " with HTTP " + statusCode,
                statusCode,
                responseBody);
    }

    /**
     * Preserves a non-success TCB HTTP response for operation-specific handling.
     */
    public static class TcbApiException extends IllegalStateException {
        private final int statusCode;
        private final String responseBody;

        private TcbApiException(
                String message,
                int statusCode,
                String responseBody) {
            super(message);
            this.statusCode = statusCode;
            this.responseBody = responseBody;
        }

        public int getStatusCode() {
            return statusCode;
        }

        public String getResponseBody() {
            return responseBody;
        }
    }
}
