# 合同审查风险Agent（Contract Review Risk Agent）

## 项目简介

本项目是一个基于大语言模型（LLM）的智能合同审查系统，用于自动识别合同中的风险条款，并生成专业修改建议。

适用于：

- 企业法务
- 律师事务所
- 中小企业

------

## 核心能力

- 合同上传（PDF / Word / 图片）
- 自动解析合同结构
- 风险条款识别
- 风险等级划分
- 修改建议生成
- RAG法律知识增强
- 审查报告导出
- 历史记录管理

------

## 技术栈

### 后端

- Spring Boot
- MyBatis-Plus
- MySQL
- Redis

### 前端

- Vue 3
- Element Plus
- 具体前端页面在主页contractvue项目中，对于本地运行要修改部分路由配置

### AI能力

- 大语言模型（LLM）
- 向量数据库（Milvus / pgvector）
- RAG架构

------

## 项目结构

contract-risk-agent/
├── backend/
├── frontend/
├── docs/
├── data/
├── prompts/
├── tests/
├── CLAUDE.md
└── README.md

------

## 当前开发阶段

当前为 **MVP阶段**：

已完成：

- （待填写）

进行中：

- 后端骨架设计

待完成：

- 合同解析
- 风险识别
- RAG模块
- 前端展示

------

## 快速启动（后续补充）

```bash
# 后端
mvn spring-boot:run

# 前端
npm install
npm run dev
```

------

## 输出示例

```json
{
  "clause_text": "乙方需支付违约金100万元",
  "risk_type": "违约责任过高",
  "risk_level": "红色",
  "analysis": "违约金明显高于一般商业合理范围",
  "impact_on_party_a": "甲方利益保障较强",
  "impact_on_party_b": "乙方风险极高",
  "revision_suggestion": "建议降低违约金至合理比例",
  "replacement_text": "违约金按合同金额的20%计算"
}
```

------

## 说明

本项目为AI辅助系统，最终结果需由专业法律人员审核。
