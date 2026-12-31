import {
  createFromFetch,
  createFromReadableStream,
  encodeReply,
  setServerCallback,
} from '@vitejs/plugin-rsc/browser'
import { startTransition, useEffect, useState } from 'react'
import { hydrateRoot } from 'react-dom/client'
import { rscStream } from 'rsc-html-stream/client'
import type { RscPayload } from './entry.rsc.tsx'

let showPayload: (payload: RscPayload) => void

// React calls this whenever the browser calls a "use server" function.
setServerCallback(async (id, args) => {
  const response = fetch(window.location.href, {
    method: 'POST',
    headers: { 'x-rsc-action': id },
    body: await encodeReply(args),
  })
  const payload = await createFromFetch<RscPayload>(response)
  startTransition(() => showPayload(payload))
  const { ok, data } = payload.returnValue!
  if (!ok) throw data
  return data
})

async function main() {
  const initial = await createFromReadableStream<RscPayload>(rscStream)

  function BrowserRoot() {
    const [payload, setPayload] = useState(initial)
    useEffect(() => {
      showPayload = setPayload
    }, [])
    return payload.root
  }

  hydrateRoot(document, <BrowserRoot />)

  if (import.meta.hot) {
    import.meta.hot.on('rsc:update', () => window.location.reload())
  }
}

main()
