/**
 * @file 小程序前端入口
 * @desc 挂载 Vue3 应用、Pinia、Vue Router、Element Plus 与全局样式
 * @author WorkBuddy
 * @create 2026-12-26
 * @version 1.0.0
 */
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import './styles/global.scss'
import App from './App.vue'
import router from './router'

const app = createApp(App)
app.use(createPinia())
app.use(router)
app.use(ElementPlus, { locale: zhCn })
app.mount('#app')
