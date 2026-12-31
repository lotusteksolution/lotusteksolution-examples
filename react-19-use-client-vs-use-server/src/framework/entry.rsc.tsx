import {
  decodeReply,
  loadServerAction,
  renderToReadableStream,
} from '@vitejs/plugin-rsc/rsc/server'
import { Root } from '../root.tsx'
import { createSession, runWithRequest } from '../session.ts'

// What travels from server to browser on every page load and every call.
export type RscPayload = {
  root: React.ReactNode
  returnValue?: { ok: boolean; data: unknown }
}

export default {
  fetch: (request: Request) => runWithRequest(request, () => handle(request)),
}

async function handle(request: Request): Promise<Response> {
  const url = new URL(request.url)

  if (url.pathname === '/demo-login') {
    const token = createSession(url.searchParams.get('user') ?? '')
    return new Response(null, {
      status: 303,
      headers: {
        location: '/',
        'set-cookie': `session=${token}; Path=/; HttpOnly; SameSite=Lax`,
      },
    })
  }

  // A call to a "use server" function is a POST with the function's id.
  const actionId = request.headers.get('x-rsc-action')
  let returnValue: RscPayload['returnValue']
  if (request.method === 'POST') {
    if (!actionId) return new Response('Missing action id', { status: 400 })
    const isForm = request.headers
      .get('content-type')
      ?.startsWith('multipart/form-data')
    const body = isForm ? await request.formData() : await request.text()
    try {
      const args = await decodeReply(body)
      const action = await loadServerAction(actionId)
      returnValue = { ok: true, data: await action.apply(null, args) }
    } catch (error) {
      console.error(error)
      returnValue = { ok: false, data: new Error('Server function failed') }
    }
  }

  // Render after the call, so the new page already shows the change.
  const payload: RscPayload = { root: <Root url={url} />, returnValue }
  const rscStream = renderToReadableStream<RscPayload>(payload)

  if (actionId) {
    return new Response(rscStream, {
      status: returnValue?.ok === false ? 500 : 200,
      headers: { 'content-type': 'text/x-component;charset=utf-8' },
    })
  }

  const ssr = await import.meta.viteRsc.loadModule<
    typeof import('./entry.ssr.tsx')
  >('ssr', 'index')
  return new Response(await ssr.renderHtml(rscStream), {
    headers: { 'content-type': 'text/html;charset=utf-8' },
  })
}

if (import.meta.hot) import.meta.hot.accept()
