import type { RequestListener } from 'node:http'
import { text } from 'node:stream/consumers'
import { setTimeout as sleep } from 'node:timers/promises'

type Options = { reviewDelayMs: number; log: (line: string) => void }

// A stand-in for your real product service. Reviews are slow on purpose, and
// every request is logged as started, then finished or cancelled.
export function createApi({ reviewDelayMs, log }: Options): RequestListener {
  const names = new Map([['1', 'Mechanical keyboard']])

  return async (req, res) => {
    const label = `${req.method} ${req.url}`
    log(`started   ${label}`)
    res.on('close', () => {
      log(`${res.writableFinished ? 'finished ' : 'cancelled'} ${label}`)
    })

    const send = (status: number, body: unknown) => {
      if (res.destroyed) return
      res.writeHead(status, { 'content-type': 'application/json' })
      res.end(JSON.stringify(body))
    }

    const [, , id = '', child] = (req.url ?? '').split('/')
    if (!names.has(id)) return send(404, { error: 'not found' })

    if (child === 'reviews') {
      await sleep(reviewDelayMs)
      return send(200, [{ id: 'r1', text: 'Great to type on.' }])
    }
    if (req.method === 'PUT') {
      names.set(id, JSON.parse(await text(req)).name)
    }
    send(200, { id, name: names.get(id), price: 89 })
  }
}
