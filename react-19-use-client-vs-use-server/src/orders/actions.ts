'use server'

import { findOrder, markCancelled } from '../db.ts'
import { getCurrentUser } from '../session.ts'
import type { CancelResult } from './order-card.tsx'

export async function cancelOrder(orderId: string): Promise<CancelResult> {
  const user = await getCurrentUser()
  if (!user) return { error: 'Please sign in first.' }

  // The type above is gone at runtime: the browser can send anything.
  if (typeof orderId !== 'string') return { error: 'Order not found.' }

  const order = await findOrder(orderId)
  if (!order || order.customerId !== user.id) {
    return { error: 'Order not found.' }
  }

  await markCancelled(order.id)
  return { error: null }
}
