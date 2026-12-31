import {
  createFromReadableStream,
  getClientEntryUrl,
} from '@vitejs/plugin-rsc/ssr'
import { use } from 'react'
import { renderToReadableStream } from 'react-dom/server.edge'
import { injectRSCPayload } from 'rsc-html-stream/server'
import type { RscPayload } from './entry.rsc.tsx'

// Client Components run here too: this is where they become HTML.
export async function renderHtml(rscStream: ReadableStream<Uint8Array>) {
  const [forHtml, forBrowser] = rscStream.tee()

  let payload: Promise<RscPayload> | undefined
  function SsrRoot() {
    payload ??= createFromReadableStream<RscPayload>(forHtml)
    return use(payload).root
  }

  const html = await renderToReadableStream(<SsrRoot />, {
    bootstrapScriptContent: `import(${JSON.stringify(getClientEntryUrl())})`,
  })
  return html.pipeThrough(injectRSCPayload(forBrowser))
}
