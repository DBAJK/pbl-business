import { createWebHistory, createRouter } from "vue-router";
import LoginForm from "@/views/LoginForm.vue";
import SignupForm from "@/views/SignupForm.vue";
import EmailForm from "@/views/EmailForm.vue";
import UserInfoForm from "@/views/UserInfoForm.vue";
import MapForm from "@/views/MapForm.vue";

const routes = [
  //   {
  //     path: "/",
  //     name: "Home",
  //     component: Home,
  //   },
  {
    path: "/",
    name: "LoginForm",
    component: LoginForm, //로그인 컴포넌트 추가
  },
  {
    path: "/SignupForm",
    name: "SignupForm",
    component: SignupForm,
  },
  {
    path: "/EmailForm",
    name: "EmailForm",
    component: EmailForm,
  },
  {
    path: "/UserInfoForm",
    name: "UserInfoForm",
    component: UserInfoForm,
  },
  {
    path: "/MapForm",
    name: "MapForm",
    component: MapForm,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
