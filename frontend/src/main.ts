import { createApp } from 'vue'
import App from './App.vue'
import router from './router'

// 手账用字体：标题手写体 / 可爱体 / 英文手写体（fontsource 自托管，按 unicode-range 分片，只下载用到的字形）
import '@fontsource/ma-shan-zheng'
import '@fontsource/zcool-kuaile'
import '@fontsource/caveat/400.css'
import '@fontsource/caveat/700.css'
import './styles/main.css'

createApp(App).use(router).mount('#app')
