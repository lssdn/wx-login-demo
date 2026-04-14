

# 微信扫码登录 Demo

基于 Spring Boot 2.x + Vue 3 + Vite 实现的微信扫码登录演示项目。

## 项目简介

本项目是一个完整的微信扫码登录解决方案，采用前后端分离架构：
- **后端**：Spring Boot
- **前端**：Vue 3 + Vite
- **缓存**：Redis

实现了微信二维码登录的核心流程，包括生成二维码、OAuth 回调、登录状态检查等完整功能。

## 技术栈

### 后端
- Spring Boot 2.x
- MyBatis
- Redis
- OkHttp

### 前端
- Vue 3
- Vite
- Vue Router
- Sass

## 功能特性

- 微信扫码登录
- 二维码生成与缓存
- OAuth 回调处理
- 模拟登录（测试环境）
- 用户会话管理

## 快速开始

### 开发环境

- JDK 1.8.0_391
- Node.js v22.18.0
- Redis

### 后端启动

```bash
cd wx-login-java

# 配置 application.properties 中的微信参数
# wx.login.url=此处填写你的微信侧展示的前端页面地址 例如 https://mapler.site/wx/start?state=
# wx.login.error.url=此处填写你的微信侧发生错误时展示的前端页面地址 例如 https://mapler.site/error
# wx.login.appId=此处填写你的appId
# wx.login.appSecret=此处填写你的appSecret
# wx.getOpenId.url=https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code
# wx.getUserInfo.url=https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s&lang=zh_CN

# 启动应用
mvn spring-boot:run
```

服务默认启动在 6060 端口。

### 前端启动

```bash
cd wx-login-front

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端默认启动在 3000 端口。

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/wx/login/gen-qr` | POST | 生成登录二维码 |
| `/wx/login/oauth_callback` | GET | 微信 OAuth 回调，后端处理后返回 302 重定向至前端 |
| `/wx/login/check_status` | POST | 检查扫码状态 |
| `/wx/login/simulate_login` | POST | 模拟登录（测试用） |

## 配置说明

在 `application.properties` 中配置以下微信参数：

```properties
# 微信登录配置
wx.login.url=此处填写你的微信侧展示的前端页面地址 例如 https://mapler.site/wx/start?state=
wx.login.error.url=此处填写你的微信侧发生错误时展示的前端页面地址 例如 https://mapler.site/error
wx.login.appId=此处填写你的appId
wx.login.appSecret=此处填写你的appSecret
wx.getOpenId.url=https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code
wx.getUserInfo.url=https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s&lang=zh_CN
```

## 目录结构

```
wx-login-demo/
├── wx-login-front/          # 前端项目
│   ├── src/
│   │   ├── views/          # 页面组件
│   │   ├── utils/         # 工具函数
│   │   └── router/         # 路由配置
│   └── vite.config.js
│
└── wx-login-java/          # 后端项目
    └── src/main/java/com/mapler/
        ├── controller/    # 控制器
        ├── service/        # 业务逻辑
        ├── entity/        # 实体类
        ├── redis/         # Redis 工具
        └── utils/         # 工具类
```

## 登录流程

1. 用户在 PC 页面访问登录页，前端调用 `/wx/login/gen-qr` 获取二维码；
2. 后端生成唯一 `state` 并缓存二维码信息到 Redis；
3. 用户使用微信扫描二维码；
4. 微信打开授权页（手机端），用户同意授权；
5. 微信回调到后端 `/wx/login/oauth_callback`；
6. 后端处理成功后重定向至前端页面 `wx.login.url`；
7. 手机端前端根据 URL 参数确认授权成功；
8. PC 端可通过轮询 `/wx/login/check_status` 接收登录完成通知。

## License

MIT License