import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
import fs from 'fs'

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

    // 服务器默认端口是8080，后台默认8081，前台8082所以需要代理
    port: 8082,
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

  base: mode === 'production' ? '/springboot/front/' : '/',
  build: {
    sourcemap: false,
    outDir: 'dist',
    emptyOutDir: true,
    rollupOptions: {
      input: resolve(__dirname, 'index.dev.html'),
    },
  },
}))