# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

An LLM-based intelligent contract review system that identifies legal risks in contracts and generates structured modification suggestions. Target users: enterprise legal teams, law firms, SME owners.

---

## Build & Run

```bash
# 初始化数据库（MySQL）
mysql -u root -p < backend/src/main/resources/db/init.sql

# 修改数据库密码
# backend/src/main/resources/application.yml -> spring.datasource.password

# 启动后端
cd backend
mvn spring-boot:run

# 运行单个测试
mvn test -Dtest=ClassName#methodName

# 前端（阶段5实现）
cd frontend
npm install
npm run dev
```

---

## Backend Architecture

**Package root:** `com.contractrisk.agent`

**Layer structure** (all modules follow this pattern):
```
module/{name}/
  controller/   → HTTP入口，只做参数接收和Result包装
  service/      → 业务逻辑接口
  service/impl/ → 业务逻辑实现
  mapper/       → MyBatis-Plus BaseMapper
  entity/       → 数据库实体（@TableName）
  dto/          → 请求/响应DTO
```

**Modules:**
- `common/` — Result<T>, BusinessException, GlobalExceptionHandler, JwtUtil, UserContext, WebConfig, AuthInterceptor
- `module/user/` — 登录注册，JWT鉴权
- `module/contract/` — 合同上传存储（阶段2加解析）
- `module/review/` — 审查任务，异步执行（@Async），状态轮询
- `module/risk/` — 风险结果查询

**Key design decisions:**
- `UserContext` (ThreadLocal) stores current userId, set by `AuthInterceptor`, cleared after request
- `ReviewTaskServiceImpl.executeAsync()` runs with `@Async` — task status: 0→1→2(or 3 on failure)
- AI mode controlled by `ai.mode` in application.yml: `mock` skips LLM entirely, returns preset risks
- All `/api/**` routes require JWT except `/api/auth/**`

**Unified response:** `Result<T> {code, msg, data}` — always use `Result.ok()` / `Result.fail()`

**Risk output schema (never change field names):**
```json
{
  "clause_text": "", "risk_type": "", "risk_level": "红色|黄色|绿色",
  "analysis": "", "impact_on_party_a": "", "impact_on_party_b": "",
  "revision_suggestion": "", "replacement_text": "", "clause_position": {}
}
```

---

## Database

Init script: `backend/src/main/resources/db/init.sql`

Tables: `t_user`, `t_contract`, `t_review_task`, `t_risk_result`, `t_knowledge`

Soft delete via `deleted` field (MyBatis-Plus `@TableLogic`). `created_at` auto-filled via `MybatisPlusMetaHandler`.

---

## Development Phases

| Phase | Status | Content |
|-------|--------|---------|
| 1 | ✅ Done | 后端骨架：用户/合同/审查/风险模块，JWT，Mock模式 |
| 2 | Pending | 合同解析：PDF(PDFBox) / Word(POI) / OCR |
| 3 | Pending | 风险识别：规则+LLM，完善Mock |
| 4 | Pending | RAG：向量化+检索+重排+LLM增强 |
| 5 | Pending | 前端：Vue3+ElementPlus，高亮展示 |
| 6 | Pending | 完善：历史记录、报告导出、权限 |

---

## Key Constraints

- All code must be runnable — no pseudocode
- Update `docs/todo.md` when completing tasks
- Risk output must never include absolute legal conclusions — only risk indicators
- All suggestions must be explainable and preserve space for human review
