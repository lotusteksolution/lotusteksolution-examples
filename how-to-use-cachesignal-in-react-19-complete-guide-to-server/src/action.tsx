'use server'

import { API_URL } from './lib/api.ts'
import { forgetProduct } from './lib/products.ts'

export async function renameProduct(id: string, formData: FormData) {
  const name = String(formData.get('name') ?? '').trim()
  if (!name) return

  // No cacheSignal here: a save must finish even if the visitor leaves.
  const res = await fetch(`${API_URL}/products/${id}`, {
    method: 'PUT',
    body: JSON.stringify({ name }),
  })
  if (!res.ok) throw new Error(`Rename failed with ${res.status}`)

  forgetProduct(id)
}
