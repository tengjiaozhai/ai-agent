package com.tengjiao.aiagent.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 健康检测
 *
 * @author tengjiao
 * @since 2025-09-23 18:41
 */
@RestController
@RequestMapping("/health")
@Tag(name = "健康检测", description = "健康检测")
public class HealthController {

    @GetMapping
    @Operation(summary = "健康检测")
    public String healthCheck() {
        return "ok";
    }
}
