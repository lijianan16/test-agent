//package com.yupi.yuaiagent.demo.invoke;
//
//import jakarta.annotation.Resource;
//import org.springframework.ai.chat.messages.AssistantMessage;
//import org.springframework.ai.chat.messages.Message;
//import org.springframework.ai.chat.messages.UserMessage;
//import org.springframework.ai.chat.model.ChatModel;
//import org.springframework.ai.chat.model.ChatResponse;
//import org.springframework.ai.chat.prompt.Prompt;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//
///**
// * Spring AI 框架调用 vLLM 本地模型 - 高级用法示例
// * 展示多种调用方式
// */
//// 取消注释后，项目启动时会执行
////@Component
//public class VllmAdvancedInvoke implements CommandLineRunner {
//
//    @Resource
//    private ChatModel chatModel;
//
//    @Override
//    public void run(String... args) throws Exception {
//        System.out.println("\n========== vLLM 本地模型高级调用示例 ==========\n");
//
//        // 示例1：简单调用
//        example1SimpleCall();
//
//        // 示例2：多轮对话
//        example2MultiTurnConversation();
//
//        // 示例3：获取完整响应信息
//        example3FullResponse();
//
//        System.out.println("\n========== 示例演示完成 ==========\n");
//    }
//
//    /**
//     * 示例1：最简单的调用方式
//     */
//    private void example1SimpleCall() {
//        System.out.println("【示例1】简单调用");
//
//        String response = chatModel.call("请用一句话介绍你自己");
//        System.out.println("回复：" + response);
//        System.out.println();
//    }
//
//    /**
//     * 示例2：多轮对话
//     */
//    private void example2MultiTurnConversation() {
//        System.out.println("【示例2】多轮对话");
//
//        // 构建对话历史
//        List<Message> messages = List.of(
//            new UserMessage("我叫小明"),
//            new AssistantMessage("你好小明，很高兴认识你！"),
//            new UserMessage("我刚才叫什么名字？")
//        );
//
//        Prompt prompt = new Prompt(messages);
//        ChatResponse response = chatModel.call(prompt);
//
//        System.out.println("问题：我刚才叫什么名字？");
//        System.out.println("回复：" + response.getResult().getOutput().getContent());
//        System.out.println();
//    }
//
//    /**
//     * 示例3：获取完整响应信息（包括token使用量等）
//     */
//    private void example3FullResponse() {
//        System.out.println("【示例3】获取完整响应信息");
//
//        Prompt prompt = new Prompt("写一首关于春天的诗");
//        ChatResponse response = chatModel.call(prompt);
//
//        System.out.println("回复内容：" + response.getResult().getOutput().getContent());
//
//        // 获取元数据（如果模型支持）
//        if (response.getMetadata() != null) {
//            System.out.println("使用的模型：" + response.getMetadata().getModel());
//            if (response.getMetadata().getUsage() != null) {
//                System.out.println("Token使用情况：");
//                System.out.println("  - Prompt Tokens: " + response.getMetadata().getUsage().getPromptTokens());
//                System.out.println("  - Generation Tokens: " + response.getMetadata().getUsage().getGenerationTokens());
//                System.out.println("  - Total Tokens: " + response.getMetadata().getUsage().getTotalTokens());
//            }
//        }
//        System.out.println();
//    }
//}
//
