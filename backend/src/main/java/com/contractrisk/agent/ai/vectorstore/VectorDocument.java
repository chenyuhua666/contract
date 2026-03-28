package com.contractrisk.agent.ai.vectorstore;

import lombok.Data;

/**
 * 向量存储中的文档单元
 */
@Data
public class VectorDocument {

    /** 文档唯一ID */
    private String id;

    /** 文档内容 */
    private String content;

    /** 来源（如：合同法第X条） */
    private String source;

    /** 分类（如：违约责任） */
    private String category;

    /** 向量 */
    private float[] embedding;

    public VectorDocument(String id, String content, String source, String category, float[] embedding) {
        this.id = id;
        this.content = content;
        this.source = source;
        this.category = category;
        this.embedding = embedding;
    }
}
