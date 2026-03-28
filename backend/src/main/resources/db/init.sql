-- 合同审查风险Agent 数据库初始化脚本
-- 数据库: contract_risk

CREATE DATABASE IF NOT EXISTS contract_risk DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE contract_risk;

-- 用户表
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username    VARCHAR(64)  NOT NULL UNIQUE COMMENT '用户名',
    password    VARCHAR(128) NOT NULL COMMENT 'BCrypt加密密码',
    role        VARCHAR(32)  NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常 1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 合同表
CREATE TABLE IF NOT EXISTS t_contract (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    user_id      BIGINT       NOT NULL COMMENT '所属用户ID',
    name         VARCHAR(256) NOT NULL COMMENT '合同名称（原始文件名）',
    file_path    VARCHAR(512) NOT NULL COMMENT '文件存储路径',
    file_type    VARCHAR(16)  NOT NULL COMMENT '文件类型: pdf/docx/image',
    raw_text     LONGTEXT     COMMENT '解析后的原始文本',
    parse_status TINYINT      NOT NULL DEFAULT 0 COMMENT '解析状态: 0-待解析 1-解析中 2-完成 3-失败',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合同表';

-- 审查任务表
CREATE TABLE IF NOT EXISTS t_review_task (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    contract_id  BIGINT      NOT NULL COMMENT '关联合同ID',
    user_id      BIGINT      NOT NULL COMMENT '发起用户ID',
    status       TINYINT     NOT NULL DEFAULT 0 COMMENT '任务状态: 0-待执行 1-执行中 2-完成 3-失败',
    mode         VARCHAR(16) NOT NULL DEFAULT 'mock' COMMENT '执行模式: mock/rag/llm',
    error_msg    TEXT        COMMENT '失败原因',
    created_at   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    finished_at  DATETIME    COMMENT '完成时间',
    deleted      TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    INDEX idx_contract_id (contract_id),
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审查任务表';

-- 风险结果表
CREATE TABLE IF NOT EXISTS t_risk_result (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    task_id             BIGINT      NOT NULL COMMENT '关联任务ID',
    contract_id         BIGINT      NOT NULL COMMENT '关联合同ID',
    clause_text         TEXT        NOT NULL COMMENT '原始条款文本',
    risk_type           VARCHAR(64) NOT NULL COMMENT '风险类型',
    risk_level          VARCHAR(8)  NOT NULL COMMENT '风险等级: 红色/黄色/绿色',
    analysis            TEXT        COMMENT '风险分析说明',
    impact_on_party_a   TEXT        COMMENT '对甲方的影响',
    impact_on_party_b   TEXT        COMMENT '对乙方的影响',
    revision_suggestion TEXT        COMMENT '修改建议',
    replacement_text    TEXT        COMMENT '替换文本',
    clause_position     JSON        COMMENT '条款位置信息（用于前端高亮）',
    created_at          DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_task_id (task_id),
    INDEX idx_contract_id (contract_id),
    INDEX idx_risk_level (risk_level)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='风险结果表';

-- 法律知识库表（RAG阶段使用）
CREATE TABLE IF NOT EXISTS t_knowledge (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    content      TEXT         NOT NULL COMMENT '法条/判例/模板原文',
    source       VARCHAR(128) COMMENT '来源，如：合同法/劳动法',
    category     VARCHAR(64)  COMMENT '分类，如：违约责任/保密条款',
    embedding_id VARCHAR(128) COMMENT '向量数据库中的ID',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='法律知识库表';
