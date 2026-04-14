package com.mapler.entity.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class QrCodeDto implements Serializable {
    private String state;
    private String qrcodeUrl;
    private String ipAddress;
    private String status;
    private String openId;
}
