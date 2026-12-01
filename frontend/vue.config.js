const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  devServer: {
    // 개발 서버(8989)에서 /api 요청을 백엔드(8787)로 전달
    proxy: "http://localhost:8787",
    port: 8989,
    client: {
      overlay: false,
    },
  },
  // 빌드 결과를 백엔드 정적 리소스로 출력해 단일 서버로 배포
  outputDir: "../backend/src/main/resources/static/vue",
  indexPath: "../../templates/vue/index.html",
  publicPath: "/vue",
});
