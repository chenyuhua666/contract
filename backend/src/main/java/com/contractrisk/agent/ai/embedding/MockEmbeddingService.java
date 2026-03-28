package com.contractrisk.agent.ai.embedding;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Mock向量化实现：用随机向量模拟，用于开发和测试
 * 维度固定为 1536（与 text-embedding-3-small 一致）
 */
@Slf4j
public class MockEmbeddingService implements EmbeddingService {

    private static final int DIMENSION = 1536;
    private final Random random = new Random(42); // 固定seed保证可重复

    @Override
    public float[] embed(String text) {
        log.debug("[Mock] embedding text length={}", text.length());
        // 基于文本hashCode生成伪确定性向量，相似文本有一定相似度
        float[] vector = new float[DIMENSION];
        int seed = text.hashCode();
        Random r = new Random(seed);
        float norm = 0f;
        for (int i = 0; i < DIMENSION; i++) {
            vector[i] = r.nextFloat() * 2 - 1;
            norm += vector[i] * vector[i];
        }
        // L2归一化
        norm = (float) Math.sqrt(norm);
        for (int i = 0; i < DIMENSION; i++) {
            vector[i] /= norm;
        }
        return vector;
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        List<float[]> result = new ArrayList<>();
        for (String text : texts) {
            result.add(embed(text));
        }
        return result;
    }
}
