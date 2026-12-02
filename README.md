# 简历智能评分服务（Resume Scorer）

![build](https://github.com/Zlz0916/resume-scorer/actions/workflows/ci.yml/badge.svg)

上传一份简历（PDF / DOCX / TXT），后台调用大模型给出**四个维度的评分 + 改进建议**，
前端通过轮询拿结果。


## 技术栈

- Java 17 / Spring Boot 3.4.10
- MyBatis-Plus 3.5.7 + H2（零配置启动）
- Apache PDFBox（PDF）、Apache POI（DOCX）
- 线程池 + `@Async` 异步分析
- LLM：**默认 Mock，不填 Key 也能跑**；配置 `llm.provider=openai` 即接真实模型

## 快速开始

```bash
set JAVA_HOME=C:\Program Files\Java\jdk-17
mvn spring-boot:run
```

默认端口 **8081**。

```bash
# 上传简历
curl -X POST http://localhost:8081/api/resumes -F "file=@./resume.pdf"

# 返回：{"code":0,"data":{"id":1,"status":"PENDING"}}

# 轮询结果（status 变成 SUCCESS / FAILED 就停）
curl http://localhost:8081/api/resumes/1
```

## 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| POST | `/api/resumes` | 上传简历（multipart/form-data，字段名 `file`） |
| GET | `/api/resumes/{id}` | 查询详情与评分结果 |
| GET | `/api/resumes` | 列表 |
| DELETE | `/api/resumes/{id}` | 删除 |
| GET | `/api/resumes/health` | 健康检查 |

## 接入真实大模型

```yaml
llm:
  provider: openai
  base-url: https://api.deepseek.com
  api-key: ${LLM_API_KEY}     # 用环境变量，不要写死在配置里
  model: deepseek-chat
```

任何 OpenAI 兼容接口都能用（DeepSeek、通义千问、Moonshot…）。

## 文档

| 文档 | 内容 |
|---|---|
| [docs/01-设计.md](docs/01-设计.md) | 链路、表结构与核心设计取舍 |
| [docs/02-实现说明.md](docs/02-实现说明.md) | 异步、重试与容错解析的实现说明 |
