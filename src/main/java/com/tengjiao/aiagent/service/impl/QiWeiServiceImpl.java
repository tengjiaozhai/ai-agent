package com.tengjiao.aiagent.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tengjiao.aiagent.config.QiWeiConfig;
import com.tengjiao.aiagent.entity.*;
import com.tengjiao.aiagent.service.QiWeiService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.Validate;
import org.springframework.stereotype.Service;

/**
 * @author tengjiao
 * @since 2025-10-11 16:12
 */
@Service
@Slf4j
public class QiWeiServiceImpl implements QiWeiService {

    @Resource
    private QiWeiConfig qiWeiConfig;

    private String token = "";

    @Override
    public String getToken() {
        String url = qiWeiConfig.getAccessTokenUrl() + "?corpid=" + qiWeiConfig.getCorpId() + "&corpsecret=" + qiWeiConfig.getSecret();
        String response = HttpUtil.get(url);
        Validate.isTrue(response != null, "获取token失败");
        JSONObject jsonObject = JSON.parseObject(response);
        if (jsonObject.getInteger("errcode") == 0) {
            token = jsonObject.getString("access_token");
            return token;
        }
        throw new RuntimeException("获取token失败: " + response);
    }

    @Override
    public String handleCallback(QiWeiCallback callback) {
        log.info("企微回调: {}", callback);
        QiWeiSyncMsgRequest request = new QiWeiSyncMsgRequest();
        request.setToken(callback.getToken());
        request.setOpenKfId(callback.getOpenKfId());
        QiWeiSyncMsgResponse qiWeiSyncMsgResponse = syncMsg(request);
        return "success";
    }

    @Override
    public QiWeiSyncMsgResponse syncMsg(QiWeiSyncMsgRequest request) {
        String token = getToken();
        String url = "https://qyapi.weixin.qq.com/cgi-bin/kf/sync_msg?access_token=" + token;
        String json = JSON.toJSONString(request);
        String response = HttpUtil.post(url, json);
        log.info("同步消息结果: {}", response);
        QiWeiSyncMsgResponse syncMsgResponse = JSON.parseObject(response, QiWeiSyncMsgResponse.class);

        if (syncMsgResponse != null && syncMsgResponse.getMsgList() != null) {
            for (QiWeiSyncMsgResponse.QiWeiMsg msg : syncMsgResponse.getMsgList()) {
                processMessage(msg, token);
            }
        }

        return syncMsgResponse;
    }

    @Override
    public QiWeiSyncMsgResponse sendMsg(QiWeiSendMsgRequest msg) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/kf/send_msg?access_token=" + token;
        String json = JSON.toJSONString(msg);
        String response = HttpUtil.post(url, json);
        log.info("同步消息结果: {}", response);
        QiWeiSyncMsgResponse syncMsgResponse = JSON.parseObject(response, QiWeiSyncMsgResponse.class);
        return syncMsgResponse;
    }

    @Override
    public QiWeiSyncMsgResponse getKfList(QiWeiKfRequest request) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/kf/account/list?access_token=" + token;
        String json = JSON.toJSONString(request);
        String response = HttpUtil.post(url, json);
        log.info("同步消息结果: {}", response);
        QiWeiSyncMsgResponse syncMsgResponse = JSON.parseObject(response, QiWeiSyncMsgResponse.class);
        return syncMsgResponse;
    }

    private void processMessage(QiWeiSyncMsgResponse.QiWeiMsg msg, String token) {
        String msgType = msg.getMsgtype();
        if ("text".equals(msgType)) {
            log.info("收到文本消息: {}", msg.getText().getContent());
        } else if ("image".equals(msgType)) {
            downloadMedia(msg.getImage().getMediaId(), token, "image");
        } else if ("voice".equals(msgType)) {
            downloadMedia(msg.getVoice().getMediaId(), token, "voice");
        } else if ("video".equals(msgType)) {
            downloadMedia(msg.getVideo().getMediaId(), token, "video");
        } else if ("file".equals(msgType)) {
            downloadMedia(msg.getFile().getMediaId(), token, "file");
        } else if ("location".equals(msgType)) {
            log.info("收到位置消息: {}, {}, {}", msg.getLocation().getName(), msg.getLocation().getLatitude(), msg.getLocation().getLongitude());
        }
    }

    private void downloadMedia(String mediaId, String token, String type) {
        String url = "https://qyapi.weixin.qq.com/cgi-bin/media/get?access_token=" + token + "&media_id=" + mediaId;
        // 下载到本地临时目录
        String path = "tmp/" + type + "/" + mediaId + ".bin"; // 实际后缀可能需要根据Content-Type判断，这里简化处理
        FileUtil.mkdir("tmp/" + type);
        long size = HttpUtil.downloadFile(url, FileUtil.file(path));
        log.info("下载媒体文件: {}, 大小: {}", path, size);
    }
}
