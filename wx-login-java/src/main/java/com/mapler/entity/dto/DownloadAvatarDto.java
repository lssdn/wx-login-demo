package com.mapler.entity.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class DownloadAvatarDto implements Serializable {
    private byte[] bytes;
    private String contentType;
}
