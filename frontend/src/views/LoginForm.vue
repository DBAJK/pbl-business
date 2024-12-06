<template>
  <head>
    <link
      href="https://cdn.jsdelivr.net/npm/bootstrap@5.1.3/dist/css/bootstrap.min.css"
      rel="stylesheet"
      integrity="sha384-1BmE4kWBq78iYhFldvKuhfTAU6auU8tT94WrHftjDbrCEXSU1oBoqyl2QvZ6jIW3"
      crossorigin="anonymous"
    />
  </head>
  <div class="login-container">
    <form @submit.prevent="login">
      <div class="form-group">
        <div class="input-form-box">
          <span>아이디 </span
          ><input type="text" name="uid" v-model="userId" class="form-control" />
        </div>
      </div>
      <div class="form-group">
        <div class="input-form-box">
          <span>비밀번호 </span
          ><input type="password" name="upw" v-model="password" class="form-control" />
        </div>
      </div>
      <button type="submit">Login</button>
      <a @click="goSignupForm">회원가입</a>
      <!-- <a @click="goEmailForm">지도 화면</a> -->
    </form>
    <p v-if="errorMessage" class="error">{{ errorMessage }}</p>
  </div>
</template>

<script>

export default {
  data() {
    return {
      userId: "",
      password: "",
      errorMessage: "",
    };
  },
  methods: {
    async login() {
      try {
        const response = await this.$axios.post('/business/login', {
          userId: this.userId,
          password: this.password
        });
        if (response.data && response.data.length > 0) {
          alert(this.userId + "님 환영합니다.");
          this.$root.fetchSessionInfo();
          // sessionStorage.setItem("", )
          this.$router.push("/MainForm"); // 지도 메인 화면으로 이동
        } else {
          alert(this.userId + "에 대한 계정이 없습니다\n 아이디와 비밀번호를 확인해주세요."); 
          this.errorMessage = '아이디와 비밀번호를 확인하세요.';
        }
      } catch (error) {
        console.log(error.response);  // 에러 상세 출력
        this.errorMessage = '아이디와 비밀번호를 확인하세요.';
      }
    },
    goSignupForm() {
      this.$router.push("/SignupForm"); // 회원가입 페이지로 이동
    },
    
  },
};
</script>

<style scoped>
.login-container {
  max-width: 800px;
  margin: 100px auto;
  padding: 20px;
  text-align: center;
  display: flex;
  flex-direction: row;
  justify-content: center;
  align-items: center;
  height: 100%;
}

.form-group {
  margin-bottom: 15px;
  width: 400px;
  text-align: center;
  background-color: #ffffff;
}
.input-form-box {
  border: 0px solid #ff0000;
  display: flex;
  margin-bottom: 5px;
}
.input-form-box > span {
  display: block;
  text-align: left;
  padding-top: 5px;
  min-width: 65px;
}

input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 5px;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

button:hover {
  background-color: #38a169;
}

.error {
  color: red;
  margin-top: 10px;
}
</style>
