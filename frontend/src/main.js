import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import axios from 'axios';
import store from './store'; 
// import VueSession from 'vue-session'

const app = createApp(App);

// app.config.globalProperties.$session = VueSession; .use(VueSession)
app.config.globalProperties.$axios = axios;
app.use(router).use(store)
.mount('#app');
