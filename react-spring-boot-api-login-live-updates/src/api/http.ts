export class ApiError extends Error {
  status: number

  constructor(status: number) {
    super(`The server answered with status ${status}`)
    this.status = status
  }
}

export const isUnauthorized = (error: unknown) => error instanceof ApiError && error.status === 401

function csrfToken() {
  const cookie = document.cookie.split('; ').find((entry) => entry.startsWith('XSRF-TOKEN='))
  return cookie?.slice('XSRF-TOKEN='.length) ?? ''
}

export async function request(path: string, init: RequestInit = {}): Promise<Response> {
  const headers = new Headers(init.headers)
  if (init.method === 'POST') {
    headers.set('X-XSRF-TOKEN', csrfToken())
  }
  const response = await fetch(path, { ...init, headers })
  if (!response.ok) {
    throw new ApiError(response.status)
  }
  return response
}
