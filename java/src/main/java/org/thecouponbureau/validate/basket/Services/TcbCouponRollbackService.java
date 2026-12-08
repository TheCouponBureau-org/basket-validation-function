package org.thecouponbureau.validate.basket.Services;

import java.io.IOException;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public class TcbCouponRollbackService {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    public static String rollbackCoupons(
            String baseUrl,
            String accessKey,
            String accessToken,
            List<String> gs1s) {
        return rollbackCoupons(baseUrl, accessKey, accessToken, gs1s, null);
    }

    public static String rollbackCoupons(
            String baseUrl,
            String accessKey,
            String accessToken,
            List<String> gs1s,
            String mode) {

        if (hasMissingGs1(gs1s)) {
            return missingCouponResponse();
        }

        validateRequestInputs(baseUrl);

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

        ObjectNode rollbackResponses = MAPPER.createObjectNode();

        for (CompletableFuture<Map.Entry<String, String>> future : futures) {
            Map.Entry<String, String> entry = future.join();
            rollbackResponses.set(entry.getKey(), parseResponse(entry.getValue()));
        }

        return rollbackResponses.toString();
    }

    private static CompletableFuture<Map.Entry<String, String>> rollbackCouponAsync(
            String baseUrl,
            String accessKey,
            String accessToken,
            String gs1,
            String mode) {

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
                        if (TcbApiService.isAuthenticationFailure(exception)) {
                            return Map.entry(gs1, invalidAuthResponse(exception));
                        }
                        if (isIdempotentRollbackResult(exception)) {
                            return Map.entry(gs1, rollbackSuccessResponse(gs1));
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
        return exception.getStatusCode() == 400;
    }

    private static String rollbackSuccessResponse(String gs1) {

        ObjectNode response = MAPPER.createObjectNode();
        response.put("status", "success");
        response.put("gs1", gs1);
        response.put("status_code", "ROLLBACK_SUCCESS");
        response.put("message", "Successfully rolled back");
        return response.toString();
    }

    private static String invalidAuthResponse(TcbApiService.TcbApiException exception) {
        return invalidAuthResponse(extractErrorMessage(exception.getResponseBody()));
    }

    private static String invalidAuthResponses(
            List<String> gs1s,
            String message) {

        JsonNode response = parseResponse(invalidAuthResponse(message));
        ObjectNode responses = MAPPER.createObjectNode();
        for (String gs1 : gs1s) {
            responses.set(gs1, response);
        }
        return responses.toString();
    }

    private static String invalidAuthResponse(String message) {
        ObjectNode response = MAPPER.createObjectNode();
        response.put("status", "error");
        response.put("message", message);
        response.put("status_code", "INVALID_AUTH");
        return response.toString();
    }

    private static String missingCouponResponse() {
        ObjectNode response = MAPPER.createObjectNode();
        response.put("status", "error");
        response.put("message", "missing gs1");
        response.put("status_code", "MISSING_COUPON");
        return response.toString();
    }

    private static JsonNode parseResponse(String responseBody) {
        try {
            return MAPPER.readTree(responseBody);
        } catch (IOException exception) {
            return MAPPER.getNodeFactory().textNode(responseBody);
        }
    }

    private static String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return "Authentication failed.";
        }

        try {
            JsonNode parsed = MAPPER.readTree(responseBody);
            if (parsed != null && parsed.isObject() && parsed.hasNonNull("message")) {
                return parsed.get("message").asText();
            }
        } catch (IOException ignored) {
        }

        return responseBody;
    }

    private static void validateRequestInputs(String baseUrl) {

        if (isBlank(baseUrl)) {
            throw new IllegalArgumentException("TCB rollback requires baseUrl.");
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

    private static boolean hasMissingGs1(List<String> gs1s) {
        return gs1s == null
                || gs1s.isEmpty()
                || gs1s.stream().anyMatch(TcbCouponRollbackService::isBlank);
    }
}
