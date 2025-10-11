package com.tengjiao.aiagent.controller;

import com.tengjiao.aiagent.service.QiWeiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 企微接口层
 *
 * @author tengjiao
 * @since 2025-10-11 16:16
 */
@RestController
@RequestMapping("/qiwei")
@Tag(name = "企微服务", description = "企微服务")
public class QiWeiController {

    @Resource
    private QiWeiService qiWeiService;

    @RequestMapping("/getToken")
    @Operation(summary = "获取token")
    public String getToken() {
        return qiWeiService.getToken();
    }
}
