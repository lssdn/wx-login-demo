<template>
  <div class="wx-start">
    <!-- 加载中状态 -->
    <div v-if="isWeChat === null">正在检测您的环境...</div>

    <!-- 非微信浏览器 -->
    <div v-else-if="!isWeChat">
      <h3>请使用微信扫描二维码登录</h3>
      <p>当前环境不支持微信授权，请使用微信客户端扫描登录二维码。</p>
    </div>

    <!-- 微信环境 -->
    <div v-else>
      <h3 v-if="!authorized">微信登录</h3>
      <p v-if="!authorized">即将使用您的微信授权登录</p>

      <button v-if="!authorized" class="login-btn" @click="goAuthorize" :disabled="authorizing">
        点击授权登录
      </button>

      <!-- 授权成功提示 -->
      <div v-else>
        <h3>授权成功 ✅</h3>
        <p>感谢您的配合。</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const isWeChat = ref(null)
const appId = '此处填写你的微信公众号/服务号的 appId'
//微信官方文档对 redirect_uri 的要求是：该参数必须经过 urlencode 处理。
const redirectUri = encodeURIComponent(
  '此处填写你的微信回调地址，对应后端的/wx/login/oauth_callback接口，请提前在微信公众平台设置好网页授权域名'
)
const state = ref('')
const scope = 'snsapi_userinfo'
const authorized = ref(false)
const authorizing = ref(false)
const goAuthorize = () => {
  if (authorizing.value) return
  authorizing.value = true
  const authorizeUrl = `https://open.weixin.qq.com/connect/oauth2/authorize?appid=${appId}&redirect_uri=${redirectUri}&response_type=code&scope=${scope}&state=${state.value}#wechat_redirect`
  setTimeout(() => {
    window.location.href = authorizeUrl
  }, 100)
}

onMounted(() => {
  state.value = route.query.state
  const status = route.query.status
  if (!state.value) {
    isWeChat.value = false
    return
  }
  if (status === 'authorized') {
    authorized.value = true
  }
  const ua = navigator.userAgent.toLowerCase()
  const wechat = ua.includes('micromessenger')
  isWeChat.value = wechat
})
</script>

<style scoped>
.wx-start {
  text-align: center;
  margin-top: 30vh;
  padding: 0 5px;
  font-size: 16px;
  color: #444;
}

h3 {
  font-size: 20px;
  margin-bottom: 10px;
}

p {
  margin-bottom: 25px;
  color: #666;
}

.login-btn {
  background-color: #07c160;
  /* 微信绿色 */
  border: none;
  border-radius: 4px;
  color: white;
  font-size: 16px;
  padding: 10px 30px;
  cursor: pointer;
}

.login-btn:hover {
  background-color: #06b150;
}
</style>
