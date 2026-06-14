package com.yb.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yb.config.AIConfig;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingService {

    private final AIConfig aiConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public EmbeddingService(AIConfig aiConfig) {
        this.aiConfig = aiConfig;
    }

    public List<Double> embed(String text) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("model", aiConfig.getEmbeddingModel());
            body.put("input", text);

            Map<String, String> params = new HashMap<>();
            params.put("text_type", "document");

            body.put("parameters", params);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(aiConfig.getEmbeddingUrl()))
                    .header("Authorization", "Bearer " + aiConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> respMap = objectMapper.readValue(response.body(), Map.class);

            List<Map<String, Object>> data = (List<Map<String, Object>>) respMap.get("data");
            if (data != null && !data.isEmpty()) {
                return (List<Double>) data.get(0).get("embedding");
            }
            throw new RuntimeException("Embedding API returned empty response");
        } catch (Exception e) {
            throw new RuntimeException("Embedding failed: " + e.getMessage(), e);
        }
    }
}
