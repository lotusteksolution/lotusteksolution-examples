import { cacheSignal } from 'react'

export const API_URL = process.env.API_URL ?? 'http://localhost:4000'

export async function getJson<T>(
  path: string,
  signal: AbortSignal | null = cacheSignal(),
): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, { signal })
  if (!res.ok) throw new Error(`API answered ${res.status} for ${path}`)
  return res.json()
}

// Aborts when the render ends OR when the time is up, whichever comes first.
export function renderSignalWithTimeout(ms: number): AbortSignal {
  const timeout = AbortSignal.timeout(ms)
  const render = cacheSignal()
  return render ? AbortSignal.any([render, timeout]) : timeout
}
