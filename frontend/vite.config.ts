import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// Vitest 配置（供 `npm run test` 使用）
/// <reference types="vitest" />

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '')
  const proxyTarget = env.VITE_PROXY_TARGET || 'http://localhost:8080'

  return {
    plugins: [vue()],
    test: {
      environment: 'jsdom',
      globals: true,
      include: ['src/**/*.{test,spec}.{js,ts}']
    },
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },
    css: {
      preprocessorOptions: {
        scss: {
          api: 'modern-compiler'
        }
      }
    },
    build: {
      // Element Plus 是大型组件库，单个 chunk 超过默认 500KB 阈值属于正常情况
      chunkSizeWarningLimit: 1200,
      rollupOptions: {
        output: {
          // 拆分 vendor chunk，将框架与 UI 库分离，便于浏览器缓存
          manualChunks: {
            'vendor-vue': ['vue', 'vue-router', 'pinia'],
            'vendor-element': ['element-plus', '@element-plus/icons-vue']
          }
        },
        // 忽略 @vueuse/core（Element Plus 依赖）中 Rollup 无法解析的 PURE 注释 warning
        onwarn(warning, warn) {
          if (warning.code === 'THIS_IS_UNDEFINED') return
          if (warning.message && warning.message.includes('@vueuse/core')) return
          warn(warning)
        }
      }
    },
    server: {
      port: Number(env.VITE_SERVER_PORT) || 5173,
      open: true,
      proxy: {
        '/api': {
          target: proxyTarget,
          changeOrigin: true
        },
        '/profile': {
          target: proxyTarget,
          changeOrigin: true
        }
      }
    }
  }
})
