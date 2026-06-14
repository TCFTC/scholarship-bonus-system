import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import fs from 'fs'

/** 开发时走 index.dev.html，避免生产构建覆盖后的 index.html 引用 /springboot/admin/assets */
function devIndexPlugin() {
  return {
    name: 'dev-index-html',
    configureServer(server) {
      server.middlewares.use(async (req, res, next) => {
        const url = req.url?.split('?')[0]
        if (url === '/' || url === '/index.html') {
          let html = fs.readFileSync(resolve(__dirname, 'index.dev.html'), 'utf-8')
          html = await server.transformIndexHtml(url, html)
          res.statusCode = 200
          res.setHeader('Content-Type', 'text/html')
          res.end(html)
          return
        }
        next()
      })
    },
  }
}

export default defineConfig(({ mode }) => ({
  plugins: [
    vue(),
    ...(mode !== 'production' ? [devIndexPlugin()] : []),
  ],

  resolve: {
    //设置路径别名
    alias: {
      "@": resolve(__dirname, "src/")
    },
  },

  server: {
    // 服务器默认端口是8080，前端默认8081，所以需要代理
    port: 8081,
    host: "0.0.0.0",

    // 自动打开浏览器
    open: false, 

    // 设置代理
    proxy: {
      "/springboot": {
        target: "http://localhost:8080",
        changeOrigin: true,
      },
    },
  },

  // 生产环境打包到 Spring Boot 的 /springboot/admin/ 路径下
  base: mode === 'production' ? '/springboot/admin/' : '/',
  build: {
    sourcemap: false,
    outDir: 'dist',
    emptyOutDir: true,
    rollupOptions: {
      input: resolve(__dirname, 'index.dev.html'),
    },
  },
}))