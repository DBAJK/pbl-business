<template>
  <div class="user-info-form">
    <div class="info-grid">
      <div class="header">
        <h1>User 정보</h1>
        <button class="back-button" @click="goMap">뒤로가기</button>
      </div>
      <table class="table table-bordered table-hover dt-responsive">
        <thead>
          <tr>
            <th>Index</th>
            <th>이름</th>
            <th>ID</th>
            <th>이메일</th>
            <th>권한</th>
            <th>상태</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="(user, index) in filteredUsers" :key="user.id">
            <td>{{ index + 1 }}</td>
            <td>{{ user.userName }}</td>
            <td>{{ user.userId }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.role }} </td>
            <td>
              <select v-model="user.isApproved">
                <option value="t">승인</option>
                <option value="f">미승인</option>
              </select>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      filteredUsers:[]
    };
  },
  mounted(){
    this.fnGetList();
  },
  watch: {
    filteredUsers: {
      handler(newUsers) {
        newUsers.forEach(user => {
          if (user._originalIsApproved !== undefined && user.isApproved !== user._originalIsApproved) {
            const isApprovedBoolean = user.isApproved === "t"; // Convert 't' to true, 'f' to false
            this.updateUser(user, isApprovedBoolean);
            user._originalIsApproved = user.isApproved; // Update the original value
          }
        });
      },
      deep: true,  
    },
  },
  methods: {
    async fnGetList(){
      try{
        const response = await this.$axios.post('/users/getUserInfo', {});
        this.filteredUsers = response.data.map((user) => {
          user._originalIsApproved = user.isApproved; // Store the initial state
          return user;
        });
        console.log("사업자 목록:", this.filteredUsers);
      } catch(error){
        console.error("API 호출 에러:", error.message);
        alert('데이터를 불러오는 중 오류가 발생했습니다.');
      }
    },
    goMap(){
      this.$router.push("/MainForm"); // 지도 메인 화면으로 이동
    },
    async updateUser(user, isApprovedBool) {
      try {
        const isApproved = isApprovedBool ? "t" : "f";
        const response = await this.$axios.post("/business/updateUser", {
          userId: user.userId,
          userName : user.userName,
          isApproved: isApproved,
        });
        if (response.status === 200) {
          alert(user.userName + "님의 정보가 업데이트되었습니다.");
        }
      } catch (error) {
        console.error("업데이트 중 오류가 발생했습니다:", error);
      }
    }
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

.back-button:hover {
  background-color: #0056b3;
}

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

select {
  border: none;
  outline: none;
  background: transparent;
  color: #333; /* 텍스트 색상 */
}

</style>
