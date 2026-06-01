# 智能 Java 桌面助手

这是一个面向 `Java 课程设计（AI 赋能开发）` 选题一实现的课程作业项目。项目采用 `Java Swing` 构建桌面界面，通过 `OpenAI 兼容接口` 实现智能问答，并重点体现上下文管理、流式渲染、Token 统计、多线程异步处理等课程要求。

## 已实现功能

- 聊天窗口、输入框、清空按钮、配置面板、状态栏
- OpenAI 兼容聊天接口调用
- 流式输出渲染
- 上下文会话保存与自动截断
- 本次与累计 Token 估算统计
- 网络异常、空输入、缺少密钥等基础异常提示

## 项目结构

```text
src/main/java/edu/student/aiassistant
├── AiChatService.java           // 流式接口调用
├── AppConfig.java               // 配置对象
├── ChatMessage.java             // 消息实体
├── ConversationManager.java     // 会话管理与上下文截断
├── JsonUtils.java               // JSON 组装与简易解析
├── PromptStrategy.java          // Prompt 优化策略
├── SmartAssistantApplication.java
├── SmartAssistantFrame.java     // Swing 主界面
├── StreamingCallbacks.java      // 流式回调接口
├── TokenEstimator.java          // Token 估算算法
├── TokenUsage.java              // Token 统计结果
└── UiFactory.java               // UI 小组件工厂
```

## 运行方式

1. 确保本机安装 `JDK 17+` 和 `Maven 3.9+`
2. 在项目根目录执行：

```bash
mvn compile
mvn exec:java
```

3. 启动后，在右侧配置：
   - `API 地址`：例如兼容接口的 `/v1/chat/completions`
   - `模型名称`
   - `API Key`
   - `系统 Prompt`

## 课程设计可讲的个人设计点

1. 上下文截断策略：保留系统提示词和最近若干轮高价值消息，控制上下文 Token 上限。
2. Prompt 优化策略：为用户输入包裹统一指令，让回答更简洁、结构化。
3. Token 统计算法：采用中英文混合文本估算方式，分别统计输入和输出。
4. 多线程调度：界面线程负责渲染，后台线程负责网络请求，避免界面卡死。

## 注意事项

- 本项目为了降低课程作业部署门槛，使用 JDK 自带网络能力和手写轻量 JSON 处理逻辑，没有引入额外第三方依赖。
- `Token` 为本地估算值，不同平台模型返回的实际计费值可能略有差异。
