import { createApp } from 'vue'
import { createPinia } from 'pinia'
import { initApiClient } from '@im/shared/api'
import App from './App.vue'
import router from './router'
import './styles/index.css'

// 初始化 API 客户端
initApiClient('/api')

const app = createApp(App)

app.use(createPinia())
app.use(router)

app.mount('#app')
