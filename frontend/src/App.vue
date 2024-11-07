<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default {
  name: "App",
  created() {
    this.getSessionInfo();
  },
  methods: {
    async getSessionInfo() {
      try {
        const response = await this.$axios.post("/business/getSessionInfo");
        if (response.data) {
          this.userId = response.data.userId;
          this.userName = response.data.userName;
          this.email = response.data.email;
        }
      } catch (error) {
        console.error("세션 정보 가져오기 오류:", error);
      }
    }
  }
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
