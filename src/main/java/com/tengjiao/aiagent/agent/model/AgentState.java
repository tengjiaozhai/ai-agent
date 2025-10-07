package com.tengjiao.aiagent.agent.model;

/**
 * 执行状态
 *
 * @author 沈鸣杰
 * @since 2025-10-07 13:37
 */
public enum AgentState {

    /**
     * 空闲
     */
    IDLE,
    /**
     * 运行中
     */
    RUNNING,
    /**
     * 已完成
     */
    FINISHED,
    /**
     * 错误
     */
     ERROR
}
