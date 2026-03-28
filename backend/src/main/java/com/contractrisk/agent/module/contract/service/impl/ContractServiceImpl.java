package com.contractrisk.agent.module.contract.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.contractrisk.agent.common.exception.BusinessException;
import com.contractrisk.agent.common.service.AsyncParseService;
import com.contractrisk.agent.module.contract.entity.Contract;
import com.contractrisk.agent.module.contract.mapper.ContractMapper;
import com.contractrisk.agent.module.contract.service.ContractService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ContractMapper contractMapper;
    private final AsyncParseService asyncParseService;

    // 允许的文件类型
    private static final Pattern ALLOWED_EXTENSIONS = Pattern.compile(
            "\\.(pdf|docx?|png|jpe?g)$", Pattern.CASE_INSENSITIVE);

    // 文件名安全字符：只允许字母、数字、中文、点、减号、下划线
    private static final Pattern SAFE_FILENAME = Pattern.compile("^[a-zA-Z0-9\\u4e00-\\u9fa5._-]+$");

    @Value("${file.upload-path}")
    private String uploadPath;

    @Override
    public Contract upload(MultipartFile file, Long userId) {
        String originalName = file.getOriginalFilename();
        if (originalName == null || originalName.isBlank()) {
            throw new BusinessException(400, "文件名不能为空");
        }

        // 空文件校验
        if (file.isEmpty()) {
            throw new BusinessException(400, "文件内容不能为空");
        }

        // 文件名安全清洗：去除路径遍历字符
        String sanitizedName = sanitizeFilename(originalName);
        if (!SAFE_FILENAME.matcher(sanitizedName).matches()) {
            throw new BusinessException(400, "文件名包含非法字符");
        }

        // 判断文件类型
        String fileType = resolveFileType(sanitizedName);

        // 生成唯一文件名，防止冲突
        String storedName = UUID.randomUUID() + "_" + sanitizedName;
        String fullPath = uploadPath + storedName;

        // 确保目录存在，并检查返回值
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (!created) {
                log.error("目录创建失败: {}", uploadPath);
                throw new BusinessException(500, "存储目录创建失败");
            }
        }

        try {
            file.transferTo(new File(fullPath));
        } catch (IOException e) {
            log.error("文件保存失败", e);
            throw new BusinessException(500, "文件保存失败");
        }

        Contract contract = new Contract();
        contract.setUserId(userId);
        contract.setName(sanitizedName);
        contract.setFilePath(fullPath);
        contract.setFileType(fileType);
        contract.setParseStatus(1); // 解析中
        contractMapper.insert(contract);

        // 异步解析（使用Spring TaskExecutor）
        asyncParseService.parseContractAsync(contract.getId());

        return contract;
    }

    /**
     * 安全化文件名：去除路径遍历字符
     */
    private String sanitizeFilename(String filename) {
        // 去除所有路径分隔符和可疑字符
        String name = Paths.get(filename).getFileName().toString();
        // 去除 Windows 路径遍历
        name = name.replace("..", "_");
        // 去除控制字符
        name = name.replaceAll("[\\x00-\\x1f\\x7f]", "");
        return name.trim();
    }

    @Override
    public Page<Contract> list(Long userId, Integer pageNum, Integer pageSize) {
        return contractMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Contract>()
                        .eq(Contract::getUserId, userId)
                        .orderByDesc(Contract::getCreatedAt)
        );
    }

    @Override
    public Contract getById(Long id, Long userId) {
        Contract contract = contractMapper.selectById(id);
        if (contract == null || !contract.getUserId().equals(userId)) {
            throw new BusinessException(404, "合同不存在");
        }
        return contract;
    }

    @Override
    public void delete(Long id, Long userId) {
        Contract contract = getById(id, userId);

        // 先删除物理文件
        try {
            Path filePath = Paths.get(contract.getFilePath());
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                log.info("合同物理文件已删除, filePath={}", contract.getFilePath());
            }
        } catch (IOException e) {
            log.error("删除物理文件失败, filePath={}", contract.getFilePath(), e);
            // 文件不存在不影响删除数据库记录
        }

        // 删除数据库记录（软删除）
        contractMapper.deleteById(contract.getId());
    }

    private String resolveFileType(String filename) {
        String lower = filename.toLowerCase();
        if (lower.endsWith(".pdf")) return "pdf";
        if (lower.endsWith(".docx") || lower.endsWith(".doc")) return "docx";
        if (lower.endsWith(".png")) return "png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "jpg";
        throw new BusinessException(400, "不支持的文件类型，仅支持 PDF / Word / 图片");
    }
}
