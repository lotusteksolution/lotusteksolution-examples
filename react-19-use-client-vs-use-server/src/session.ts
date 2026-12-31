import 'server-only'
import { AsyncLocalStorage } from 'node:async_hooks'
import { randomUUID } from 'node:crypto'
import { findUser } from './db.ts'

const requests = new AsyncLocalStorage<Request>()
const sessions = new Map<string, string>() // session token -> user id

export function runWithRequest<T>(request: Request, work: () => T) {
  return requests.run(request, work)
}

// Demo only: a real app checks a password before it creates a session.
export function createSession(userId: string) {
  const token = randomUUID()
  sessions.set(token, userId)
  return token
}

export async function getCurrentUser() {
  const cookie = requests.getStore()?.headers.get('cookie') ?? ''
  const token = cookie.match(/(?:^|;\s*)session=([^;]+)/)?.[1]
  const userId = token && sessions.get(token)
  return userId ? await findUser(userId) : undefined
}
