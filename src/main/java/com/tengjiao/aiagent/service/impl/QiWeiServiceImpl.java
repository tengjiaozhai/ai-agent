package com.tengjiao.aiagent.service.impl;

import cn.hutool.http.HttpUtil;
import com.tengjiao.aiagent.config.QiWeiConfig;
import com.tengjiao.aiagent.service.QiWeiService;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.Validate;
import org.springframework.stereotype.Service;

/**
 * @author tengjiao
 * @since 2025-10-11 16:12
 */
@Service
public class QiWeiServiceImpl implements QiWeiService {

    @Resource
    private QiWeiConfig qiWeiConfig;

    @Override
    public String getToken() {
        String url = qiWeiConfig.getAccessTokenUrl() + "?corpid=" + qiWeiConfig.getCorpId() + "&corpsecret="+qiWeiConfig.getSecret();
        String token = HttpUtil.get(url);
        Validate.isTrue(token != null, "获取token失败");
        return token;
    }
}
