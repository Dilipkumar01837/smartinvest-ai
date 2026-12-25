export default defineEventHandler(async (event) => $fetch(useRuntimeConfig(event).apiBase + '/api/ask', { method: 'POST', body: await readBody(event) }))
