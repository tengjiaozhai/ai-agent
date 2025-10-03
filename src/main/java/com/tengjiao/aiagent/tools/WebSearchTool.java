package com.tengjiao.aiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 联网搜索工具
 *
 * @author 沈鸣杰
 * @since 2025-10-03 15:57
 */

public class WebSearchTool {

    private static final String SEARCH_URL = "https://www.searchapi.io/api/v1/search";

    private  final String API_KEY ;

    public WebSearchTool(String apiKey) {
        API_KEY = apiKey;
    }

    @Tool(description = "Search for information from Baidu search Engine")
    public String searchWeb(@ToolParam(description = "Search query keyword") String query){
        Map<String ,Object> params = Map.of(
                "api_key", API_KEY,
                "q", query,
                "engine", "baidu"
        );
        try {
            String response = HttpUtil.get(SEARCH_URL, params);
            JSONObject jsonObject = JSONUtil.parseObj(response);
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            List<Object> objects = organicResults.subList(0, Math.min(5, organicResults.size()));
            String result = objects.stream().map(obj -> {
                JSONObject item = (JSONObject) obj;
                return item.toString();
            }).collect(Collectors.joining("\n"));
            return result;
        } catch (Exception e) {
            return "Error searching Baidu"+e.getMessage();
        }
    }
}
