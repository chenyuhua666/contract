package com.contractrisk.agent.module.contract.service;

import com.contractrisk.agent.module.contract.entity.Contract;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

/**
 * 合同文件解析器：支持PDF、Word、图片OCR
 */
@Slf4j
@Service
public class ContractParserService {

    // 图片类型
    private static final Pattern IMAGE_PATTERN = Pattern.compile("\\.(png|jpg|jpeg)$", Pattern.CASE_INSENSITIVE);

    /**
     * 解析合同文件，返回纯文本
     *
     * @param contract 合同实体
     * @return 解析后的文本，解析失败返回null
     */
    public String parse(Contract contract) {
        if (contract == null || contract.getFilePath() == null) {
            return null;
        }

        Path filePath = Path.of(contract.getFilePath());
        if (!Files.exists(filePath)) {
            log.error("合同文件不存在, filePath={}", contract.getFilePath());
            return null;
        }

        String fileType = contract.getFileType();
        try {
            return switch (fileType != null ? fileType.toLowerCase() : "") {
                case "pdf" -> parsePdf(filePath);
                case "docx", "doc" -> parseWord(filePath);
                case "image" -> parseImage(filePath);
                default -> {
                    log.warn("不支持的文件类型: {}", fileType);
                    yield null;
                }
            };
        } catch (Exception e) {
            log.error("合同解析异常, filePath={}, error={}", contract.getFilePath(), e.getMessage(), e);
            return null;
        }
    }

    /**
     * 解析PDF文件
     */
    private String parsePdf(Path filePath) throws IOException {
        try (InputStream is = Files.newInputStream(filePath);
             PDDocument document = Loader.loadPDF(is.readAllBytes())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    /**
     * 解析Word文件(.docx)
     */
    private String parseWord(Path filePath) throws IOException {
        try (InputStream is = Files.newInputStream(filePath);
             XWPFDocument document = new XWPFDocument(is)) {
            StringBuilder sb = new StringBuilder();
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String text = paragraph.getText();
                if (text != null && !text.isBlank()) {
                    sb.append(text).append("\n");
                }
            }
            return sb.toString();
        }
    }

    /**
     * 解析图片文件（OCR预留接口）
     * TODO: Phase 2接入Tesseract OCR或云端OCR服务
     */
    private String parseImage(Path filePath) {
        // 图片OCR暂未实现，返回占位文本
        // 实际项目中可集成: Tesseract OCR / 腾讯云OCR / 阿里云OCR
        log.warn("图片OCR解析暂未实现, filePath={}", filePath);
        return "[图片文件] OCR解析功能待接入，请使用PDF或Word格式合同。";
    }
}
