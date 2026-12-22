import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// 개발 중에는 같은 origin처럼 보이도록 Spring 서버(8080)로 프록시 → CORS/세션 쿠키 문제 회피
const target = 'http://localhost:8080';
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': target, '/login': target, '/logout': target },
  },
});
