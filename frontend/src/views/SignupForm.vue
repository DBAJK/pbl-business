<template>
  <div class="signup-container">
    <h1>회원가입</h1>
    <form @submit.prevent="handleSignup">
      <div class="form-group">
        <input
          v-model="userId"
          type="text"
          id="userId"
          placeholder="Enter Id"
          required
        />
      </div>
      <div class="form-group">
        <input
          v-model="password"
          type="password"
          id="password"
          placeholder="Enter password"
          required
        />
      </div>
      <div class="form-group">
        <input
          v-model="pNumber"
          type="text"
          id="pNumber"
          placeholder="PHONE NUMBER"
          @input="formatPhoneNumber"
          required
        />
        <p v-if="formSubmitted && phoneError" class="error">전화번호 형식이 올바르지 않습니다.</p>
      </div>
      <div class="form-group">
        <input
          v-model="email"
          type="text"
          id="email"
          placeholder="Enter EMAIL"
          @input="validateEmail"
          required
        />
        <p v-if="formSubmitted && emailError" class="error">이메일 형식이 올바르지 않습니다.</p>
      </div>
      <div class="form-group">
        <input
          v-model="userName"
          type="text"
          id="text"
          placeholder="Enter name"
          required
        />
      </div>
      <div class="radio-group">
        <div class="radio-item">
          <input
            class="userTypeR"
            type="radio"
            name="userType"
            id="user"
            value="사용자"
            v-model="userType"
          />
          <label for="user">사용자</label>
        </div>
        <div class="radio-item">
          <input
            class="userTypeR"
            type="radio"
            name="userType"
            id="admin"
            value="관리자"
            v-model="userType"
          />
          <label for="admin">관리자</label>
        </div>
      </div>
      <div class="form-group">
        <button type="submit">회원가입</button>
      </div>
    </form>
  </div>
</template>

<script>
export default {
  name: "SignupForm",
  data() {
    return {
      userId: "",
      password: "",
      pNumber: "",
      email: "",
      userName: "",
      userType: "",
      formSubmitted: false
    };
  },
  computed: {
    phoneError() {
      const cleaned = this.pNumber.replace(/\D/g, "");
      return cleaned.length < 10 || cleaned.length > 11;
    },
    emailError() {
      const emailPattern = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
      return !emailPattern.test(this.email);
    }
  },
  methods: {
    async handleSignup() {
      this.formSubmitted = true;

      if (this.emailError || this.phoneError) {
        alert("입력 형식에 맞춰 작성해주세요.");
        return;
      }

      try {
        const response = await this.$axios.post('/users/setUserInfo', {
          userId: this.userId,
          userName: this.userName,
          password: this.password,
          email: this.email,
          role: this.userType,
          pNumber: this.pNumber
        });
        if(response.data == 1) {
          alert(this.userName + "에 대한 계정이 생성 완료 되었습니다.");
          this.$router.push("/");
        }
      } catch(error) {
        alert('계정 생성에 실패했습니다.\n양식에 맞춰 작성해주세요.');
      }
    },
    formatPhoneNumber() {
      let cleaned = this.pNumber.replace(/\D/g, "");
      if (cleaned.length <= 3) {
        this.pNumber = cleaned;
      } else if (cleaned.length <= 7) {
        this.pNumber = `${cleaned.slice(0, 3)}-${cleaned.slice(3)}`;
      } else {
        this.pNumber = `${cleaned.slice(0, 3)}-${cleaned.slice(3, 7)}-${cleaned.slice(7, 11)}`;
      }
    }
  }
};
</script>

<style scoped>
.form-group input {
  width: 100%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 5px;
  height: 50px;
  box-sizing: border-box;
}

.signup-container {
  max-width: 400px;
  margin: 100px auto;
  padding: 20px;
  text-align: center;
}

h1 {
  align-content: start;
}
.radio-group {
  margin: 0 0 10px 0;
  display: flex;
  justify-content: flex-start;
  gap: 10px; 
}

.radio-item {
  display: flex;
  align-items: center;
  margin-right: 10px; 
}

label {
  width: 100px;
}
input .userTypeR {
  background-color: initial;
  cursor: default;
  appearance: auto;
  box-sizing: border-box;
  padding: initial;
  border: initial;
}

.form-group {
  margin-bottom: 15px;
}

label {
  display: block;
  margin-bottom: 5px;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #42b983;
  color: white;
  cursor: pointer;
  border: 1px solid #ccc;
  border-radius: 5px;
  box-sizing: border-box;
}

button:hover {
  background-color: #38a169;
}

.error {
  color: red;
  margin-top: 10px;
}
</style>
