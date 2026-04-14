/* eslint-disable vue/no-reserved-component-names */
import './assets/base.scss'

import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
//导入初始化项目需要用到的库
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import Request from '@/utils/Request.js'
import Message from '@/utils/Message.js'
//第三方组件
//导入自定义组件
const app = createApp(App)

app.use(router)
//使用库
app.use(ElementPlus)

//全局变量
app.config.globalProperties.Request = Request
app.config.globalProperties.Message = Message

app.mount('#app')
