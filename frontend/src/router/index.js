import { createWebHistory, createRouter } from "vue-router";
import LoginForm from "@/views/LoginForm";
import SignupForm from "@/views/SignupForm";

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
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;
