import { readFileSync } from 'node:fs'
import { createApp, h, nextTick, ref, vaporInteropPlugin } from 'vue'
import { expect, test } from 'vitest'
import App from '../src/App.vue'
import PriceTable from '../src/components/PriceTable.vue'
import PriceTableVapor from '../src/components/PriceTableVapor.vue'

function mount(root) {
  const el = document.createElement('div')
  createApp(root).use(vaporInteropPlugin).mount(el)
  return el
}

// Rows that count how often a template reads their name.
function countingRows(count) {
  const reads = { total: 0 }
  const rows = Array.from({ length: count }, (_, i) => ({
    id: i + 1,
    price: 10,
    get name() {
      reads.total++
      return `Item ${i + 1}`
    },
  }))
  return { rows: ref(rows), reads }
}

async function readsAfterOnePriceChange(Table) {
  const { rows, reads } = countingRows(100)
  const el = mount({ render: () => h(Table, { rows: rows.value }) })
  reads.total = 0
  rows.value[0].price = 99
  await nextTick()
  expect(el.querySelector('tr').textContent).toBe('Item 199.00')
  return reads.total
}

test('one price change re-reads 100 rows in VDOM and 1 in Vapor', async () => {
  expect(await readsAfterOnePriceChange(PriceTable)).toBe(100)
  expect(await readsAfterOnePriceChange(PriceTableVapor)).toBe(1)
})

test('the two tables differ only by the vapor attribute', () => {
  const read = (name) => readFileSync(`${import.meta.dirname}/../src/components/${name}`, 'utf8')
  expect(read('PriceTableVapor.vue').replace('<script setup vapor>', '<script setup>')).toBe(
    read('PriceTable.vue'),
  )
})

test('props, events and slots cross the boundary in the real app', async () => {
  const el = mount(App)
  expect(el.querySelectorAll('tr')).toHaveLength(1000)
  expect(el.querySelector('caption').textContent).toBe('Selected: none')

  el.querySelectorAll('tr')[1].click()
  await nextTick()
  expect(el.querySelector('caption').textContent).toBe('Selected: 2')
  expect(el.querySelector('tr.selected td').textContent).toBe('Item 2')

  el.querySelector('#raise').click()
  await nextTick()
  expect(el.querySelector('tr').textContent).toBe('Item 111.00')
})
