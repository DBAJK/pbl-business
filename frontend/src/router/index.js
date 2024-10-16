import { createWebHistory, createRouter } from "vue-router";
import LoginForm from "@/views/LoginForm.vue";
import SignupForm from "@/views/SignupForm.vue";
import EmailForm from "@/views/EmailForm.vue";
import UserInfoForm from "@/views/UserInfoForm.vue";
import MapView from "@/views/MapView.vue";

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
    path: "/Signup",
    name: "Signup",
    component: SignupForm,
  },
  {
    path: '/email',
    name: 'Email',
    component: EmailForm
  },
  {
    path: '/userInfo',
    name: 'UserInfo',
    component: UserInfoForm
  },
  {
    path: '/MapView',
    name: 'MapView',
    component: MapView
  },
  
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
