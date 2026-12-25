export default defineNuxtConfig({
  compatibilityDate: '2025-11-01',
  devtools: { enabled: false },
  css: ['~/assets/main.css'],
  runtimeConfig: { apiBase: 'http://localhost:8080' },
  app: { head: { title: 'SmartInvest | Opportunity Lab', meta: [{name: 'description', content: 'Explore sample alternative investment opportunities with grounded analysis.'}] } }
})
