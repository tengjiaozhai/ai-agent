package com.tengjiao.aiagent.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 企微发送消息请求参数
 *
 * @author tengjiao
 * @since 2025-11-20
 */
@Data
public class QiWeiSendMsgRequest {
    /**
     * 指定接收消息的客户UserID
     */
    @JsonProperty("touser")
    private String toUser;

    /**
     * 指定发送消息的客服账号ID
     */
    @JsonProperty("open_kfid")
    private String openKfId;

    /**
     * 指定消息ID
     */
    @JsonProperty("msgid")
    private String msgId;

    /**
     * 消息类型，此时固定为：text
     */
    @JsonProperty("msgtype")
    private String msgType;

    /**
     * 文本消息
     */
    private Text text;

    @Data
    public static class Text {
        /**
         * 消息内容，最长不超过2048个字节
         */
        private String content;
    }
}
