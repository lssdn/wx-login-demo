package com.mapler.redis;

import com.mapler.entity.constants.Constants;
import com.mapler.entity.dto.QrCodeDto;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class RedisComponent {
    @Resource
    private RedisUtils redisUtils;

    public void cacheWxLoginQrCode(QrCodeDto qrCodeDto) {
        redisUtils.setex(Constants.REDIS_KEY_WX_LOGIN_QRCODE + qrCodeDto.getState(), qrCodeDto, Constants.REDIS_KEY_EXPIRES_ONE_MIN * 2);
    }

    public QrCodeDto getCacheWxLoginQrCode(String state) {
        return (QrCodeDto) redisUtils.get(Constants.REDIS_KEY_WX_LOGIN_QRCODE + state);
    }
}
