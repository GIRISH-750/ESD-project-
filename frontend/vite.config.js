import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// /api calls are forwarded to Spring Boot, so the browser sees one origin and the
// session + XSRF cookies just work. (Cookies ignore the port, so localhost:8080 cookies apply here too.)
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': 'http://localhost:8080' },
  },
})
