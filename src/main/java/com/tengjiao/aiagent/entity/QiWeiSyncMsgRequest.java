package com.tengjiao.aiagent.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 企微同步消息请求参数
 *
 * @author tengjiao
 * @since 2025-11-20
 */
@Data
public class QiWeiSyncMsgRequest {
    /**
     * 上一次调用时返回的next_cursor，第一次拉取可以不填
     */
    private String cursor;

    /**
     * 回调事件返回的token字段
     */
    private String token;

    /**
     * 期望请求的数据量
     */
    private Integer limit;

    /**
     * 语音消息类型
     */
    @JsonProperty("voice_format")
    private Integer voiceFormat;

    /**
     * 指定拉取某个客服账号的消息
     */
    @JsonProperty("open_kfid")
    private String openKfId;
}
