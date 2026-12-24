import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// The site runs on localhost:5173 and Spring Boot on localhost:8080.
// Every request that starts with /api is passed on to Spring Boot, so for the browser
// everything comes from one address: the login cookie works and we don't need CORS.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    proxy: {
      '/api': process.env.API_URL ?? 'http://localhost:8080',
    },
  },
})
