import { readdirSync } from 'node:fs'
import { resolve } from 'node:path'
import { defineConfig } from 'vite'

// Fiecare fisier .html din acest folder este o pagina a aplicatiei
const pages = readdirSync(import.meta.dirname)
  .filter((file) => file.endsWith('.html'))
  .map((file) => resolve(import.meta.dirname, file))

export default defineConfig({
  build: {
    rolldownOptions: { input: pages },
  },
  server: {
    // Cererile catre backend trec prin Vite, deci paginile si API-ul au aceeasi adresa.
    // Cookie-urile de login si CSRF functioneaza fara configurari in plus.
    proxy: {
      '/api': { target: 'http://localhost:8080' },
      '/ws': { target: 'http://localhost:8080', ws: true },
    },
  },
})
