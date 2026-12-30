import { vi } from 'vitest'

type Answer = () => Response

// Replaces fetch: each address gets its own answer, anything else is a 404.
export function fakeApi(answers: Record<string, Answer>) {
  const fetchMock = vi.fn(async (input: RequestInfo | URL, _init?: RequestInit) => {
    const answer = answers[String(input)]
    return answer ? answer() : new Response(null, { status: 404 })
  })
  vi.stubGlobal('fetch', fetchMock)
  return fetchMock
}
