package com.tengjiao.aiagent.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.tengjiao.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 处理工具调用的接触代理工具类，具体实现了think和act方法
 *
 * @author 沈鸣杰
 * @since 2025-10-07 17:02
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallingAgent  extends ReActAgent{

    // 可用的工具
    private final ToolCallback[] availableTools;

    // 保存工具调用的响应结果（要调用哪些工具）
    private ChatResponse toolCallingResponse;

    // 工具调用管理者
    private final ToolCallingManager toolCallingManager;

    // 禁用 Spring AI 内置的工具调用机制，自己维护选选和消息上下文
    private final ChatOptions chatOptions;

    public ToolCallingAgent(ToolCallback[] availableTools){
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();
        this.chatOptions = DashScopeChatOptions.builder()
                // 用 Spring AI 内置的工具调用机制
            .withInternalToolExecutionEnabled(false)
            .build();
    }
    @Override
    public boolean think() {
        // 1.校验提示词，拼接用户提示词
        if (StrUtil.isNotBlank(getNextStepPrompt())){
            UserMessage userMessage = new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);
        }
        // 2.调用AI大模型，获取工具调用结果
        Prompt prompt = new Prompt(getMessageList(), this.chatOptions);
        try {
            ChatResponse chatResponse = getChatClient()
                    .prompt(prompt)
                    .system(getSystemPrompt())
                    .toolCallbacks(availableTools)
                    .call()
                    .chatResponse();
            // 记录响应，用于等下 Act
            this.toolCallingResponse = chatResponse;
            // 3.解析工具调用结果 获取要调用的工具
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            // 获取要调用的工具列表
            List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
            // 输出提示消息
            String result = assistantMessage.getText();
            log.info(getName() + "的思考: " + result);
            log.info(getName() + "的选择了: " + toolCalls.size() +" 个工具来使用");
            String tooCallInfo = toolCalls.stream()
                    .map(toolCall -> String.format("工具名称： %S,参数%s", toolCall.name(), toolCall.arguments()))
                    .collect(Collectors.joining("\n"));
            log.info(tooCallInfo);
            // 如果不需要调用工具返回 false
            if (toolCalls.isEmpty()){
                // 记录助手消息
                getMessageList().add(assistantMessage);
                return false;
            }else {
                // 需要调用工具，无需记录，因为调用工具时会自动记录
                return true;
            }
        }catch (Exception e){
            log.error(getName() + "的思考发生错误:"+e.getMessage());
            getMessageList().add(new AssistantMessage("处理时遇到了错误"+e.getMessage()));
            return false;
        }
    }

    /**
     * 执行调用结果 并处理结束
     * @return 结果
     */
    @Override
    public String act() {
        if (!toolCallingResponse.hasToolCalls()){
            return "没有工具需要调用";
        }
        // 调用工具
        Prompt prompt = new Prompt(getMessageList(), this.chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallingResponse);
        // 记录消息上下文 conversationHistory 已经包含了助手消息和工具调用的返回结果
        setMessageList(toolExecutionResult.conversationHistory());
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        // 判断是否调用了终止工具
        boolean doTerminate = toolResponseMessage.getResponses().stream()
                .anyMatch(response -> "doTerminate".equals(response.name()));
        if (doTerminate){
            // 任务结束
            setState(AgentState.FINISHED);
        }
        String results = toolResponseMessage.getResponses().stream()
                .map(response -> "工具" + response.name() + "返回结果" + response.responseData())
                .collect(Collectors.joining("\n"));
        log.info(results);
        return results;
    }
}
