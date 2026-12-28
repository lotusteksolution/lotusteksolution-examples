// react-server-dom-webpack has no published types. This covers what the test uses.
declare module 'react-server-dom-webpack/server.edge' {
  export function renderToReadableStream(
    model: import('react').ReactNode,
    clientManifest: object,
    options?: { signal?: AbortSignal; onError?: (error: unknown) => void },
  ): ReadableStream<Uint8Array>
}
