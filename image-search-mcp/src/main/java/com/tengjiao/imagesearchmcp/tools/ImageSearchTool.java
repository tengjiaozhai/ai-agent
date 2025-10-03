package com.tengjiao.imagesearchmcp.tools;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 图片搜索工具
 *
 * @author 沈鸣杰
 * @since 2025-10-04 00:11
 */
@Service
public class ImageSearchTool {

    private static final String API_KEY = "VUoE51NkqXOAbvgLfPQPkb7uwWZaus96qNtU4iNq8mlpNwg0UyohYEZB";

    private static final String API_URL = "https://api.pexels.com/v1/search";

    @Tool(description = "search image by keyword from web")
    public String searchImage(@ToolParam(description = "keyword") String query) {
        try {
            return String.join("\n", searchMediumImages(query));
        } catch (Exception e) {
            return "Error search image: " + e.getMessage();
        }
    }

    public List<String> searchMediumImages(String query){
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", API_KEY);

        Map<String, Object> params = new HashMap<>();
        params.put("query", query);

        String response = HttpUtil.createGet(API_URL)
                .addHeaders(headers)
                .form(params)
                .execute()
                .body();

        return JSONUtil.parseObj(response)
                .getJSONArray("photos")
                .stream()
                .map(obj -> (JSONObject)obj)
                .map(photo -> photo.getJSONObject("src"))
                .map(photo -> photo.getStr("medium"))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }
}
