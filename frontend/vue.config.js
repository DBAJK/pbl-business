const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({

  devServer: {
    proxy: "http://localhost:8787",
    port:8989,
    client: {
			overlay: false,
		},
  },
  indexPath: "../../templates/vue/index.html",
  publicPath: "/vue",
  outputDir: "../pbl_business_back/src/main/resources/static/vue"
});

/*
const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true
})
  */
