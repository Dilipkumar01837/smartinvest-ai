export default defineEventHandler((event) => $fetch(useRuntimeConfig(event).apiBase + '/api/opportunities'))
