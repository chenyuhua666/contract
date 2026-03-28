package com.contractrisk.agent.module.review.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_review_task")
public class ReviewTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long contractId;

    private Long userId;

    /**
     * 任务状态：0-待执行 1-执行中 2-完成 3-失败
     */
    private Integer status;

    /** mock / rag / llm */
    private String mode;

    private String errorMsg;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    private LocalDateTime finishedAt;

    @TableLogic
    private Integer deleted;
}
