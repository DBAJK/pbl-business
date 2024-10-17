<template>
  <div class="email-form">
    <h1>메일쓰기</h1>
    <form action="emailSend.jsp" method="post">
      <div class="form-group">
        <label for="email">받는 사람</label>
        <input
          type="email"
          id="email"
          name="email"
          required
          placeholder="받는 사람의 이메일을 작성하시오."
        />
      </div>
      <div class="form-group">
        <label for="subject">제목</label>
        <input
          type="text"
          id="subject"
          name="subject"
          required
          placeholder="제목을 작성하시오."
        />
      </div>
      <div class="form-group">
        <label for="message">내용</label>
        <textarea
          id="message"
          name="message"
          required
          placeholder="이메일 내용을 작성하시오."
        ></textarea>
      </div>
      <button type="submit">Send</button>
    </form>
  </div>
</template>
<style scoped>
.email-form {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  border-radius: 5px;
}
.form-group {
  display: flex;
  margin-bottom: 15px;
}
label {
  display: block;
  margin-bottom: 5px;
  width: 100px;
  font-weight: bold;
}
input,
textarea {
  width: 100%;
  padding: 8px;
  box-sizing: border-box;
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
  background-color: #0056b3;
}
</style>
