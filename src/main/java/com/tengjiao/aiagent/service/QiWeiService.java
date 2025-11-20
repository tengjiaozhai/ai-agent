package com.tengjiao.aiagent.service;

import com.tengjiao.aiagent.entity.QiWeiCallback;
import com.tengjiao.aiagent.entity.QiWeiSyncMsgRequest;
import com.tengjiao.aiagent.entity.QiWeiSyncMsgResponse;

/**
 * 企微服务
 *
 * @author tengjiao
 * @since 2025-10-11 16:11
 */
public interface QiWeiService {
    /**
     * 获取token
     *
     * @return token
     */
    String getToken();

    /**
     * 处理回调
     *
     * @param callback 回调参数
     * @return 处理结果
     */
    String handleCallback(QiWeiCallback callback);

    /**
     * 同步消息
     *
     * @param request 请求参数
     * @return 消息列表
     */
    QiWeiSyncMsgResponse syncMsg(QiWeiSyncMsgRequest request);
}
