/**
 * 宠物救助领养平台 - 前端入口文件
 *
 * 功能描述：
 * - 初始化Vue应用
 * - 注册Element Plus组件库
 * - 配置路由
 *
 * @author sunhui
 * @since 1.0.0
 */
import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)

app.use(ElementPlus)
app.use(router)

app.mount('#app')

// 移除加载动画
document.getElementById('app-loading').style.display = 'none'
