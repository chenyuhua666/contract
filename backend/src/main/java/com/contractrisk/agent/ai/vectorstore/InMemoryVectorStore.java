package com.contractrisk.agent.ai.vectorstore;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 内存向量存储：基于余弦相似度的暴力检索
 * 适用于知识库规模 < 10万条的场景
 * 生产环境可替换为 Milvus / pgvector 实现
 */
@Slf4j
@Component
public class InMemoryVectorStore implements VectorStore {

    private final List<VectorDocument> store = new CopyOnWriteArrayList<>();

    @Override
    public void add(VectorDocument document) {
        store.add(document);
    }

    @Override
    public void addAll(List<VectorDocument> documents) {
        store.addAll(documents);
    }

    @Override
    public List<VectorDocument> search(float[] queryEmbedding, int topK) {
        if (store.isEmpty()) {
            log.warn("向量库为空，返回空结果");
            return List.of();
        }

        // 计算所有文档与查询向量的余弦相似度，取TopK
        return store.stream()
                .map(doc -> new ScoredDoc(doc, cosineSimilarity(queryEmbedding, doc.getEmbedding())))
                .sorted(Comparator.comparingDouble(ScoredDoc::score).reversed())
                .limit(topK)
                .map(ScoredDoc::doc)
                .toList();
    }

    @Override
    public void clear() {
        store.clear();
    }

    @Override
    public int size() {
        return store.size();
    }

    /**
     * 余弦相似度：两个L2归一化向量的点积即为余弦相似度
     */
    private float cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) return 0f;
        float dot = 0f;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
        }
        return dot;
    }

    private record ScoredDoc(VectorDocument doc, float score) {}
}
