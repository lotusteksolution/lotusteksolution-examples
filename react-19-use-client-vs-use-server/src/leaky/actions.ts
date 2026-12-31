'use server'

import { markCancelled } from '../db.ts'

export async function cancelAnyOrder(orderId: string) {
  await markCancelled(orderId) // wrong: whose order is this?
  return { error: null }
}
