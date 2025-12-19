package com.lostfound.common.utils;

import com.alibaba.fastjson.JSONObject;
import com.lostfound.common.properties.WeChatProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class WeChatUtil {

    @Autowired
    private WeChatProperties weChatProperties;

    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/cgi-bin/token";
    private static final String MSG_SEC_CHECK_URL = "https://api.weixin.qq.com/wxa/msg_sec_check";

    public String getAccessToken() {
        // Note: For production, access_token should be cached in Redis for 7200s.
        // Here we just fetch it every time for MVP simplicity (limit: 2000/day).
        Map<String, String> paramMap = new HashMap<>();
        paramMap.put("grant_type", "client_credential");
        paramMap.put("appid", weChatProperties.getAppid());
        paramMap.put("secret", weChatProperties.getSecret());

        String json = HttpClientUtil.doGet(ACCESS_TOKEN_URL, paramMap);
        JSONObject jsonObject = JSONObject.parseObject(json);
        if (jsonObject.containsKey("access_token")) {
            return jsonObject.getString("access_token");
        }
        log.error("Get access token failed: {}", json);
        return null;
    }

    public boolean checkText(String content) {
        String token = getAccessToken();
        if (token == null) return true; // Fail open if token fails for MVP
        
        try {
            Map<String, String> paramMap = new HashMap<>();
            paramMap.put("content", content);
            
            String url = MSG_SEC_CHECK_URL + "?access_token=" + token;
            
            String json = HttpClientUtil.doPost4Json(url, paramMap);
            JSONObject jsonObject = JSONObject.parseObject(json);
            
            if (jsonObject.getInteger("errcode") == 0) {
                return true;
            } else if (jsonObject.getInteger("errcode") == 87014) {
                 log.warn("Content sensitive: {}", content);
                 return false;
            } else {
                 log.error("Check text failed: {}", json);
                 return true; // Assume safe if api error
            }
        } catch (Exception e) {
            log.error("Check text exception", e);
            return true;
        }
    }
}
