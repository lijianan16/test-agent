//package com.yupi.yuaiagent.demo.invoke;
//
//import jakarta.annotation.Resource;
//import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
//import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
//import org.springframework.ai.chat.messages.AssistantMessage;
//import org.springframework.ai.chat.model.ChatModel;
//import org.springframework.ai.chat.prompt.Prompt;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
///**
// * Spring AI 框架调用 vLLM 本地部署的大模型
// * 通过注入 ChatModel 来使用，配置来自 application.yml
// */
//// 取消注释后，项目启动时会执行
//@Component
//public class VllmAiInvoke implements CommandLineRunner {
//
//    /**
//     * 注入 ChatModel
//     * 这个 ChatModel 是 Spring AI 根据 application.yml 中的配置自动创建的
//     * 由于配置了 spring.ai.openai.*，所以这里注入的是 OpenAiChatModel
//     * 但它会连接到你的 vLLM 服务（http://172.20.68.213:8010）
//     */
//    @Resource
//    private ChatModel chatModel;
//
//
//
//    @Override
//    public void run(String... args) throws Exception {
//        System.out.println("========== 开始测试 vLLM 本地模型 ==========");
//
//        // 简单调用
//        AssistantMessage assistantMessage = chatModel.call(new Prompt("你好，我是鱼皮"))
//                .getResult()
//                .getOutput();
//
//        System.out.println("AI 回复：" + assistantMessage.getText());
//        System.out.println("========== vLLM 测试完成 ==========");
//    }
//}
//
