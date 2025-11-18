package com.yupi.yuaiagent.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 聊天控制器
 * 使用 Spring AI 框架调用 vLLM 本地部署的模型
 * 配置信息来自 application.yml
 */
@RestController
public class ChatController {

    private final ChatClient chatClient;

    /**
     * 构造函数注入 ChatModel
     * ChatModel 由 Spring AI 根据 application.yml 中的配置自动创建
     * 
     * 配置路径：spring.ai.openai.*
     */
    @Autowired
    public ChatController(ChatModel chatModel) {
        // 使用配置文件中的 ChatModel 创建 ChatClient
        this.chatClient = ChatClient.builder(chatModel).build();
    }

    /**
     * 聊天接口
     * @param input 用户输入的问题
     * @return AI 的回复
     */
    @GetMapping("/chat")
    public String chat(@RequestParam String input) {
        return this.chatClient.prompt()
                .user(input)
                .call()
                .content();
    }
}
