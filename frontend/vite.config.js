import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// Em desenvolvimento, as chamadas /api são encaminhadas ao Spring Boot (porta 8080).
// Em produção o próprio Spring Boot serve o frontend compilado (ver Dockerfile).
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
