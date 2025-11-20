package com.tengjiao.aiagent.entity;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import lombok.Data;

/**
 * 企微客服回调实体
 *
 * @author tengjiao
 * @since 2025-11-20
 */
@Data
@JacksonXmlRootElement(localName = "xml")
public class QiWeiCallback {

    /**
     * 微信客服企业ID
     */
    @JacksonXmlProperty(localName = "ToUserName")
    private String toUserName;

    @JacksonXmlProperty(localName = "CreateTime")
    private Long createTime;

    /**
     * 消息类型
     */
    @JacksonXmlProperty(localName = "MsgType")
    private String msgType;

    /**
     * 事件类型
     */
    @JacksonXmlProperty(localName = "Event")
    private String event;

    /**
     * 验证Token
     */
    @JacksonXmlProperty(localName = "Token")
    private String token;

    /**
     * 客服OpenKfId
     */
    @JacksonXmlProperty(localName = "OpenKfId")
    private String openKfId;
}
