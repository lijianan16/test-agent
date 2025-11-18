# Yu AI Agent RAG

基于 Spring AI 框架的 AI 智能体项目，支持多种 AI 模型调用方式，提供性能测试方案设计等专业服务。

## 项目简介

本项目是一个基于 Spring Boot 和 Spring AI 框架开发的 AI 智能体应用，主要功能包括：

- **多模型支持**：支持 OpenAI 兼容接口（如 vLLM 本地部署）、Ollama 等
- **多轮对话记忆**：支持上下文记忆，提供连贯的对话体验
- **结构化输出**：支持将 AI 响应解析为结构化对象
- **自定义 Advisor**：提供灵活的拦截器机制，支持请求/响应处理
- **性能测试方案设计**：专业的性能测试方案生成服务

## 技术栈

- **Java 21**
- **Spring Boot 3.4.4**
- **Spring AI 1.0.0-M6**
- **Maven**

## 核心功能

### 1. AI 基础对话

支持多轮对话记忆的基础聊天功能。

**使用示例：**

```java
@Resource
private TestApp testApp;

String chatId = UUID.randomUUID().toString();
String message = "帮我写一个性能测试方案中的测试目的";
String answer = testApp.doChat(message, chatId);
```

**参数说明：**
- `message`: 用户输入的消息内容
- `chatId`: 会话ID，用于维护多轮对话记忆

**返回值：**
- `String`: AI 的回复内容

### 2. 结构化输出

支持将 AI 响应自动解析为 Java 对象，适用于需要结构化数据的场景。

**使用示例：**

```java
@Resource
private TestApp testApp;

String chatId = UUID.randomUUID().toString();
String message = "生成性能测试方案";
TestReport report = testApp.doChatWithReport(message, chatId);
```

**参数说明：**
- `message`: 用户输入的消息内容
- `chatId`: 会话ID，用于维护多轮对话记忆

**返回值：**
- `TestReport`: 结构化的测试报告对象，包含 `title` 和 `suggestions` 字段

**数据结构：**

```java
record TestReport(String title, List<String> suggestions)
```

## 自定义 Advisor

项目提供了多个自定义 Advisor，用于增强 AI 交互功能。

### 1. ThinkTagCleanerAdvisor（新增）

**功能描述：**

自动清理 AI 响应中的 think 标签及其内容。某些 AI 模型（如部分开源模型）会在输出中包含思考过程标签（如 `<think>`、`<think>`、`<think>` 等），这些标签不应该显示给最终用户，且会影响结构化输出的 JSON 解析。

**解决的问题：**

- ✅ 自动清理响应中的 think 标签，确保用户看到的是纯净的回复
- ✅ 确保 `.entity()` 方法正常工作，避免 JSON 解析失败
- ✅ 支持多种 think 标签变体（大小写不敏感、跨行匹配）
- ✅ 性能优化：仅在内容变化时创建新对象

**实现原理：**

1. 在响应返回后、`.entity()` 解析前拦截响应
2. 使用正则表达式清理 think 标签及其内容
3. 创建新的 `ChatResponse` 和 `AdvisedResponse`，替换清理后的内容
4. 保持原始响应的 metadata 等信息不变

**技术细节：**

- **执行顺序**：`getOrder() = 100`，确保在其他 Advisor（如日志 Advisor）之后执行
- **支持模式**：同时支持同步调用（`aroundCall`）和流式调用（`aroundStream`）
- **清理规则**：
  - 匹配 `<think>...</think>`、`<think>...</think>` 等闭合标签
  - 匹配 `<think>...</think>` 等变体
  - 清理未闭合的 think 标签
  - 清理多余的空白行

**使用方法：**

在 `ChatClient` 的 `defaultAdvisors` 中注册：

```java
chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(
        new MessageChatMemoryAdvisor(chatMemory),
        new MyLoggerAdvisor(),
        new ThinkTagCleanerAdvisor()  // 注册清理 Advisor
    )
    .build();
```

**代码位置：**

- 实现类：`src/main/java/com/yupi/yuaiagent/advisor/ThinkTagCleanerAdvisor.java`
- 使用示例：`src/main/java/com/yupi/yuaiagent/app/TestApp.java`

**注意事项：**

- 该 Advisor 会自动处理所有通过该 `ChatClient` 的调用
- 如果响应中没有 think 标签，不会创建新对象，保持最佳性能
- 清理后的内容会保留原始响应的 metadata 等信息

### 2. MyLoggerAdvisor

**功能描述：**

记录 AI 请求和响应的日志，方便调试和监控。

**使用方法：**

```java
chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(
        new MyLoggerAdvisor()  // 注册日志 Advisor
    )
    .build();
```

**日志级别：**

- 请求日志：`DEBUG` 级别
- 响应日志：`DEBUG` 级别

**配置日志级别：**

在 `application.yml` 中配置：

```yaml
logging:
  level:
    com.yupi.yuaiagent.advisor.MyLoggerAdvisor: DEBUG
```

### 3. ReReadingAdvisor

**功能描述：**

通过重新阅读问题来提高大型语言模型的推理能力。

**使用方法：**

```java
chatClient = ChatClient.builder(chatModel)
    .defaultAdvisors(
        new ReReadingAdvisor()  // 注册 Re2 Advisor
    )
    .build();
```

## 配置说明

### application.yml

```yaml
spring:
  ai:
    openai:
      api-key: "dummy-key"  # vLLM 通常不需要真实的 API key
      base-url: http://172.20.68.213:8010  # vLLM 服务地址
      chat:
        options:
          model: qwen3-32b  # 使用的模型名称

server:
  port: 8123
  servlet:
    context-path: /api
```

### 配置项说明

- `spring.ai.openai.api-key`: API 密钥（vLLM 可填写任意值）
- `spring.ai.openai.base-url`: AI 服务的基础 URL（不包含 `/v1`）
- `spring.ai.openai.chat.options.model`: 使用的模型名称

## 项目结构

```
yu-ai-agent-rag/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/yupi/yuaiagent/
│   │   │       ├── advisor/              # 自定义 Advisor
│   │   │       │   ├── MyLoggerAdvisor.java
│   │   │       │   ├── ReReadingAdvisor.java
│   │   │       │   └── ThinkTagCleanerAdvisor.java  # 新增
│   │   │       ├── app/                  # 业务逻辑
│   │   │       │   └── TestApp.java
│   │   │       ├── controller/           # 控制器
│   │   │       │   ├── ChatController.java
│   │   │       │   └── HealthController.java
│   │   │       └── demo/                 # 示例代码
│   │   │           └── invoke/
│   │   └── resources/
│   │       └── application.yml
│   └── test/
└── pom.xml
```

## 开发指南

### 如何添加新的 Advisor

1. 创建新的 Advisor 类，实现 `CallAroundAdvisor` 或 `StreamAroundAdvisor` 接口
2. 实现必要的方法：
   - `getName()`: 返回 Advisor 名称
   - `getOrder()`: 返回执行顺序（数值越大越后执行）
   - `aroundCall()`: 处理同步调用
   - `aroundStream()`: 处理流式调用（可选）
3. 在 `ChatClient` 的 `defaultAdvisors` 中注册

**示例：**

```java
@Slf4j
public class MyCustomAdvisor implements CallAroundAdvisor {
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public int getOrder() {
        return 50;  // 执行顺序
    }
    
    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        // 处理请求前
        AdvisedRequest modifiedRequest = modifyRequest(advisedRequest);
        
        // 调用链
        AdvisedResponse advisedResponse = chain.nextAroundCall(modifiedRequest);
        
        // 处理响应后
        return modifyResponse(advisedResponse);
    }
}
```

### 如何修改响应内容

参考 `ThinkTagCleanerAdvisor` 的实现：

1. 从 `AdvisedResponse` 中获取 `ChatResponse`
2. 提取需要修改的内容
3. 创建新的 `ChatResponse`（使用 `Generation` 和 `AssistantMessage`）
4. 使用 `AdvisedResponse.from().response().build()` 创建新的响应

## 更新日志

### 2025-11-18

**新增功能：**

- ✨ 新增 `ThinkTagCleanerAdvisor`，自动清理 AI 响应中的 think 标签
- ✨ 支持 `.entity()` 方法正常工作，避免 JSON 解析失败
- ✨ 优化响应处理性能，仅在内容变化时创建新对象

**技术改进：**

- 🔧 使用 `AdvisedResponse` 的 Builder 模式创建新响应
- 🔧 支持多种 think 标签变体的清理
- 🔧 完善错误处理和日志记录

**解决的问题：**

- 🐛 修复 AI 响应中包含 think 标签导致 JSON 解析失败的问题
- 🐛 修复 `.entity()` 方法无法正常使用的问题

## 常见问题

### Q: 为什么需要 ThinkTagCleanerAdvisor？

A: 某些 AI 模型（特别是部分开源模型）会在输出中包含思考过程标签，这些标签：
1. 不应该显示给最终用户
2. 会影响 JSON 解析，导致 `.entity()` 方法失败
3. 影响响应内容的纯净性

### Q: ThinkTagCleanerAdvisor 会影响性能吗？

A: 不会。该 Advisor 进行了性能优化：
- 如果响应中没有 think 标签，直接返回原始响应，不创建新对象
- 仅在内容变化时才创建新的 `ChatResponse` 和 `AdvisedResponse`
- 使用高效的正则表达式进行匹配

### Q: 如何禁用 ThinkTagCleanerAdvisor？

A: 在创建 `ChatClient` 时，不添加 `ThinkTagCleanerAdvisor` 到 `defaultAdvisors` 即可。

### Q: 支持哪些 think 标签格式？

A: 支持以下格式（大小写不敏感）：
- `<think>...</think>`
- `<think>...</think>`
- `<think>...</think>`
- 未闭合的 think 标签

## 许可证

本项目采用 Apache License 2.0 许可证。

## 联系方式

如有问题或建议，请提交 Issue 或联系项目维护者。

