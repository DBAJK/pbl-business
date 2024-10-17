<template>
  <div class="signup-container">
    <h1>NEW ACCOUNT</h1>
    <form @submit.prevent="handleSignup">
      <div class="form-group">
        <!-- <label for="username">ID</label> -->
        <input
          v-model="username"
          type="text"
          id="username"
          placeholder="Enter username"
          required
        />
      </div>
      <div class="form-group">
        <!-- <label for="password">Password</label> -->
        <input
          v-model="password"
          type="password"
          id="password"
          placeholder="Enter password"
          required
        />
      </div>
      <div class="form-group">
        <!-- <label for="pNumber">PHONE NUMBER</label> -->
        <input
          v-model="pNumber"
          type="text"
          id="pNumber"
          placeholder="PHONE NUMBER"
          required
        />
      </div>
      <div class="form-group">
        <!-- <label for="Name">NAME</label> -->
        <input
          v-model="name"
          type="text"
          id="name"
          placeholder="Enter NAME"
          required
        />
      </div>
      <div class="form-group">
        <!-- <label for="email">EMAIL</label> -->
        <input
          v-model="email"
          type="text"
          id="email"
          placeholder="Enter EMAIL"
          required
        />
      </div>
      <div class="form-group radio-group">
        <div class="radio-item">
          <input
            type="radio"
            name="userType"
            id="business"
            value="Business"
            v-model="userType"
          />
          <label for="business">사업자</label>
        </div>
        <div class="radio-item">
          <input
            type="radio"
            name="userType"
            id="admin"
            value="Admin"
            v-model="userType"
          />
          <label for="admin">관리자</label>
        </div>
      </div>
      <button type="submit">Sign Up</button>
    </form>
  </div>
</template>

<script>
export default {
  name: "SignupForm",
  data() {
    return {
      username: "",
      password: "",
    };
  },
  methods: {
    handleSignup() {
      alert(`Welcome, ${this.username}!`);
      // 회원가입 처리 로직 추가 가능
    },
  },
};
</script>

<style scoped>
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
  display: flex;
  justify-content: left;
}

.radio-item {
  display: inline-flex; /* 라디오 버튼과 레이블을 가로로 정렬 */
  align-items: center; /* 수직 중앙 정렬 */
}
label {
  margin-left: 5px; /* 레이블과 라디오 버튼 간의 간격 */
  width: 100px;
}
input[type="radio" i] {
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
