// 应用入口 — 注册 Vue、Router、Pinia、Element Plus
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

import App from './App.vue'
import router from './router'

// 全局样式
import './assets/styles/index.scss'
import './assets/styles/system-pages.scss'
import './assets/styles/transition.scss'
import './assets/styles/element-override.scss'

const app = createApp(App)

// 全局错误处理 — 防止未捕获异常导致白屏
app.config.errorHandler = (err, instance, info) => {
  console.error('[全局错误]', err, instance, info)
  // 生产环境可接入错误上报服务（如 Sentry）
}

// 注册 Pinia 状态管理
app.use(createPinia())

// 注册路由
app.use(router)

// 注册 Element Plus
app.use(ElementPlus, {
  size: 'default'
})

app.mount('#app')
