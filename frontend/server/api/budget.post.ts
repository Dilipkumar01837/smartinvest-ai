export default defineEventHandler(async (event) => $fetch(useRuntimeConfig(event).apiBase + '/api/budget', { method: 'POST', body: await readBody(event) }))
