package com.contractrisk.agent.ai.embedding;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * OpenAI兼容的向量化实现（支持OpenAI / 通义千问 / 其他兼容接口）
 */
@Slf4j
public class OpenAiEmbeddingService implements EmbeddingService {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String baseUrl;
    private final String model;

    public OpenAiEmbeddingService(OkHttpClient httpClient, ObjectMapper objectMapper,
                                   String apiKey, String baseUrl, String model) {
        this.httpClient = httpClient;
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.baseUrl = baseUrl;
        this.model = model;
    }

    @Override
    public float[] embed(String text) {
        return embedBatch(List.of(text)).get(0);
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        try {
            String body = objectMapper.writeValueAsString(Map.of(
                    "model", model,
                    "input", texts
            ));
            Request request = new Request.Builder()
                    .url(baseUrl + "/embeddings")
                    .header("Authorization", "Bearer " + apiKey)
                    .post(RequestBody.create(body, JSON))
                    .build();

            try (Response response = httpClient.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    System.out.println("当前使用的 Key 是: " + apiKey);
                    throw new RuntimeException("Embedding API调用失败: " + response.code());
                }
                JsonNode root = objectMapper.readTree(response.body().string());
                JsonNode data = root.get("data");
                List<float[]> result = new ArrayList<>();
                for (JsonNode item : data) {
                    JsonNode embeddingNode = item.get("embedding");
                    float[] vector = new float[embeddingNode.size()];
                    for (int i = 0; i < embeddingNode.size(); i++) {
                        vector[i] = (float) embeddingNode.get(i).asDouble();
                    }
                    result.add(vector);
                }
                return result;
            }
        } catch (IOException e) {
            throw new RuntimeException("Embedding请求失败", e);
        }
    }
}
