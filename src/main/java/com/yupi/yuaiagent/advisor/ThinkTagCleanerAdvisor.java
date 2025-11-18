package com.yupi.yuaiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import reactor.core.publisher.Flux;

import java.util.Collections;

/**
 * 清理AI响应中的think标签的Advisor
 * 在响应返回后、entity()解析前清理think标签，确保结构化输出正常工作
 * 
 * 参考设计：
 * - MyLoggerAdvisor: 日志记录模式
 * - ReReadingAdvisor: 请求修改模式
 */
@Slf4j
public class ThinkTagCleanerAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 100; // 在最后执行，确保在其他Advisor（如日志Advisor）之后执行
    }

    /**
     * 清理think标签
     */
    private String cleanThinkTags(String content) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        // 移除所有think相关标签及其内容（支持大小写不敏感、跨行匹配）
        return content.replaceAll("(?is)<think[^>]*>.*?</think>", "")
                      .replaceAll("(?is)<redacted_reasoning[^>]*>.*?</think>", "")
                      .replaceAll("(?i)<(?:think|redacted_reasoning)[^>]*>.*", "")
                      .replaceAll("\n{3,}", "\n\n")
                      .trim();
    }

    /**
     * 创建新的ChatResponse，替换清理后的内容
     * 注意：ChatResponse可能是不可变的，需要创建新对象
     */
    private ChatResponse createCleanedChatResponse(ChatResponse originalResponse, String cleanedContent) {
        // 创建新的AssistantMessage，使用清理后的内容
        AssistantMessage newMessage = new AssistantMessage(cleanedContent);
        
        // 获取原始Generation，创建新的Generation替换内容
        Generation originalGeneration = originalResponse.getResult();
        Generation newGeneration = new Generation(newMessage, originalGeneration.getMetadata());
        
        // 使用List<Generation>创建新的ChatResponse
        return new ChatResponse(Collections.singletonList(newGeneration));
    }

    /**
     * 清理响应中的think标签
     */
    private AdvisedResponse cleanResponse(AdvisedResponse advisedResponse) {
        ChatResponse response = advisedResponse.response();
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return advisedResponse; // 无需处理
        }

        String originalContent = response.getResult().getOutput().getText();
        String cleanedContent = cleanThinkTags(originalContent);

        // 如果内容没有变化，直接返回原始响应（性能优化）
        if (originalContent.equals(cleanedContent)) {
            return advisedResponse;
        }

        log.debug("清理think标签: 原始长度={}, 清理后长度={}", originalContent.length(), cleanedContent.length());

        // 创建新的ChatResponse
        ChatResponse newResponse = createCleanedChatResponse(response, cleanedContent);

        // 使用AdvisedResponse的Builder创建新的AdvisedResponse
        return AdvisedResponse.from(advisedResponse)
                .response(newResponse)
                .build();
    }

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        return cleanResponse(advisedResponse);
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        Flux<AdvisedResponse> advisedResponses = chain.nextAroundStream(advisedRequest);
        // 对于流式响应，需要在聚合后清理
        return advisedResponses.map(this::cleanResponse);
    }
}

