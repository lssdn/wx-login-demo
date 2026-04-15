package com.mapler.controller;

import com.mapler.entity.config.AppConfig;
import com.mapler.entity.constants.Constants;
import com.mapler.entity.dto.QrCodeDto;
import com.mapler.entity.dto.SessionWebUserDto;
import com.mapler.entity.enums.ResponseCodeEnum;
import com.mapler.entity.vo.ResponseVO;
import com.mapler.exception.BusinessException;
import com.mapler.redis.RedisComponent;
import com.mapler.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.constraints.NotEmpty;
import java.net.URI;

@RestController
@Validated
@Slf4j
public class AccountController extends ABaseController {
    @Resource
    private UserInfoService userInfoService;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private AppConfig appConfig;

    /**
     * @param request 当前 HTTP 请求对象，用于获取IP地址
     * @return 返回二维码信息，前端解析其中的qrcodeUrl转化为二维码供用户扫描
     */
    @RequestMapping("/wx/login/gen-qr")
    public ResponseVO genQrCode(HttpServletRequest request) {
        String ip = getIpAddr(request);
        QrCodeDto qrCodeDto = userInfoService.genQrCode(ip);
        return getSuccessResponseVO(qrCodeDto);
    }

    /**
     * @param code  微信回调返回的code
     * @param state genQrCode中生成的二维码唯一标识码
     * @return 回调逻辑处理成功后重定向回指定页面
     */
    @RequestMapping("/wx/login/oauth_callback")
    public ResponseEntity oauthCallback(@RequestParam("code") String code,
                                        @RequestParam("state") String state) {
        try {
            // 回调成功后重定向回前端页面
            URI redirectUri = URI.create(appConfig.getWxLoginUrl() + state + "&status=authorized");
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(redirectUri);
            QrCodeDto cacheWxLoginState = redisComponent.getCacheWxLoginQrCode(state);
            if (null == cacheWxLoginState) {
                throw new BusinessException(ResponseCodeEnum.CODE_901);
            }
            if (Constants.WX_LOGIN_QRCODE_STATUS_AUTHORIZED.equals(cacheWxLoginState.getStatus())) {
                return new ResponseEntity<>(headers, HttpStatus.FOUND);//已经完成授权
            }
            userInfoService.oauthCallback(code, state);
            return new ResponseEntity<>(headers, HttpStatus.FOUND);  // 302 重定向
        } catch (Exception e) {
            log.error("微信登录回调处理失败", e);
            // 回调失败重定向到错误页
            URI redirectUri = URI.create(appConfig.getWxLoginErrorUrl());
            HttpHeaders headers = new HttpHeaders();
            headers.setLocation(redirectUri);
            return new ResponseEntity<>(headers, HttpStatus.FOUND);
        }
    }

    /**
     * @param state 二维码唯一标识码
     * @return 通过二维码唯一标识 查询二维码状态并返回
     */
    @RequestMapping("/wx/login/check_status")
    public ResponseVO checkStatus(@NotEmpty String state) {
        QrCodeDto cacheWxLoginState = redisComponent.getCacheWxLoginQrCode(state);
        if (cacheWxLoginState == null) {
            // 状态已失效或不存在，说明二维码已过期
            return getSuccessResponseVO(Constants.WX_LOGIN_QRCODE_STATUS_EXPIRED); // 返回自定义状态码或状态字符串
        }
        return getSuccessResponseVO(cacheWxLoginState.getStatus());
    }

    /**
     * @param session 当前会话对象，用于在服务器端保存用户属性
     * @param state   二维码唯一标识
     * @return 返回SessionWebUserDto 包含用户信息给前端解析使用以模拟登录
     */
    @RequestMapping("/wx/login/simulate_login")
    public ResponseVO simulateLogin(HttpSession session,
                                    @NotEmpty String state) {
        SessionWebUserDto sessionWebUserDto = userInfoService.simulateLogin(state);
        session.setAttribute(Constants.WEB_SESSION_KEY, sessionWebUserDto);
        return getSuccessResponseVO(sessionWebUserDto);
    }
}
