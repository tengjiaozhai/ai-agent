package com.tengjiao.aiagent.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 企微配置类
 *
 * @author tengjiao
 * @since 2025-09-18 11:30
 */
@Configuration
@ConfigurationProperties(prefix = "wechat")
@Data
public class QiWeiConfig {

    private String corpId;

    private String secret;

    private String agentId;

    private String webhook;

    private String accessTokenUrl;

    private String departmentListUrl;

    private String departmentMembersUrl;

    private String webhookSendUrl;
}
