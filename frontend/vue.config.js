const path = require("path");

module.exports = {
  devServer: {
    port: 8082,
    proxy: "http://localhost:8787",
    disableHostCheck: true,
  },
  indexPath: "../../templates/vue/index.html",
  publicPath: "/vue",
  outputDir: path.resolve(
    __dirname,
    "../backend/src/main/resources/static/vue"
  ),
};

/*
const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true
})
  */
