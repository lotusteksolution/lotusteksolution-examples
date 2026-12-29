import { createApp, h, nextTick, ref, vaporInteropPlugin } from 'vue'
import PriceTable from './components/PriceTable.vue'
import PriceTableVapor from './components/PriceTableVapor.vue'
import { makeRows } from './rows.js'

const tables = { vdom: PriceTable, vapor: PriceTableVapor }

// Average milliseconds per change. Repeating matters because one Vapor
// update is shorter than the browser's timer can measure.
async function time(change, repeat = 1) {
  const start = performance.now()
  for (let i = 0; i < repeat; i++) {
    change(i)
    await nextTick()
  }
  return (performance.now() - start) / repeat
}

// One round: same parent, same rows, same plugin. Only the table differs.
window.runRound = async (kind, rowCount) => {
  const rows = ref(makeRows(rowCount))
  const selectedId = ref(null)
  const app = createApp({
    render: () => h(tables[kind], { rows: rows.value, selectedId: selectedId.value }),
  }).use(vaporInteropPlugin)

  const mount = await time(() => app.mount('#bench'))
  const onePrice = await time(() => (rows.value[0].price += 1), 20)
  const select = await time((i) => (selectedId.value = i + 1), 20)
  const replaceAll = await time(() => (rows.value = makeRows(rowCount)))

  // Fail loudly if a version was only fast because it skipped the work.
  const shown = document.querySelectorAll('#bench tr').length
  const picked = document.querySelector('#bench tr.selected td')?.textContent
  if (shown !== rowCount || picked !== 'Item 20') throw new Error(`${kind}: wrong DOM`)

  app.unmount()
  return { mount, onePrice, select, replaceAll }
}
