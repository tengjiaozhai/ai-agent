package com.tengjiao.aiagent.controller;

import com.tengjiao.aiagent.entity.QiWeiKfRequest;
import com.tengjiao.aiagent.entity.QiWeiSendMsgRequest;
import com.tengjiao.aiagent.entity.QiWeiSyncMsgResponse;
import com.tengjiao.aiagent.service.QiWeiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import com.tengjiao.aiagent.entity.QiWeiCallback;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @GetMapping("/getToken")
    @Operation(summary = "获取token")
    public String getToken() {
        return qiWeiService.getToken();
    }

    @Operation(summary = "获取消息")
    @GetMapping("/getMsg")
    public String getMsg() {
        return "getMsg";
    }

    @Operation(summary = "企微客服回调")
    @PostMapping(value = "/callback", consumes = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE})
    public String callback(@RequestBody QiWeiCallback callback) {
        return qiWeiService.handleCallback(callback);
    }

    @Operation(summary = "发送消息")
    @PostMapping("/sendMsg")
    public QiWeiSyncMsgResponse sendMsg(@RequestBody QiWeiSendMsgRequest msg) {
        return qiWeiService.sendMsg(msg);
    }

    @Operation(summary = "获取客服列表")
    @PostMapping("/getKfList")
    public QiWeiSyncMsgResponse getKfList(@RequestBody QiWeiKfRequest request) {
        return qiWeiService.getKfList(request);
    }
}
