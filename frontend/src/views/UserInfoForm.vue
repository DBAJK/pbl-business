<template>
  <div class="user-info-form">
    <h1>User 정보</h1>
    <!-- <form @submit.prevent="handleSubmit">
      <div>
        <label for="name">Name:</label>
        <input type="text" id="name" v-model="user.name" required />
      </div>
      <div>
        <label for="email">Email:</label>
        <input type="email" id="email" v-model="user.email" required />
      </div>
      <div>
        <label for="age">Age:</label>
        <input type="number" id="age" v-model="user.age" required />
      </div>
      <button type="submit">Submit</button>
    </form> -->
    <div v-if="submitted">
      <h2>Submitted Information</h2>
      <p>Name: {{ user.name }}</p>
      <p>Email: {{ user.email }}</p>
      <p>Age: {{ user.age }}</p>
    </div>
    <div class="container">
      <div class="row">
        <div class="col-xs-12">
          <table
            summary="This table shows how to create responsive tables using Datatables' extended functionality"
            class="table table-bordered table-hover dt-responsive"
          >
            <thead>
              <tr>
                <th>Index</th>
                <th>이름</th>
                <th>ID</th>
                <th>이메일</th>
                <th>사업자 등록번호</th>
                <th>권한</th>
                <th>상태</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td>1</td>
                <td>김재경</td>
                <td>jgkim</td>
                <td>jgkim@naver.com</td>
                <td>111-11-11111</td>
                <td>관리자</td>
                <td>승인</td>
              </tr>
            </tbody>
            <tfoot></tfoot>
          </table>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      user: {
        name: "",
        email: "",
        age: null,
      },
      submitted: false,
    };
  },
  methods: {
    handleSubmit() {
      this.submitted = true;
      console.log("User Info:", this.user);
      // 여기에 사용자 정보를 서버로 전송하는 로직을 추가할 수 있습니다.
    },
  },
};
</script>

<style scoped>
.user-info-form {
  max-width: 800px;
  margin: 0 auto;
}
.user-info-form div {
  margin-bottom: 15px;
}
.user-info-form label {
  display: block;
  margin-bottom: 5px;
}
body {
  background-color: #42b983;
  font: 14px/24px "Open Sans", "HelveticaNeue-Light", "Helvetica Neue Light",
    "Helvetica Neue", Helvetica, Arial, "Lucida Grande", Sans-Serif;
}
table {
  border-collapse: separate;
  border-spacing: 0;
  width: 100%;
}
th,
td {
  padding: 6px 15px;
}
th {
  background: #42b983;
  color: #fff;
  text-align: left;
}
tr:first-child th:first-child {
  border-top-left-radius: 6px;
}
tr:first-child th:last-child {
  border-top-right-radius: 6px;
}
td {
  border-right: 1px solid #c6c9cc;
  border-bottom: 1px solid #c6c9cc;
}
td:first-child {
  border-left: 1px solid #c6c9cc;
}
tr:nth-child(even) td {
  background: #eaeaed;
}
tr:last-child td:first-child {
  border-bottom-left-radius: 6px;
}
tr:last-child td:last-child {
  border-bottom-right-radius: 6px;
}
button {
  padding: 10px 15px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
button:hover {
  background-color: #0056b3;
}
</style>
