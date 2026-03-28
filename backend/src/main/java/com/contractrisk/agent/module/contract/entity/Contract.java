package com.contractrisk.agent.module.contract.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_contract")
public class Contract {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** 合同名称 */
    private String name;

    /** 文件存储路径 */
    private String filePath;

    /** pdf / docx / image */
    private String fileType;

    /** 解析后的原始文本 */
    @TableField(value = "raw_text")
    private String rawText;

    /**
     * 解析状态：0-待解析 1-解析中 2-完成 3-失败
     */
    private Integer parseStatus;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableLogic
    private Integer deleted;
}
