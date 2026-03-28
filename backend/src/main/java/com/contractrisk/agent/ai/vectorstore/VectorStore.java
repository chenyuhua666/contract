package com.contractrisk.agent.ai.vectorstore;

import java.util.List;

/**
 * 向量存储接口：支持写入和相似度检索
 */
public interface VectorStore {

    /** 添加文档（含向量） */
    void add(VectorDocument document);

    /** 批量添加 */
    void addAll(List<VectorDocument> documents);

    /**
     * 相似度检索
     *
     * @param queryEmbedding 查询向量
     * @param topK           返回最相似的K条
     * @return 按相似度降序排列的文档列表
     */
    List<VectorDocument> search(float[] queryEmbedding, int topK);

    /** 清空所有文档 */
    void clear();

    int size();
}
