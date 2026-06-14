package com.yb.service;

import com.yb.entity.PolicyDocumentEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RAGService {

    private static final String COLLECTION_NAME = "scholarship_policies";
    private static final int CHUNK_SIZE = 500;
    private static final int TOP_K = 3;

    private final EmbeddingService embeddingService;
    private final ChromaDBService chromaDBService;
    private final PolicyDocumentService policyDocumentService;

    public RAGService(EmbeddingService embeddingService, ChromaDBService chromaDBService,
                      PolicyDocumentService policyDocumentService) {
        this.embeddingService = embeddingService;
        this.chromaDBService = chromaDBService;
        this.policyDocumentService = policyDocumentService;
    }

    public void syncAllPolicies() {
        if (!chromaDBService.collectionExists(COLLECTION_NAME)) {
            chromaDBService.createCollection(COLLECTION_NAME);
        }

        List<PolicyDocumentEntity> docs = policyDocumentService.getActiveDocuments();
        List<String> ids = new ArrayList<>();
        List<List<Double>> embeddings = new ArrayList<>();
        List<String> documents = new ArrayList<>();
        List<Map<String, String>> metadatas = new ArrayList<>();

        int chunkIdx = 0;
        for (PolicyDocumentEntity doc : docs) {
            List<String> chunks = chunkText(doc.getContent(), CHUNK_SIZE);
            for (int i = 0; i < chunks.size(); i++) {
                String chunkId = doc.getId() + "_" + i;
                ids.add(chunkId);
                embeddings.add(embeddingService.embed(chunks.get(i)));
                documents.add(chunks.get(i));

                Map<String, String> meta = new HashMap<>();
                meta.put("document_id", doc.getId().toString());
                meta.put("title", doc.getTitle());
                meta.put("category", doc.getCategory() != null ? doc.getCategory() : "");
                meta.put("chunk_index", String.valueOf(i));
                metadatas.add(meta);
                chunkIdx++;
            }
        }

        if (!ids.isEmpty()) {
            chromaDBService.upsertDocuments(COLLECTION_NAME, ids, embeddings, documents, metadatas);
        }
    }

    public String searchContext(String query) {
        try {
            List<Double> queryEmbedding = embeddingService.embed(query);
            List<Map<String, Object>> results = chromaDBService.query(COLLECTION_NAME, queryEmbedding, TOP_K);

            if (results.isEmpty()) {
                return "";
            }

            return results.stream()
                    .map(r -> {
                        Map<String, String> meta = (Map<String, String>) r.get("metadata");
                        String title = meta != null ? meta.getOrDefault("title", "") : "";
                        return "【" + title + "】" + r.get("document");
                    })
                    .collect(Collectors.joining("\n\n"));
        } catch (Exception e) {
            // ChromaDB not available - fallback to keyword matching in DB
            return fallbackSearch(query);
        }
    }

    private String fallbackSearch(String query) {
        try {
            List<PolicyDocumentEntity> docs = policyDocumentService.getActiveDocuments();
            if (docs.isEmpty()) return "";

            StringBuilder context = new StringBuilder();
            for (PolicyDocumentEntity doc : docs) {
                // Simple keyword match
                String title = doc.getTitle();
                String content = doc.getContent();
                boolean titleMatch = title != null && containsAny(title, query);
                boolean contentMatch = content != null && containsAny(content, query);

                if (titleMatch || contentMatch) {
                    String snippet = content != null && content.length() > 300
                            ? content.substring(0, 300) + "..."
                            : content;
                    context.append("【").append(title).append("】").append(snippet).append("\n\n");
                    if (context.length() > 2000) break; // limit context size
                }
            }
            return context.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private boolean containsAny(String text, String query) {
        String lower = text.toLowerCase();
        // Split query into keywords and match
        for (String keyword : query.split("[\\s，,。？?！!]+")) {
            if (keyword.length() >= 2 && lower.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private List<String> chunkText(String text, int size) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isEmpty()) return chunks;
        for (int i = 0; i < text.length(); i += size) {
            int end = Math.min(i + size, text.length());
            chunks.add(text.substring(i, end));
        }
        return chunks;
    }
}
