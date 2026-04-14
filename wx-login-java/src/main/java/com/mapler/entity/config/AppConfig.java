package com.mapler.entity.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class AppConfig {
    @Value("${wx.login.url}")
    private String wxLoginUrl;

    @Value("${wx.login.error.url}")
    private String wxLoginErrorUrl;

    @Value("${wx.getOpenId.url}")
    private String wxGetOpenIdUrl;

    @Value("${wx.getUserInfo.url}")
    private String wxGetUserInfoUrl;

    @Value("${wx.login.appId}")
    private String wxLoginAppId;

    @Value("${wx.login.appSecret}")
    private String wxLoginAppSecret;
}
