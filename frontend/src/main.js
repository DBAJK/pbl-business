import { createApp } from "vue";
import App from "./App.vue";
import router from "./router";
import api from "./utils/api";

const app = createApp(App);
app.config.globalProperties.$axios = api;
app.use(router).mount('#app');
