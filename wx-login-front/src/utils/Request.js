import axios from 'axios'
import { ElLoading } from 'element-plus'
//这里不能用vuex 直接调用本地文件
import Message from '@/utils/Message.js'
const contentTypeForm = 'application/x-www-form-urlencoded;charset=UTF-8'
const contentTypeJson = 'application/json'
const instance = axios.create({
  baseURL: '/api',
  timeout: 20 * 1000
})
let loading = null
instance.interceptors.request.use(
  config => {
    if (config.showLoading) {
      loading = ElLoading.service({
        lock: true,
        text: '加载中......',
        background: 'rgba(0,0,0,0.7)'
      })
    }
    // 检查是否有 json 数据并将其转换为字符串
    if (config.dataType === 'json' && config.data !== undefined) {
      config.data = JSON.stringify(config.data)
    }
    return config
  },
  error => {
    if (error.config.showLoading && loading) {
      loading.close()
    }
    Message.error('发送请求失败')
    return Promise.reject('发送请求失败')
  }
)
instance.interceptors.response.use(
  response => {
    const { showLoading, errorCallback, showError } = response.config
    if (showLoading && loading) {
      loading.close()
    }
    const responseData = response.data
    if (responseData.code == 200) {
      return responseData
    } else if (responseData.code == 901) {
      return Promise.reject({ showError: false, msg: '登录超时' })
    } else {
      if (errorCallback) {
        errorCallback(responseData)
      }
      return Promise.reject({ showError, msg: responseData.info })
    }
  },
  error => {
    const { showError } = error.config
    if (error.config.showLoading && loading) {
      loading.close()
    }
    return Promise.reject({ showError, msg: '网络异常' })
  }
)
const Request = config => {
  let {
    url,
    params,
    data,
    dataType,
    showLoading = true,
    showError = true,
    errorCallback,
    token = localStorage.getItem('CCZ3Token')
      ? localStorage.getItem('CCZ3Token')
      : ''
  } = config
  let contentType = contentTypeForm
  let formData = new FormData()
  for (let key in params) {
    formData.append(key, params[key] == undefined ? '' : params[key])
  }
  if (dataType != null && dataType == 'json') {
    contentType = contentTypeJson
  }
  const headers = {
    'Content-Type': contentType,
    'X-Requested-With': 'XMLHttpRequest',
    token
  }
  return instance
    .post(url, dataType == 'json' ? data : formData, {
      headers,
      showLoading,
      errorCallback,
      showError
    })
    .catch(error => {
      if (error.showError) {
        Message.error(error.msg)
      }
      return null
    })
}
export default Request
