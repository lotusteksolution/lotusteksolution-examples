import { createBuilder } from 'vite'

// Same work as `vite build`: writes dist/rsc, dist/ssr and dist/client.
export default async function setup() {
  process.env.NODE_ENV = 'production'
  const builder = await createBuilder({ logLevel: 'error', mode: 'production' })
  await builder.buildApp()
}
