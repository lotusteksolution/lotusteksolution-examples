import { isUnauthorized, request } from './http'

export type User = { name: string }

export async function fetchUser(signal?: AbortSignal): Promise<User | null> {
  try {
    const response = await request('/api/me', { signal })
    return await response.json()
  } catch (error) {
    if (isUnauthorized(error)) return null
    throw error
  }
}

export async function login(username: string, password: string) {
  await request('/api/login', { method: 'POST', body: new URLSearchParams({ username, password }) })
}

export async function logout() {
  await request('/api/logout', { method: 'POST' })
}
