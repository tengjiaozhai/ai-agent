package com.tengjiao.aiagent.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * 企微客服请求参数
 *
 * @author tengjiao
 * @since 2025-11-20 18:12
 */
@Data
public class QiWeiKfRequest {
    /**
     * 偏移量
     */
    @JsonProperty("offset")
    private Integer offset = 0;

    /**
     * 每页大小
     */
    @JsonProperty("limit")
    private Integer limit = 100;
}
