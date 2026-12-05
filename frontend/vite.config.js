import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// O front chama /api/... e o Vite repassa para o Spring Boot na porta 8080.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
