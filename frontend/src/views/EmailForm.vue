<template>
  <div class="email-form">
    <div class="header">
        <h1>이메일 작성</h1>
        <button class="back-button" @click="goMap">뒤로가기</button>
      </div>
    <form @submit.prevent="sendEmail">
      <div class="form-group">
        <label for="emailReceiver">받는 사람</label>
        <input
          type="email"
          id="emailReceiver"
          v-model="emailReceiver"
          required
          placeholder="받는 사람의 이메일을 작성하시오."
        />
      </div>
      <div class="form-group">
        <label for="subject">제목</label>
        <input
          type="text"
          id="subject"
          v-model="subject"
          required
          placeholder="제목을 작성하시오."
        />
      </div>
      <div class="form-group">
        <label for="body">내용</label>
        <textarea
          id="body"
          v-model="body"
          required
          placeholder="이메일 내용을 작성하시오."
        ></textarea>
      </div>
      <button type="submit">Send</button>
    </form>
  </div>
</template>

<script>
import { inject } from 'vue';

export default {
  inject: ['sessionInfo'],
  data() {
    return {
      emailReceiver: "",
      subject: "",
      body: "",
    };
  },
  setup() {
    // App.vue에서 제공한 sessionInfo를 inject로 가져오기
    const sessionInfo = inject('sessionInfo');
    return { sessionInfo };
  },
  methods: {
    async sendEmail() {
      try { 
        console.log(this.sessionInfo.userSeq._value);
        const response = await this.$axios.post("/business/sendEmail", { //eslint-disable-line no-unused-vars
          emailReceiver: this.emailReceiver,
          subject: this.subject,
          body: this.body,
          userSeq : this.sessionInfo.userSeq._value,
        });
        alert("이메일이 성공적으로 전송되었습니다!");
      } catch (error) {
        console.error("이메일 전송 오류:", error);
        alert("이메일 전송에 실패했습니다. 다시 시도해 주세요.");
      }
    },
    goMap(){
      this.$router.push("/MainForm"); // 지도 메인 화면으로 이동
    },
  },
};
</script>

<style scoped>
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
}

.back-button {
  background-color: #42b983;
  color: white; 
  padding: 10px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}

.email-form {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  border-radius: 5px;
}
.form-group {
  display: flex;
  flex-direction: column;
  text-align: left;
  margin-bottom: 15px;
}
label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}
input,
textarea {
  width: 100%;
  padding: 8px;
  box-sizing: border-box;
}
button {
  padding: 10px 15px;
  background-color: #42b983;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
button:hover {
  background-color: #0056b3;
}

</style>
