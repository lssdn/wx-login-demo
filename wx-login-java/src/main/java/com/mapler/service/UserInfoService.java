package com.mapler.service;

import com.mapler.entity.dto.QrCodeDto;
import com.mapler.entity.dto.SessionWebUserDto;


public interface UserInfoService {
    QrCodeDto genQrCode(String ip);

    void oauthCallback(String code, String state);

    SessionWebUserDto simulateLogin(String state);
}