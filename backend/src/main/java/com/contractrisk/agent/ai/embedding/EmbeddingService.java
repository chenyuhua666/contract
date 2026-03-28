package com.contractrisk.agent.ai.embedding;

import java.util.List;

/**
 * 向量化服务接口：将文本转换为浮点向量
 */
public interface EmbeddingService {

    /**
     * 单条文本向量化
     */
    float[] embed(String text);

    /**
     * 批量向量化
     */
    List<float[]> embedBatch(List<String> texts);
}
