package com.yb.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

@Service
public class ChromaDBService {

    @Value("${chromadb.url:http://localhost:8000}")
    private String chromaUrl;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    private String apiBase() {
        return chromaUrl + "/api/v2/tenants/default/databases/default";
    }

    public boolean collectionExists(String collectionName) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiBase() + "/collections/" + collectionName))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            return false;
        }
    }

    public void createCollection(String collectionName) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("name", collectionName);
            body.put("metadata", Map.of("description", "Policy documents for RAG"));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiBase() + "/collections"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> resp = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("ChromaDB create collection failed: " + resp.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to create ChromaDB collection: " + e.getMessage(), e);
        }
    }

    public void upsertDocuments(String collectionName, List<String> ids, List<List<Double>> embeddings,
                                 List<String> documents, List<Map<String, String>> metadatas) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("ids", ids);
            body.put("embeddings", embeddings);
            body.put("documents", documents);
            body.put("metadatas", metadatas);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiBase() + "/collections/" + collectionName + "/upsert"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();
            HttpResponse<String> resp = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() >= 400) {
                throw new RuntimeException("ChromaDB upsert failed: " + resp.body());
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to upsert documents: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> query(String collectionName, List<Double> queryEmbedding, int topK) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("query_embeddings", List.of(queryEmbedding));
            body.put("n_results", topK);
            body.put("include", List.of("documents", "metadatas", "distances"));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiBase() + "/collections/" + collectionName + "/query"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body)))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            Map<String, Object> result = objectMapper.readValue(response.body(), new TypeReference<>() {});

            List<Map<String, Object>> results = new ArrayList<>();
            List<List<String>> documents = (List<List<String>>) result.get("documents");
            List<List<Map<String, String>>> metadatas = (List<List<Map<String, String>>>) result.get("metadatas");
            List<List<Double>> distances = (List<List<Double>>) result.get("distances");

            if (documents != null && !documents.isEmpty()) {
                List<String> docs = documents.get(0);
                List<Map<String, String>> metas = metadatas != null ? metadatas.get(0) : Collections.nCopies(docs.size(), Map.of());
                List<Double> dists = distances != null ? distances.get(0) : Collections.nCopies(docs.size(), 0.0);

                for (int i = 0; i < docs.size(); i++) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("document", docs.get(i));
                    item.put("metadata", metas.get(i));
                    item.put("distance", dists.get(i));
                    results.add(item);
                }
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException("ChromaDB query failed: " + e.getMessage(), e);
        }
    }
}
