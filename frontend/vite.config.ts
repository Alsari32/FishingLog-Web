import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  // Puts the licenses of all the libraries on the site, which most of them ask for
  build: { license: { fileName: 'licenses.txt' } },
  server: {
    // The pages call /api/trips, and this passes it on to the backend as /trips
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
