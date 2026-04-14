package com.mapler.entity.constants;

public class Constants {
    public static final String NO_ADDRESS = "未知";
    public static final String WEB_SESSION_KEY = "web_session_key";
    public static final Integer REDIS_KEY_EXPIRES_ONE_MIN = 60;
    private static final String REDIS_KEY_PREFIX = "mapler:";
    public static final String REDIS_KEY_WX_LOGIN_QRCODE = REDIS_KEY_PREFIX + "wxlogin:";
    public static final String WX_LOGIN_QRCODE_STATUS_PENDING = "pending";
    public static final String WX_LOGIN_QRCODE_STATUS_AUTHORIZED = "authorized";
    public static final String WX_LOGIN_QRCODE_STATUS_EXPIRED = "expired";

}
