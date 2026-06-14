import { createApp } from 'vue'
import router from './router'
import { createPinia } from 'pinia'
import ElementPlus, {
  ElLoading,
  ElMessage,
  ElMessageBox,
  ElNotification,
} from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'

import '@/style/animate.css'
import '@/style/index.scss'
import '@/utils/YyLocalSotrage'
import registerGlobalData from '@/utils/global'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)
app.use(ElementPlus, { locale: zhCn })

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

window.ElLoading = ElLoading
window.ElMessage = ElMessage
window.ElMessageBox = ElMessageBox
window.ElNotification = ElNotification

registerGlobalData(app)

try {
  app.mount('#app')
} catch (err) {
  console.error(err)
  const root = document.getElementById('app')
  if (root) {
    root.innerHTML = `<div style="padding:24px;font-family:sans-serif;color:#b91c1c">
      <h2>页面加载失败</h2>
      <pre style="white-space:pre-wrap">${err?.message || err}</pre>
    </div>`
  }
}

export default app
