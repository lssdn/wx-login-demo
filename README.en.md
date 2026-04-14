

# WeChat QR Login Demo

A demonstration project implementing **WeChat QR code login** based on **Spring Boot 2.x + Vue 3 + Vite**.

---

## Overview

This project provides a complete **WeChat QR login solution** using a fully decoupled front‑end/back‑end architecture:

- **Backend:** Spring Boot  
- **Frontend:** Vue 3 + Vite  
- **Cache:** Redis  

It implements the full flow of WeChat QR login — QR code generation, OAuth callback handling, login status checking, and simulated login.

---

## Tech Stack

### Backend
- Spring Boot 2.x  
- MyBatis  
- Redis  
- OkHttp  

### Frontend
- Vue 3  
- Vite  
- Vue Router  
- Sass  

---

## Features

- WeChat QR code login  
- QR code generation & caching  
- OAuth callback handling  
- Simulated login (for test environments)  
- User session management  

---

## Quick Start

### Development Environment

- **JDK:** 1.8.0_391  
- **Node.js:** v22.18.0  
- **Redis**

---

### Start the Backend

```bash
cd wx-login-java

# Configure WeChat parameters in application.properties
# wx.login.url=Frontend URL for displaying the WeChat page, e.g. https://mapler.site/wx/start?state=
# wx.login.error.url=Frontend error page URL, e.g. https://mapler.site/error
# wx.login.appId=Your WeChat AppID
# wx.login.appSecret=Your WeChat AppSecret
# wx.getOpenId.url=https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code
# wx.getUserInfo.url=https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s&lang=zh_CN

# Start the application
mvn spring-boot:run
```

Backend service runs on port **6060** by default.

---

### Start the Frontend

```bash
cd wx-login-front

# Install dependencies
npm install

# Start dev server
npm run dev
```

Frontend runs on port **3000** by default.

---

## API Endpoints

| Endpoint | Method | Description |
|-----------|---------|-------------|
| `/wx/login/gen-qr` | **POST** | Generate a login QR code |
| `/wx/login/oauth_callback` | **GET** | WeChat OAuth callback, returns a 302 redirect to the frontend |
| `/wx/login/check_status` | **POST** | Check login/scan status |
| `/wx/login/simulate_login` | **POST** | Simulate login (for testing) |

---

## Configuration

Set the following parameters in `application.properties`:

```properties
# WeChat Login Configuration
wx.login.url=Frontend URL for displaying the WeChat login page, e.g. https://mapler.site/wx/start?state=
wx.login.error.url=Frontend error page, e.g. https://mapler.site/error
wx.login.appId=Your WeChat AppID
wx.login.appSecret=Your WeChat AppSecret
wx.getOpenId.url=https://api.weixin.qq.com/sns/oauth2/access_token?appid=%s&secret=%s&code=%s&grant_type=authorization_code
wx.getUserInfo.url=https://api.weixin.qq.com/sns/userinfo?access_token=%s&openid=%s&lang=zh_CN
```

---

## Project Structure

```
wx-login-demo/
├── wx-login-front/             # Frontend project
│   ├── src/
│   │   ├── views/             # Page components
│   │   ├── utils/             # Utility functions
│   │   └── router/            # Router configuration
│   └── vite.config.js
│
└── wx-login-java/              # Backend project
    └── src/main/java/com/mapler/
        ├── controller/         # Controllers
        ├── service/            # Business logic
        ├── entity/             # Entity classes
        ├── redis/              # Redis utility
        └── utils/             # General utilities
```

---

## Login Flow

1. PC client requests the backend `/wx/login/gen-qr` to generate a QR code.  
2. Backend creates a unique `state` and stores it in Redis.  
3. User scans the QR code with WeChat.  
4. WeChat opens the authorization page on the mobile client.  
5. After authorization, WeChat calls the backend `/wx/login/oauth_callback`.  
6. The backend processes the callback and redirects to the frontend login page (`wx.login.url`).  
7. The mobile‑side frontend parses URL parameters and confirms successful authorization.  
8. The PC‑side frontend polls `/wx/login/check_status` until login is complete.

---

## License

**MIT License**