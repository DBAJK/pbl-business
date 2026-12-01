import { createWebHistory, createRouter } from "vue-router";
import LoginForm from "@/views/LoginForm.vue";
import SignupForm from "@/views/SignupForm.vue";
import EmailForm from "@/views/EmailForm.vue";
import UserInfoForm from "@/views/UserInfoForm.vue";
import MainForm from "@/views/MainForm.vue";
import api from "@/utils/api";

const routes = [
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
    meta: { admin: true },
  },
  {
    path: "/MainForm",
    name: "MainForm",
    component: MainForm,
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 화면 접근 제어 : 로그인 · 회원가입 외에는 로그인 필요, 관리자 화면은 관리자만
// (최종 권한 검사는 서버 인터셉터가 하고, 여기서는 화면 이동만 막는다)
const PUBLIC_PAGES = ['LoginForm', 'SignupForm'];

router.beforeEach(async (to) => {
  if (PUBLIC_PAGES.includes(to.name)) {
    return true;
  }
  try {
    const { data: user } = await api.get('/api/members/me');
    if (to.meta.admin && !user.admin) {
      alert('관리자만 사용할 수 있습니다.');
      return { name: 'MainForm' };
    }
    return true;
  } catch (error) {
    return { name: 'LoginForm' };
  }
});

export default router;
