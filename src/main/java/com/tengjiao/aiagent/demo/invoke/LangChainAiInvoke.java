package com.tengjiao.aiagent.demo.invoke;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatModel;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * langChain4j 聊天实力
 *
 * @author tengjiao
 * @since 2025-09-25 17:16
 */
@Component
public class LangChainAiInvoke implements CommandLineRunner {

    @Value("${spring.ai.dashscope.api-key}")
    private String apiKey;

    @Override
    public void run(String... args) throws Exception {
        QwenChatModel qwenChatModel = QwenChatModel.builder()
            .apiKey(apiKey)
            .modelName("qwen3-max")
            .build();
//        String chat = qwenChatModel.chat("你好，我是藤椒, 你有什么能为我做的吗？");
//        System.out.println("LangChain4j回复"+chat);
    }
}
