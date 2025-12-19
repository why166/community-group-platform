import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import path from 'path'

/**
 * Vite配置文件
 * 配置Vue3项目的构建和开发服务器
 */
export default defineConfig({
  plugins: [
    vue(),
    // 自动导入Element Plus组件
    AutoImport({
      resolvers: [ElementPlusResolver()],
      imports: ['vue', 'vue-router', 'pinia'],
      dts: 'src/auto-imports.d.ts'
    }),
    Components({
      resolvers: [ElementPlusResolver()],
      dts: 'src/components.d.ts'
    })
  ],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3000,
    host: '0.0.0.0',
    proxy: {
      '/api/leader': {
        target: 'http://localhost:8081/leader-service',
        changeOrigin: true
      },
      '/api/community': {
        target: 'http://localhost:8081/leader-service',
        changeOrigin: true
      },
      '/api/commission': {
        target: 'http://localhost:8081/leader-service',
        changeOrigin: true
      },
      '/api/product': {
        target: 'http://localhost:8082/product-service',
        changeOrigin: true
      },
      '/api/category': {
        target: 'http://localhost:8082/product-service',
        changeOrigin: true
      },
      '/api/seckill': {
        target: 'http://localhost:8082/product-service',
        changeOrigin: true
      },
      '/api/file': {
        target: 'http://localhost:8082/product-service',
        changeOrigin: true
      },
      '/api/group': {
        target: 'http://localhost:8083/group-service',
        changeOrigin: true
      },
      '/api/user': {
        target: 'http://localhost:8084/user-service',
        changeOrigin: true
      }
    }
  }
})
