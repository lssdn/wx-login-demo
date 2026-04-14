package com.mapler.utils;

import com.mapler.entity.dto.DownloadAvatarDto;
import com.mapler.exception.BusinessException;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtils {
    public MultipartFile downloadFileAsMultipart(String fileUrl) {
        try {
            DownloadAvatarDto avatarDto = OKHttpUtils.getByteFile(fileUrl);
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            return new MockMultipartFile(fileName, fileName, avatarDto.getContentType(), avatarDto.getBytes());
        } catch (Exception e) {
            throw new BusinessException("下载远程文件失败：" + e.getMessage());
        }

    }
}
