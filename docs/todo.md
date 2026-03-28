# 开发任务清单（TODO）

## 阶段1：后端骨架（MVP基础）✅ 已完成

- ✅ 初始化 Spring Boot 项目（pom.xml + application.yml）
- ✅ 用户模块（登录/注册/JWT鉴权）
- ✅ 合同模块（上传/存储/列表/删除）
- ✅ 审查任务模块（发起/状态轮询/Mock执行）
- ✅ 风险结果模块（列表查询/详情）
- ✅ 统一返回结构 Result<T>
- ✅ 数据库设计（db/init.sql，5张表）

------

## 阶段2：合同解析

-  PDF解析
-  Word解析
-  OCR图片识别
-  文本抽取
-  段落切分
-  位置信息记录

------

## 阶段3：风险识别（基础版）✅ 已完成

- ✅ LLM接口抽象（LlmClient）
- ✅ Mock模式（MockLlmClient，关键词规则）
- ✅ OpenAI兼容实现（支持OpenAI/通义千问/DeepSeek）
- ✅ 风险分类 + 风险等级（红/黄/绿）
- ✅ 输出结构化结果（JSON → RiskResult实体）

------

## 阶段4：RAG系统 ✅ 已完成

- ✅ 合同文本切分（条款识别+滑动窗口，DefaultContractSplitter）
- ✅ 向量化（EmbeddingService接口，Mock/OpenAI实现）
- ✅ 内存向量库（余弦相似度检索，InMemoryVectorStore）
- ✅ 法律知识库内置12条条文（KnowledgeBaseLoader）
- ✅ Prompt模板（RiskAnalysisPrompt）
- ✅ RAG Pipeline编排（DefaultRagPipeline）
- ✅ 接入ReviewTask异步流程
- ✅ 设计文档（docs/rag-design.md）
- ⬜ Rerank重排（待后续优化）
- ⬜ 向量库升级为Milvus/pgvector（待规模扩大后）

------

## 阶段5：前端

-  合同上传页面
-  风险高亮展示
-  修改建议面板
-  审查报告页面

------

## 阶段6：系统完善

-  历史记录
-  搜索与筛选
-  审查报告导出（PDF/Word）
-  权限管理

------

## 阶段7：优化

-  性能优化
-  缓存优化（Redis）
-  并发处理
-  成本优化（模型调用）

------

## 里程碑

MVP版本：
✔ 上传合同
✔ 返回风险列表

完整版：
✔ RAG
✔ 高亮展示
✔ 报告导出