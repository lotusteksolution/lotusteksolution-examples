import { cache, cacheSignal } from 'react'
import { getJson, renderSignalWithTimeout } from './api.ts'

export type Review = { id: string; text: string }

export const getReviews = cache(async (productId: string): Promise<Review[]> => {
  const render = cacheSignal()
  try {
    return await getJson<Review[]>(
      `/products/${productId}/reviews`,
      renderSignalWithTimeout(8000),
    )
  } catch (error) {
    // The render is over, so nobody is waiting: this is not a real failure.
    if (!render?.aborted) console.error('Could not load reviews', error)
    return []
  }
})
