import { cache } from 'react'
import { getJson } from './api.ts'

export type Product = { id: string; name: string; price: number }

// Lives as long as the server process, shared by every visitor.
// It holds finished values only, never promises.
const productStore = new Map<string, Product>()

// Lives for one render. Every component asking for the same id shares one call.
export const getProduct = cache(async (id: string): Promise<Product> => {
  const saved = productStore.get(id)
  if (saved) return saved

  const product = await getJson<Product>(`/products/${id}`)
  productStore.set(id, product)
  return product
})

export function forgetProduct(id: string) {
  productStore.delete(id)
}
