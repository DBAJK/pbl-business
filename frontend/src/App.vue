<template>
  <v-app>
    <router-view ></router-view>
  </v-app>
  <!-- <div v-if="sessionInfo">
    <p>사용자 ID: {{ sessionInfo.userId }}</p>
    <p>사용자 이름: {{ sessionInfo.userName }}</p>
    <p>이메일: {{ sessionInfo.email }}</p>
  </div> -->

</template>

<script>
// import { mapGetters } from 'vuex';
import "@/assets/style/global.css"; // CSS 파일 import

export default {
  name: "App",  
  data() {
    return {
      sessionInfo: null
    };
  },

  // computed:{
  //   ...mapGetters(['getSessionInfo']),
  //   sessionInfo() {
  //     return this.getSessionInfo;
  //   }
  // },
  // created() {
  //   // 컴포넌트가 생성될 때 세션 정보를 가져오는 액션을 호출
  //   this.sessionInfo = {
  //     userId: this.$session.get('userId'),
  //     userName: this.$session.get('userName'),
  //     email: this.$session.get('email')
  //   };
  // }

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
