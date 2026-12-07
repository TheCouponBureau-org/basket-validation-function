package org.thecouponbureau.validate.basket.Services;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class TcbCouponRollbackService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static Map<String, String> rollbackCoupons(
            String baseUrl,
            String accessKey,
            String accessToken,
            List<String> gs1s) {
        return rollbackCoupons(baseUrl, accessKey, accessToken, gs1s, null);
    }

    public static Map<String, String> rollbackCoupons(
            String baseUrl,
            String accessKey,
            String accessToken,
            List<String> gs1s,
            String mode) {

        validateRequestInputs(baseUrl, gs1s);

        if (isBlank(accessKey)) {
            return invalidAuthResponses(gs1s, "Missing x-api-key.");
        }
        if (isBlank(accessToken)) {
            return invalidAuthResponses(gs1s, "Missing x-access-token.");
        }

        String requestMode = TcbMode.normalize(mode);

        List<CompletableFuture<Map.Entry<String, String>>> futures = new ArrayList<>();

        for (String gs1 : gs1s) {
            futures.add(rollbackCouponAsync(baseUrl, accessKey, accessToken, gs1, requestMode));
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        Map<String, String> rollbackResponses = new LinkedHashMap<>();

        for (CompletableFuture<Map.Entry<String, String>> future : futures) {
            Map.Entry<String, String> entry = future.join();
            rollbackResponses.put(entry.getKey(), entry.getValue());
        }

        return rollbackResponses;
    }

    private static CompletableFuture<Map.Entry<String, String>> rollbackCouponAsync(
            String baseUrl,
            String accessKey,
            String accessToken,
            String gs1,
            String mode) {

        if (isBlank(gs1)) {
            throw new IllegalArgumentException("GS1 cannot be blank for rollback.");
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(java.net.URI.create(
                        normalizeBaseUrl(baseUrl)
                                + "/" + mode + "/rollback/"
                                + URLEncoder.encode(gs1, StandardCharsets.UTF_8)))
                .build();

        HttpRequest deleteRequest = TcbApiService.buildDeleteRequest(
                request.uri().toString(),
                accessKey,
                accessToken);

        return CompletableFuture.supplyAsync(() -> {
                    try {
                        HttpResponse<String> response =
                                TcbApiService.sendWithRetry(
                                        deleteRequest,
                                        mode + "/rollback/" + gs1);
                        return Map.entry(gs1, response.body());
                    } catch (TcbApiService.TcbApiException exception) {
                        if (isIdempotentRollbackResult(exception)) {
                            return Map.entry(gs1, rollbackSuccessResponse(gs1));
                        }
                        if (isInvalidAuthResult(exception)) {
                            return Map.entry(gs1, invalidAuthResponse(exception));
                        }
                        throw exception;
                    }
                })
                .exceptionally(exception -> {
                    throw new CompletionException(
                            new IllegalStateException(
                                    "Unable to rollback coupon for gs1 " + gs1,
                                    exception));
                });
    }

    private static boolean isIdempotentRollbackResult(
            TcbApiService.TcbApiException exception) {

        if (exception.getStatusCode() != 400 || exception.getResponseBody() == null) {
            return false;
        }

        String response = exception.getResponseBody().toLowerCase(Locale.ROOT);
        boolean alreadyRolledBack = response.contains("already rolled back")
                || response.contains("already rolledback")
                || response.contains("previously rolled back");
        boolean dataStringNotFound = response.contains("data string")
                && (response.contains("not found")
                        || response.contains("does not exist"));

        return alreadyRolledBack || dataStringNotFound;
    }

    private static String rollbackSuccessResponse(String gs1) {

        ObjectNode response = MAPPER.createObjectNode();
        response.put("status", "success");
        response.put("gs1", gs1);
        response.put("status_code", "ROLLBACK_SUCCESS");
        response.put("message", "Successfully rolled back");
        return response.toString();
    }

    private static boolean isInvalidAuthResult(TcbApiService.TcbApiException exception) {
        if (exception.getStatusCode() == 403) {
            return true;
        }

        String responseBody = exception.getResponseBody();
        return responseBody != null
                && responseBody.toLowerCase(Locale.ROOT).contains("forbidden");
    }

    private static String invalidAuthResponse(TcbApiService.TcbApiException exception) {
        ObjectNode response = parseErrorResponse(exception.getResponseBody());
        response.put("status", "error");
        if (!response.hasNonNull("message")) {
            response.put("message", "Forbidden");
        }
        response.put("status_code", "INVALID_AUTH");
        return response.toString();
    }

    private static Map<String, String> invalidAuthResponses(
            List<String> gs1s,
            String message) {

        String response = invalidAuthResponse(message);
        Map<String, String> responses = new LinkedHashMap<>();
        for (String gs1 : gs1s) {
            responses.put(gs1, response);
        }
        return responses;
    }

    private static String invalidAuthResponse(String message) {
        ObjectNode response = MAPPER.createObjectNode();
        response.put("status", "error");
        response.put("message", message);
        response.put("status_code", "INVALID_AUTH");
        return response.toString();
    }

    private static ObjectNode parseErrorResponse(String responseBody) {
        if (responseBody != null && !responseBody.isBlank()) {
            try {
                JsonNode parsed = MAPPER.readTree(responseBody);
                if (parsed != null && parsed.isObject()) {
                    return (ObjectNode) parsed;
                }
            } catch (IOException ignored) {
            }
        }

        return MAPPER.createObjectNode();
    }

    private static void validateRequestInputs(
            String baseUrl,
            List<String> gs1s) {

        if (isBlank(baseUrl)) {
            throw new IllegalArgumentException("TCB rollback requires baseUrl.");
        }

        if (gs1s == null || gs1s.isEmpty()) {
            throw new IllegalArgumentException("At least one gs1 is required for coupon rollback.");
        }
    }

    private static String normalizeBaseUrl(String baseUrl) {
        if (baseUrl.endsWith("/")) {
            return baseUrl.substring(0, baseUrl.length() - 1);
        }

        return baseUrl;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
