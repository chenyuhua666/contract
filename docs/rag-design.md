# RAG系统设计文档

## 整体流程

```
合同原文
  │
  ▼
[1. 文本切分] DefaultContractSplitter
  │  按条款编号识别边界（第X条/X.X/（X）等）
  │  超长段落滑动窗口二次切分（chunkSize=400, overlap=50）
  │  输出：List<ClauseChunk>（含位置信息）
  │
  ▼
[2. 向量化] EmbeddingService
  │  Mock模式：基于hashCode生成伪确定性向量（1536维）
  │  真实模式：调用 OpenAI/通义千问 Embedding API
  │
  ▼
[3. 向量检索] VectorStore.search(queryEmbedding, topK=3)
  │  余弦相似度暴力检索（内存实现）
  │  知识库：12条内置法律条文（启动时加载）
  │  返回：Top-3 相关法律条文
  │
  ▼
[4. Prompt组装] RiskAnalysisPrompt
  │  System: 角色定义 + 输出格式（JSON数组）
  │  User:   条款原文 + 检索到的法律参考
  │
  ▼
[5. LLM生成] LlmClient.chat()
  │  Mock模式：基于关键词规则返回预设结果
  │  真实模式：调用 OpenAI/通义千问 Chat API
  │  temperature=0.2（低随机性，保证输出稳定）
  │
  ▼
[6. 结果解析] JSON解析 → RiskResult实体
     容错：提取JSON数组，忽略模型输出的额外文字
     写入：t_risk_result 表
```

---

## 模块结构

```
ai/
├── AiConfig.java              Bean配置，根据ai.mode自动选择实现
├── splitter/
│   ├── ContractSplitter       接口
│   ├── ClauseChunk            切片数据结构（含位置信息）
│   └── DefaultContractSplitter 实现（条款识别+滑动窗口）
├── embedding/
│   ├── EmbeddingService       接口
│   ├── MockEmbeddingService   Mock实现（固定seed伪随机向量）
│   └── OpenAiEmbeddingService OpenAI兼容实现
├── vectorstore/
│   ├── VectorStore            接口
│   ├── VectorDocument         文档数据结构
│   ├── InMemoryVectorStore    内存实现（余弦相似度检索）
│   └── KnowledgeBaseLoader    启动时加载内置法律知识库
├── llm/
│   ├── LlmClient              接口
│   ├── MockLlmClient          Mock实现（关键词规则）
│   └── OpenAiLlmClient        OpenAI兼容实现
├── prompt/
│   └── RiskAnalysisPrompt     System Prompt + User Message模板
└── rag/
    ├── RagPipeline            接口
    ├── RiskAnalysisResult     LLM输出的JSON映射
    └── DefaultRagPipeline     完整流程编排实现
```

---

## 模式切换

修改 `application.yml` 中的 `ai.mode`：

| 模式 | LLM | Embedding | 说明 |
|------|-----|-----------|------|
| `mock` | MockLlmClient | MockEmbeddingService | 默认，无需API Key，本地开发用 |
| `openai` | OpenAiLlmClient | OpenAiEmbeddingService | 使用OpenAI API |
| `qwen` | OpenAiLlmClient | OpenAiEmbeddingService | 使用通义千问（兼容OpenAI接口） |

切换为真实模式时，需要设置环境变量：
```bash
# OpenAI
export OPENAI_API_KEY=sk-xxx

# 通义千问
export QWEN_API_KEY=sk-xxx
```

---

## 知识库

当前内置12条法律条文，覆盖：
- 违约责任（民法典585/577/584条）
- 免责条款（民法典506条）
- 合同履行（民法典509条）
- 保密条款
- 自动续约
- 争议解决（民事诉讼法35条、仲裁法16条）
- 付款条款
- 权利义务对等（民法典151条）
- 责任限制（民法典497条）

**扩展知识库**：向 `t_knowledge` 表插入数据，并在 `KnowledgeBaseLoader` 中改为从数据库加载。

---

## 关键配置参数

```yaml
rag:
  chunk-size: 400    # 每个切片最大字符数
  chunk-overlap: 50  # 切片间重叠字符数（保留上下文）
  top-k: 3           # 向量检索返回条数
```

---

## 扩展方向

1. **向量库升级**：将 `InMemoryVectorStore` 替换为 Milvus/pgvector 实现，支持百万级知识库
2. **Rerank**：在向量检索后增加交叉编码器重排，提升检索精度
3. **流式输出**：LlmClient 增加 `stream()` 方法，支持SSE推送进度
4. **缓存**：对相同条款的Embedding结果用Redis缓存，降低API调用成本
