package com.mapler.service.impl;

import com.mapler.entity.config.AppConfig;
import com.mapler.entity.constants.Constants;
import com.mapler.entity.dto.QrCodeDto;
import com.mapler.entity.dto.SessionWebUserDto;
import com.mapler.entity.dto.WeChatUserInfoDto;
import com.mapler.exception.BusinessException;
import com.mapler.redis.RedisComponent;
import com.mapler.service.UserInfoService;
import com.mapler.utils.FileUtils;
import com.mapler.utils.JsonUtils;
import com.mapler.utils.OKHttpUtils;
import com.mapler.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.Map;
import java.util.UUID;

@Service("userInfoService")
@Slf4j
public class UserInfoServiceImpl implements UserInfoService {
//    @Resource
//    private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

    @Resource
    private AppConfig appConfig;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private FileUtils fileUtils;

    @Override
    public QrCodeDto genQrCode(String ip) {
        String state = UUID.randomUUID().toString();//二维码唯一标识
        QrCodeDto qrCodeDto = new QrCodeDto();
        qrCodeDto.setState(state);
        qrCodeDto.setQrcodeUrl(appConfig.getWxLoginUrl() + state);
        qrCodeDto.setIpAddress(ip);
        qrCodeDto.setStatus(Constants.WX_LOGIN_QRCODE_STATUS_PENDING);//二维码状态
        redisComponent.cacheWxLoginQrCode(qrCodeDto);
        return qrCodeDto;
    }

    @Override
    public void oauthCallback(String code, String state) {
        String appId = appConfig.getWxLoginAppId();
        String appSecret = appConfig.getWxLoginAppSecret();
        String openIdUrl = String.format(appConfig.getWxGetOpenIdUrl(), appId, appSecret, code);
        String openIdResponse = OKHttpUtils.getRequest(openIdUrl);
        Map<String, String> openIdMap = JsonUtils.convertJson2Obj(openIdResponse, Map.class);
        //         返回示例
        //        {
        //            "access_token":"ACCESS_TOKEN",
        //                "expires_in":7200,
        //                "refresh_token":"REFRESH_TOKEN",
        //                "openid":"OPENID",
        //                "scope":"SCOPE",
        //                "is_snapshotuser": 1,
        //                "unionid": "UNIONID"
        //        }
        String openId = openIdMap.get("openid");
        String accessToken = openIdMap.get("access_token");
        if (StringTools.isEmpty(openId) || StringTools.isEmpty(accessToken)) {
            throw new BusinessException("无法获取openid或access_token,请检查配置");
        }
        //获取用户信息
        String getUserInfoUrl = String.format(appConfig.getWxGetUserInfoUrl(), accessToken, openId);
        String userInfoResponse = OKHttpUtils.getRequest(getUserInfoUrl);
        WeChatUserInfoDto weChatUserInfoDto = JsonUtils.convertJson2Obj(userInfoResponse, WeChatUserInfoDto.class);
        //        返回示例
        //        {
        //            "openid": "OPENID",
        //                "nickname": NICKNAME,
        //                "sex": 1,
        //                "province":"PROVINCE",
        //                "city":"CITY",
        //                "country":"COUNTRY",
        //                "headimgurl":"https://thirdwx.qlogo.cn/mmopen/g3MonUZtNHkdmzicIlibx6iaFqAc56vxLSUfpb6n5WKSYVY0ChQKkiaJSgQ1dZuTOgvLLrhJbERQQ4eMsv84eavHiaiceqxibJxCfHe/46",
        //                "privilege":[ "PRIVILEGE1" "PRIVILEGE2"     ],
        //            "unionid": "o6_bmasdasdsad6_2sgVt7hMZOPfL"
        //        }
        String nickname = weChatUserInfoDto.getNickname();
        Integer sex = weChatUserInfoDto.getSex();
        //至此我们已经从微信拿到了用户信息，可以开始处理自己的业务逻辑了
        //例如：用户信息入表
        //注意 微信侧值为1时是男性，值为2时是女性，值为0时是未知
//        UserInfo dbInfo = userInfoMapper.selectByUserId(openId);
//        if (null == dbInfo) {
//            //新增
//            UserInfo userInfo = new UserInfo();
//            userInfo.setUserId(openId);
//            //塞入一些必要的值 此处代码省略
//            userInfoMapper.insert(userInfo);
//        } else {
//            //修改
//            dbInfo.setNickName(nickname);
//            dbInfo.setSex(sex);
//            userInfoMapper.updateByUserId(dbInfo, openId);
//        }
        //处理头像
        String avatarUrl = weChatUserInfoDto.getHeadimgurl();
        if (!StringTools.isEmpty(avatarUrl)) {
            MultipartFile avatarFile = fileUtils.downloadFileAsMultipart(avatarUrl);
            //然后把下载好的头像上传到自己的服务器，后续逻辑请按你的需求补足
        }
        QrCodeDto cacheWxLoginState = redisComponent.getCacheWxLoginQrCode(state);
        cacheWxLoginState.setStatus(Constants.WX_LOGIN_QRCODE_STATUS_AUTHORIZED);
        cacheWxLoginState.setOpenId(openId);
        redisComponent.cacheWxLoginQrCode(cacheWxLoginState);//更新二维码状态为已授权，供前端轮询
    }

    @Override
    public SessionWebUserDto simulateLogin(String state) {
        QrCodeDto cacheWxLoginState = redisComponent.getCacheWxLoginQrCode(state);
        if (null == cacheWxLoginState || !Constants.WX_LOGIN_QRCODE_STATUS_AUTHORIZED.equals(cacheWxLoginState.getStatus())) {
            //未完成授权
            throw new BusinessException(com.mapler.entity.enums.ResponseCodeEnum.CODE_600);
        }
        String userId = cacheWxLoginState.getOpenId();
        if (StringTools.isEmpty(userId)) {
            //未获取到openId
            throw new BusinessException(com.mapler.entity.enums.ResponseCodeEnum.CODE_600);
        }
//        UserInfo dbInfo = userInfoMapper.selectByUserId(userId);
//        if (null == dbInfo) {
//            //用户不存在
//            throw new BusinessException(com.mapler.entity.enums.ResponseCodeEnum.CODE_600);
//        }
//        UserInfo updateInfo = new UserInfo();
        String ip = cacheWxLoginState.getIpAddress();
        String ipAddress = getIpAddress(ip);
//        updateInfo.setLastLoginIp(ip);
//        updateInfo.setLastLoginIpAddress(ipAddress);
//        updateInfo.setLastLoginTime(new Date());
//        userInfoMapper.updateByUserId(updateInfo, userId);

        SessionWebUserDto sessionUser = new SessionWebUserDto();
//        sessionUser.setUserId(dbInfo.getUserId());
//        sessionUser.setNickName(dbInfo.getNickName());
        sessionUser.setProvince(ipAddress);
        //管理员信息请自行配置管理员配置后再设置 这里先写死为false
        sessionUser.setAdmin(false);
        return sessionUser;
    }

    public String getIpAddress(String ip) {
        try {
            String url = "https://whois.pconline.com.cn/ipJson.jsp?json=true&ip=" + ip;
            String responseJson = OKHttpUtils.getRequest(url);
            if (null == responseJson) {
                return Constants.NO_ADDRESS;
            }
            Map<String, String> addressInfo = JsonUtils.convertJson2Obj(responseJson, Map.class);
            String province = addressInfo.get("pro");
            return province.isEmpty() ? Constants.NO_ADDRESS : province;
        } catch (Exception e) {
            log.error("获取IP地址失败", e);//获取失败了也不应该影响正常使用，后台提示即可
        }
        return Constants.NO_ADDRESS;
    }
}
