package com.tengjiao.aiagent.agent;

import cn.hutool.core.util.StrUtil;
import com.tengjiao.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 抽象基础代理类，用于管理代理状态和执行流程
 *
 * 提供状态转换、内存管理和基于步骤的执行循环的基础功能
 * 子类必须实现step方法
 * @author 沈鸣杰
 * @since 2025-10-07 13:39
 */
@Data
@Slf4j
public abstract class BaseAgent {

    // 核心属性
    private String name;

    // 提示词
    private String systemPrompt;
    private String nextStepPrompt;

    // 代理状态
    private AgentState state = AgentState.IDLE;

    // 执行步骤控制
    private int currentStep = 0;
    private int maxSteps = 10;

    // LLM 模型
    private ChatClient chatClient;

    // Memory记忆
    private List<Message> messageList = new ArrayList<>();

    /**
     * 运行代理
     *
     * @param userPrompt 用户输入
     * @return 执行结果
     */
    public String run(String userPrompt){
        // 基础校验
        if (this.state != AgentState.IDLE){
            throw new RuntimeException("Cannot run agent from state： "+this.state);
        }
        if (StrUtil.isBlank(userPrompt)){
            throw new RuntimeException("User prompt cannot be empty");
        }
        // 执行更改状态
        this.state = AgentState.RUNNING;
        // 记录消息上下文
        messageList.add(new UserMessage(userPrompt));
        // 保存结果列表
        List<String> resultList = new ArrayList<>();
        try {
            // 执行循环
            for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Executing Step {}", stepNumber);
                // 但不执行
                String stepResult = step();
                String result = "Step " + stepNumber + ": " + stepResult;
                resultList.add(result);
            }
            // 检查是否超出限制
            if (currentStep >= maxSteps) {
                this.state = AgentState.FINISHED;
                resultList.add("Terminated: Reach max steps ("+maxSteps+")");
            }
            return String.join("\n", resultList);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("Error executing agent: " + e.getMessage(), e);
            return "Error executing agent: " + e.getMessage();
        } finally {
            cleanup();
        }
    }

    /**
     * 定义单个步骤
     *
     * @return 执行结果
     */
    public abstract String step();

    /**
     * 清理资源
     */
    protected void cleanup() {
        // 清理资源
    }

    public SseEmitter runStream(String userPrompt) {
        // 创建一个超时时间较长的 SseEmitter
        SseEmitter sseEmitter = new SseEmitter(300000L); // 5 分钟超时
        CompletableFuture.runAsync(() -> {
            try {
                // 基础校验
                if (this.state != AgentState.IDLE){
                    sseEmitter.send("Error executing agent: " + "Cannot run agent from state： "+this.state);
                    sseEmitter.complete();
                    return;
                }
                if (StrUtil.isBlank(userPrompt)){
                    sseEmitter.send("Error executing agent: " + "User prompt cannot be empty");
                    sseEmitter.complete();
                    return;
                }
                // 执行更改状态
                this.state = AgentState.RUNNING;
                // 记录消息上下文
                messageList.add(new UserMessage(userPrompt));
                // 保存结果列表
                List<String> resultList = new ArrayList<>();
                // 执行循环
                for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                    int stepNumber = i + 1;
                    currentStep = stepNumber;
                    log.info("Executing Step {}", stepNumber);
                    // 但不执行
                    String stepResult = step();
                    String result = "Step " + stepNumber + ": " + stepResult;
                    resultList.add(result);
                    sseEmitter.send(result);
                }
                // 检查是否超出限制
                if (currentStep >= maxSteps) {
                    this.state = AgentState.FINISHED;
                    resultList.add("Terminated: Reach max steps ("+maxSteps+")");
                    sseEmitter.send("执行结束：达到最大步骤（\" + maxSteps + \"）");
                }
                sseEmitter.complete();
            } catch (Exception e) {
                state = AgentState.ERROR;
                log.error("Error executing agent: " + e.getMessage(), e);
                try {
                    sseEmitter.send("执行错误：" + e.getMessage());
                    sseEmitter.complete();
                } catch (IOException ex) {
                    sseEmitter.completeWithError(ex);
                }
            } finally {
                cleanup();
            }
        });

        // 设置超时回调
        sseEmitter.onTimeout(() -> {
            this.state = AgentState.ERROR;
            this.cleanup();
            log.warn("SSE connection timeout");
        });
        // 设置完成回调
        sseEmitter.onCompletion(() -> {
            if (this.state == AgentState.RUNNING) {
                this.state = AgentState.FINISHED;
            }
            this.cleanup();
            log.info("SSE connection completed");
        });
        return sseEmitter;
    }
}
