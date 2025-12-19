import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import path from 'path'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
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
    port: 3001,
    proxy: {
      '/api/user': {
        target: 'http://localhost:8084/user-service',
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
      '/api/group': {
        target: 'http://localhost:8083/group-service',
        changeOrigin: true
      },
      '/api/community': {
        target: 'http://localhost:8081/leader-service',
        changeOrigin: true
      },
      '/api/leader': {
        target: 'http://localhost:8081/leader-service',
        changeOrigin: true
      },
      '/api/file': {
        target: 'http://localhost:8082/product-service',
        changeOrigin: true
      }
    }
  }
})
