// Runs the production build in real Chrome and prints the median of each step.
import { chromium } from 'playwright-core'
import { preview } from 'vite'

const ROWS = 5000
const WARMUP = 5
const ROUNDS = 40

const median = (list) => list.toSorted((a, b) => a - b)[Math.floor(list.length / 2)]

const server = await preview({ preview: { port: 4180 }, logLevel: 'warn' })
const browser = await chromium.launch({ channel: 'chrome' })
const page = await browser.newPage()
await page.goto('http://localhost:4180/bench.html')
await page.waitForFunction(() => window.runRound)

const samples = { vdom: [], vapor: [] }
for (let i = 0; i < WARMUP + ROUNDS; i++) {
  // Swap the order every round so neither version always runs first.
  const order = i % 2 ? ['vdom', 'vapor'] : ['vapor', 'vdom']
  for (const kind of order) {
    const round = await page.evaluate(([k, n]) => window.runRound(k, n), [kind, ROWS])
    if (i >= WARMUP) samples[kind].push(round)
  }
}

const table = {}
for (const step of ['mount', 'onePrice', 'select', 'replaceAll']) {
  table[step] = {
    'vdom (ms)': Number(median(samples.vdom.map((s) => s[step])).toFixed(2)),
    'vapor (ms)': Number(median(samples.vapor.map((s) => s[step])).toFixed(2)),
  }
}
console.log(`Chrome ${browser.version()}, ${ROWS} rows, median of ${ROUNDS} rounds`)
console.table(table)

await browser.close()
await server.close()
