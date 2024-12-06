import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import axios from 'axios';


// 스케줄러 설정
// require('./utils/scheduler');

const app = createApp(App);

// app.config.globalProperties.$session = VueSession; .use(VueSession)
app.config.globalProperties.$axios = axios;
app.use(router)
.mount('#app');
