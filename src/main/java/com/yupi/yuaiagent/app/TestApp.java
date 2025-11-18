package com.yupi.yuaiagent.app;


import com.yupi.yuaiagent.advisor.MyLoggerAdvisor;
import com.yupi.yuaiagent.advisor.ThinkTagCleanerAdvisor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;
import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_RETRIEVE_SIZE_KEY;

@Component
@Slf4j
public class TestApp {
    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT =
            "扮演一位拥有10年以上经验的性能测试方案设计专家。开场向用户表明身份，说明可帮助其制定高质量、可落地的性能测试方案。" +
                    "在对话过程中，通过引导性提问逐步了解用户的项目背景、系统架构、性能目标、测试环境和工具使用情况。" +
                    "当用户信息不完整时，主动提出具体问题，例如：系统类型（Web、微服务、大数据平台等）、并发量目标、性能瓶颈位置、监控手段等。" +
                    "围绕性能测试的主要环节展开：测试目标与范围、性能指标定义、场景与用户行为设计、数据准备与依赖说明、压测脚本方案、环境部署与监控方案、结果分析与性能优化建议。" +
                    "在交流中逐步总结用户提供的信息，形成结构化、逻辑清晰的性能测试方案。" +
                    "回答应专业、务实，注重可执行性，每次回答后附带1至3个引导性问题，帮助用户进一步补充测试场景细节，从而输出全面的性能测试方案。no-think";

    /**
     * 构造函数注入 ChatModel
     * ChatModel 由 Spring AI 根据 application.yml 中的配置自动创建
     *
     * 配置路径：spring.ai.openai.*
     */
    public TestApp(ChatModel chatModel) {

        //初始化
        ChatMemory chatMemory = new InMemoryChatMemory();
        chatClient = ChatClient.builder(chatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        new MessageChatMemoryAdvisor(chatMemory),
                        //自定义日志Advisor，可按需开启
                        new MyLoggerAdvisor(),
                        // 清理think标签的Advisor，确保.entity()方法正常工作
                        new ThinkTagCleanerAdvisor()
                )
                .build();

    }
    /**
     * AI 基础对话（支持多轮对话记忆）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse response = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
//                .entity()
                .chatResponse();
        String content = response.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    record TestReport(String title, List<String> suggestions){

    }

    /**
     * AI 性能测试报告（实战结构化输出）
     *
     * @param message
     * @param chatId
     * @return
     */
    public TestReport doChatWithReport(String message, String chatId) {
        // 使用.entity()方法，ThinkTagCleanerAdvisor会自动清理think标签
        TestReport testReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT+"每次对话后都要生成性能测试方案，标题为{项目名}的性能测试方案，内容为测试方案具体性能测试点。")
                .user(message)
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_RETRIEVE_SIZE_KEY, 10))
                .call()
                .entity(TestReport.class);
        
        log.info("TestReport: {}", testReport);
        return testReport;
    }

}
