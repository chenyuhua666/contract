package com.contractrisk.agent.ai.splitter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 默认合同切分器：
 * 1. 优先按条款编号切分（第X条、X.X、（X）等格式）
 * 2. 超长段落按 chunkSize 滑动窗口二次切分，保留 overlap 重叠
 */
@Component
public class DefaultContractSplitter implements ContractSplitter {

    @Value("${rag.chunk-size:400}")
    private int chunkSize;

    @Value("${rag.chunk-overlap:50}")
    private int chunkOverlap;

    // 匹配常见合同条款编号：第一条、第1条、1.1、（一）、一、
    private static final Pattern CLAUSE_PATTERN = Pattern.compile(
            "(?m)^\\s*(第[一二三四五六七八九十百\\d]+条|\\d+\\.\\d+|（[一二三四五六七八九十\\d]+）|[一二三四五六七八九十]+、)"
    );

    @Override
    public List<ClauseChunk> split(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return List.of();
        }

        List<ClauseChunk> chunks = new ArrayList<>();
        List<int[]> boundaries = findClauseBoundaries(rawText);

        if (boundaries.size() <= 1) {
            // 没有识别到条款结构，直接滑动窗口切分
            return slidingWindowSplit(rawText, 0, rawText.length(), null);
        }

        int chunkIndex = 0;
        for (int i = 0; i < boundaries.size(); i++) {
            int start = boundaries.get(i)[0];
            int end = (i + 1 < boundaries.size()) ? boundaries.get(i + 1)[0] : rawText.length();
            String clauseNo = boundaries.get(i)[2] == 1
                    ? rawText.substring(boundaries.get(i)[0], boundaries.get(i)[1]).trim()
                    : null;
            String segment = rawText.substring(start, end).trim();

            if (segment.length() <= chunkSize) {
                chunks.add(new ClauseChunk(chunkIndex++, segment, start, end, clauseNo));
            } else {
                // 超长条款二次切分
                List<ClauseChunk> sub = slidingWindowSplit(rawText, start, end, clauseNo);
                for (ClauseChunk c : sub) {
                    c.setIndex(chunkIndex++);
                }
                chunks.addAll(sub);
            }
        }
        return chunks;
    }

    /**
     * 找到所有条款起始位置
     */
    private List<int[]> findClauseBoundaries(String text) {
        List<int[]> boundaries = new ArrayList<>();
        boundaries.add(new int[]{0, 0, 0}); // 文档开头

        Matcher m = CLAUSE_PATTERN.matcher(text);
        while (m.find()) {
            if (m.start() > 0) {
                // [起始位置, 条款号结束位置, 是否有条款号标记]
                boundaries.add(new int[]{m.start(), m.end(), 1});
            }
        }
        return boundaries;
    }

    /**
     * 滑动窗口切分：用于无结构文本或超长段落
     */
    private List<ClauseChunk> slidingWindowSplit(String text, int globalStart, int globalEnd, String clauseNo) {
        List<ClauseChunk> result = new ArrayList<>();
        String segment = text.substring(globalStart, globalEnd);
        int pos = 0;
        int idx = 0;

        while (pos < segment.length()) {
            int end = Math.min(pos + chunkSize, segment.length());
            // 尽量在句号/分号处断开，避免截断语义
            if (end < segment.length()) {
                int breakPoint = findBreakPoint(segment, pos, end);
                if (breakPoint > pos) end = breakPoint;
            }
            String chunk = segment.substring(pos, end).trim();
            if (!chunk.isBlank()) {
                result.add(new ClauseChunk(idx++, chunk,
                        globalStart + pos, globalStart + end, clauseNo));
            }
            pos = end - chunkOverlap;
            if (pos <= 0 || pos >= end) pos = end; // 防止死循环
        }
        return result;
    }

    /**
     * 在 [start, end] 范围内找最后一个句号/分号/换行作为断点
     */
    private int findBreakPoint(String text, int start, int end) {
        for (int i = end - 1; i > start + chunkSize / 2; i--) {
            char c = text.charAt(i);
            if (c == '。' || c == '；' || c == '\n' || c == ';' || c == '.') {
                return i + 1;
            }
        }
        return end;
    }
}
