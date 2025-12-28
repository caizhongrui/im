import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { initApiClient } from '@im/shared/api'
import VueVirtualScroller from 'vue-virtual-scroller'
import 'vue-virtual-scroller/dist/vue-virtual-scroller.css'
import App from './App.vue'
import router from './router'
import './styles/index.css'

// 初始化 API 客户端 - 生产环境使用配置的服务器地址
const apiBaseUrl = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081/api'
initApiClient(apiBaseUrl)

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(VueVirtualScroller)

app.mount('#app')
