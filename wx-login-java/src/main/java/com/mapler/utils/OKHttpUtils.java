package com.mapler.utils;

import com.mapler.entity.dto.DownloadAvatarDto;
import com.mapler.entity.enums.ResponseCodeEnum;
import com.mapler.exception.BusinessException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OKHttpUtils {
    private static final int TIME_OUT_SECONDS = 5;
    private static Logger logger = LoggerFactory.getLogger(OKHttpUtils.class);

    private static OkHttpClient.Builder getClientBuilder() {
        OkHttpClient.Builder clientBuilder = new OkHttpClient.Builder().followRedirects(false).retryOnConnectionFailure(false);
        clientBuilder.connectTimeout(TIME_OUT_SECONDS, TimeUnit.SECONDS).readTimeout(TIME_OUT_SECONDS, TimeUnit.SECONDS);
        return clientBuilder;
    }

    private static Request.Builder getRequestBuilder(Map<String, String> header) {
        Request.Builder requestBuilder = new Request.Builder();
        if (null != header) {
            for (Map.Entry<String, String> map : header.entrySet()) {
                String key = map.getKey();
                String value;
                if (map.getValue() == null) {
                    value = "";
                } else {
                    value = map.getValue();
                }
                requestBuilder.addHeader(key, value);
            }
        }
        return requestBuilder;
    }

    public static String getRequest(String url) throws BusinessException {
        ResponseBody responseBody = null;
        try {
            OkHttpClient.Builder clientBuilder = getClientBuilder();
            Request.Builder requestBuilder = getRequestBuilder(null);
            OkHttpClient client = clientBuilder.build();
            Request request = requestBuilder.url(url).build();
            Response response = client.newCall(request).execute();
            responseBody = response.body();
            return responseBody.string();
        } catch (SocketTimeoutException | ConnectException e) {
            logger.error("OKHttp POST 请求超时,url:{}", url, e);
            throw new BusinessException(ResponseCodeEnum.CODE_900);
        } catch (Exception e) {
            logger.error("OKHttp GET 请求异常", e);
            return null;
        } finally {
            if (responseBody != null) {
                responseBody.close();
            }
        }
    }

    /**
     * 下载远程文件并转为 DownloadAvatarDto，适合图片、音视频等二进制内容
     *
     * @param url 远程文件地址
     * @return 文件的二进制数据
     */
    public static DownloadAvatarDto getByteFile(String url) {
        Request.Builder requestBuilder = getRequestBuilder(null);
        OkHttpClient.Builder clientBuilder = getClientBuilder();
        OkHttpClient client = clientBuilder.build();
        Request request = requestBuilder.url(url).build();
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new BusinessException("下载文件失败，状态码：" + response.code());
            }
            ResponseBody body = response.body();
            if (body == null) {
                throw new BusinessException("下载文件失败，响应体为空");
            }
            String contentType = response.header("Content-Type");
            DownloadAvatarDto avatarDto = new DownloadAvatarDto();
            avatarDto.setBytes(body.bytes());
            avatarDto.setContentType(contentType);
            return avatarDto;
        } catch (Exception e) {
            throw new BusinessException("下载远程文件失败：" + e.getMessage());
        }
    }
}
