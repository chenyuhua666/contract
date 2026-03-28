package com.contractrisk.agent.ai.splitter;

import java.util.List;

/**
 * 合同文本切分器接口
 */
public interface ContractSplitter {

    /**
     * 将合同原文切分为条款切片列表
     *
     * @param rawText 合同原始文本
     * @return 切片列表，保留位置信息
     */
    List<ClauseChunk> split(String rawText);
}
