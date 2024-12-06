<template>
  <v-app>
    <router-view ></router-view>
  </v-app>
</template>

<script>
import "@/assets/style/global.css"; // CSS 파일 import
import api from './utils/api';
import { provide, ref, onMounted } from 'vue';

export default {
  name: "App",  
  // created() {
  //   this.fetchSessionInfo();
  // },
  setup() {
    // 세션 정보를 저장할 ref 생성
    const isLoggedIn = ref(false);
    const userName = ref(null);
    const role = ref(null);

    // 세션 정보 가져오는 함수
    const fetchSessionInfo = async () => {
      try {
        const response = await api.get('/business/getSessionInfo');
        const sessionData = response.data;

        // 세션 정보 저장
        isLoggedIn.value = true;
        userName.value = sessionData.userName;
        role.value = sessionData.role;
        console.log(role);
      } catch (error) {
        console.error('세션 정보를 가져오는 데 실패했습니다:', error.response?.data || error);
        clearSession();
      }
    };

    // 세션 정보 초기화
    const clearSession = () => {
      isLoggedIn.value = false;
      userName.value = null;
      role.value = null;
    };

    // 컴포넌트가 마운트될 때 세션 정보 가져오기
    onMounted(() => {
      fetchSessionInfo();
    });

    // sessionInfo를 하위 컴포넌트에 제공
    provide('sessionInfo', {
      isLoggedIn,
      userName,
      role,
    });

    return {
      isLoggedIn,
      userName,
      role,
      fetchSessionInfo,
      clearSession,
    };
  },
};
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 20px;
}
</style>
