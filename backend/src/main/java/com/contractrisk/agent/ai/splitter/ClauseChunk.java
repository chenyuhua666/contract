package com.contractrisk.agent.ai.splitter;

import lombok.Data;

/**
 * 合同条款切片：切分后的最小处理单元
 */
@Data
public class ClauseChunk {

    /** 切片序号（从0开始） */
    private int index;

    /** 切片文本内容 */
    private String text;

    /** 在原文中的起始字符位置 */
    private int startOffset;

    /** 在原文中的结束字符位置 */
    private int endOffset;

    /** 所属段落编号（如果能识别） */
    private String clauseNo;

    public ClauseChunk(int index, String text, int startOffset, int endOffset, String clauseNo) {
        this.index = index;
        this.text = text;
        this.startOffset = startOffset;
        this.endOffset = endOffset;
        this.clauseNo = clauseNo;
    }
}
