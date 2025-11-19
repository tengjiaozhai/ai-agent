package com.tengjiao.aiagent.controller;

import com.tengjiao.aiagent.agent.ZhaiManus;
import com.tengjiao.aiagent.app.IndexApp;
import com.tengjiao.aiagent.app.LoveApp;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

/**
 *
 *
 * @author 沈鸣杰
 * @since 2025-10-07 18:21
 */
@RestController
@RequestMapping("/ai")
@Tag(name = "ai服务", description = "ai服务")
public class AiController {

    @Resource
    private LoveApp loveApp;
    @Resource
    private ToolCallback[] allTools;
    @Resource
    private ChatModel dashscopeChatModel;
    @Resource
    private IndexApp indexApp;

    @GetMapping("/love_app/chat/sync")
    public String doChatWithLoveAppSync(String message, String chatId) {
        return loveApp.chat(message, chatId);
    }

    @GetMapping(value = "/love_app/chat/async",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> doChatWithLoveAppAsync(String message, String chatId) {
        return loveApp.doChatStream(message, chatId);
    }

    @GetMapping(value = "/love_app/chat/sse",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> doChatWithLoveAppSSe(String message, String chatId) {
        return loveApp.doChatStream(message, chatId)
                .map(chunk -> ServerSentEvent.<String>builder().data(chunk).build());
    }

    /**
     * 使用SSE进行流式输出
     * @param message 聊天内容
     * @param chatId  会话id
     * @return SSE
     */
    @GetMapping(value = "/love_app/chat/sse_emitter")
    public SseEmitter doChatWithLoveAppSSeEmitter(String message, String chatId) {
        // 创建一个超时时间较长的SseEmitter
        SseEmitter sseEmitter = new SseEmitter(180000L);
        loveApp.doChatStream(message, chatId)
                .subscribe(chunk -> {
                    try {
                        sseEmitter.send(chunk);
                    } catch (Exception e) {
                        sseEmitter.completeWithError(e);
                    }
                }, sseEmitter::completeWithError, sseEmitter::complete);
        return sseEmitter;
    }

    @GetMapping("/manus/chat")
    public SseEmitter doChatWithManus(String message) {
        ZhaiManus zhaiManus = new ZhaiManus(allTools, dashscopeChatModel);
        return zhaiManus.runStream(message);
    }

    @GetMapping("/index/chat")
    public SseEmitter doChatWithIndex(String message, String chatId) {
        return indexApp.runStream(message,chatId);
    }
}
