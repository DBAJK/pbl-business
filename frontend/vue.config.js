const path = require("path");

module.exports = {
  devServer: {
    proxy: "http://localhost:8787",
    port:8989,
  },
  indexPath: "../../templates/vue/index.html",
  publicPath: "/vue",
  outputDir: path.resolve(
    __dirname,
    "../pbl_business_back/src/main/resources/static/vue"
  )
};

/*
const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true
})
  */
