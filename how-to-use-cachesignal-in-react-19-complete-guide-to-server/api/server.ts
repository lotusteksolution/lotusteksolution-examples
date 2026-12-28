import { createServer } from 'node:http'
import { createApi } from './create-api.ts'

const PORT = 4000

createServer(createApi({ reviewDelayMs: 5000, log: console.log })).listen(
  PORT,
  () => console.log(`Product API on http://localhost:${PORT}`),
)
