import { mkdirSync, writeFileSync } from 'node:fs'

const customers = ['Ava Stone', 'Ben Ortiz', 'Chloe Park', 'Dan Weber', 'Elif Kaya', 'Femi Ade', 'Grace Lin', 'Hugo Silva']
const products = [
  { product: 'Desk lamp', category: 'Home', amountCents: 4900 },
  { product: 'Office chair', category: 'Home', amountCents: 18900 },
  { product: 'Headphones', category: 'Audio', amountCents: 12900 },
  { product: 'Speaker', category: 'Audio', amountCents: 7900 },
  { product: 'Keyboard', category: 'Computers', amountCents: 9900 },
  { product: 'Monitor', category: 'Computers', amountCents: 27900 },
]
const statuses = ['paid', 'paid', 'paid', 'paid', 'paid', 'paid', 'paid', 'pending', 'pending', 'refunded']

// A tiny random generator with a fixed seed, so everyone gets the same orders.
let seed = 42
function random() {
  seed = (seed * 16807) % 2147483647
  return seed / 2147483647
}
const pick = (list) => list[Math.floor(random() * list.length)]

const orders = Array.from({ length: 240 }, (_, i) => {
  const day = Math.floor((i / 240) * 365)
  return {
    id: `ORD-${1001 + i}`,
    date: new Date(Date.UTC(2026, 0, 1 + day)).toISOString().slice(0, 10),
    customer: pick(customers),
    ...pick(products),
    status: pick(statuses),
  }
})

mkdirSync('public/api', { recursive: true })
writeFileSync('public/api/orders.json', JSON.stringify(orders, null, 2))
console.log(`Wrote ${orders.length} orders to public/api/orders.json`)
