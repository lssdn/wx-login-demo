<template>
  <div class="qrcode-page">
    <div class="qrcode-container">
      <!-- 二维码盒子 -->
      <div class="qrcode-box">
        <QrcodeVue v-if="qrCodeUrl" :value="qrCodeUrl" :size="200" />
        <div v-else class="loading-text">[二维码生成中...]</div>
      </div>
      <div class="status-text expired" v-if="loginStatus === 'expired'">
        二维码已过期，请刷新重试
      </div>
    </div>

    <button class="back-login-btn" @click="handleBackLogin">
      请使用微信扫码登录
    </button>
  </div>
</template>

<script setup>
import { ref, getCurrentInstance, onUnmounted, onMounted } from 'vue'
import QrcodeVue from 'qrcode.vue'

const { proxy } = getCurrentInstance()

const api = {
  genQr: '/wx/login/gen-qr',
  checkStatus: '/wx/login/check_status',
  simulateLogin: '/wx/login/simulate_login'
}

const emit = defineEmits(['backLogin', 'simulateLoginOK'])


const qrCodeUrl = ref('')
const qrState = ref('') // 后端生成的 state 用于唯一标识
const loginStatus = ref('pending') // 当前扫码状态
let timer = null
let isRefreshing = false

const handleBackLogin = () => {
  emit('backLogin')
}

const createQrCode = async () => {
  stopPolling()
  if (isRefreshing) return
  isRefreshing = true
  const result = await proxy.Request({
    url: api.genQr
  })
  if (!result) {
    proxy.Message.error('二维码生成失败')
    return
  }
  loginStatus.value = result.data.status
  qrCodeUrl.value = result.data.qrcodeUrl
  qrState.value = result.data.state
  isRefreshing = false
  startPolling()
}

const stopPolling = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}
const startPolling = () => {
  stopPolling()
  timer = setInterval(async () => {
    const result = await proxy.Request({
      url: api.checkStatus,
      params: {
        state: qrState.value
      },
      showLoading: false
    })
    if (!result) {
      return
    }
    const status = result.data
    switch (status) {
      case 'pending':
        break
      case 'authorized': {
        stopPolling()
        const result = await proxy.Request({
          url: api.simulateLogin,
          params: {
            state: qrState.value
          }
        })
        if (!result) {
          return
        }
        emit('simulateLoginOK')//todo 模拟登录的后续逻辑交给父组件，请在父组件完成后续工作并关闭该组件
        proxy.Message.success('登录成功')
        break
      }

      case 'expired':
        stopPolling()
        proxy.Message.warning('二维码已过期,已为您重新生成二维码')
        createQrCode()
        break
    }
  }, 4000)
}

onMounted(() => {
  createQrCode()
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style lang="scss" scoped>
.qrcode-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f9f9f9;

  .qrcode-container {
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    padding: 24px;
    text-align: center;
    margin-bottom: 24px;

    .title {
      font-size: 20px;
      font-weight: 600;
      margin-bottom: 16px;
      color: #333;
    }

    .qrcode-box {
      width: 200px;
      height: 200px;
      border: 1px dashed #ccc;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #aaa;
      margin: 0 auto 16px;
    }

    .loading-text {
      font-size: 14px;
      color: #999;
    }

    .status-text {
      margin-top: 10px;
      font-size: 14px;
      color: #666;

      &.expired {
        color: #f56c6c;
      }
    }
  }

  .back-login-btn {
    width: 220px;
    height: 40px;
    border: none;
    border-radius: 6px;
    background-color: #409eff;
    color: #fff;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background-color: #66b1ff;
    }

    &:active {
      background-color: #3a8ee6;
    }
  }
}
</style>
