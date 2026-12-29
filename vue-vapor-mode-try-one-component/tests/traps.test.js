import { createApp, createVaporApp, h, nextTick, ref, vaporInteropPlugin } from 'vue'
import { afterEach, beforeEach, expect, test, vi } from 'vitest'
import PriceTableVapor from '../src/components/PriceTableVapor.vue'
import Glob from './fixtures/Glob.vue'
import InstanceProbe from './fixtures/InstanceProbe.vue'
import ObjDir from './fixtures/ObjDir.vue'
import PriceBadgeVapor from './fixtures/PriceBadgeVapor.vue'
import SlotHost from './fixtures/SlotHost.vue'
import SlotHostVdom from './fixtures/SlotHostVdom.vue'

const rows = [{ id: 1, name: 'Tea', price: 4 }]
let warn

beforeEach(() => {
  warn = vi.spyOn(console, 'warn').mockImplementation(() => {})
})
afterEach(() => vi.restoreAllMocks())

const warnings = () => warn.mock.calls.map((call) => String(call[0])).join('\n')

function mount(root, setup = () => {}) {
  const el = document.createElement('div')
  const app = createApp(root).use(vaporInteropPlugin)
  setup(app)
  app.mount(el)
  return el
}

test('without vaporInteropPlugin a Vapor child crashes the VDOM app', () => {
  const app = createApp({ render: () => h(PriceTableVapor, { rows }) })
  expect(() => app.mount(document.createElement('div'))).toThrow()
  expect(warnings()).toContain('interop was not installed')
})

test('rc.21: createVaporApp takes plain root props, not getters', () => {
  const plain = document.createElement('div')
  createVaporApp(PriceTableVapor, { rows }).mount(plain)
  expect(plain.querySelectorAll('tr')).toHaveLength(1)

  const getter = document.createElement('div')
  createVaporApp(PriceTableVapor, { rows: () => rows }).mount(getter)
  expect(getter.querySelectorAll('tr')).toHaveLength(0)
  expect(warnings()).toContain('Expected Array, got Function')
})

test('getCurrentInstance() is null inside a Vapor component', () => {
  expect(mount(InstanceProbe).textContent).toBe('null')
})

test('globalProperties do not reach a Vapor template', () => {
  const setup = (app) => (app.config.globalProperties.$money = (n) => `$${n}`)
  expect(() => mount(Glob, setup)).toThrow('$money is not a function')
})

test('an object directive is skipped with a warning', () => {
  expect(mount(ObjDir).querySelector('p').classList.contains('highlight')).toBe(false)
  expect(warnings()).toContain('Vapor directives must be a function')
})

test('a VDOM child cannot inspect slot content that comes from Vapor', () => {
  const types = []
  const child = {
    setup: (_, { slots }) => () => {
      const content = slots.default()
      types.push(content[0].type)
      return content
    },
  }
  mount({ render: () => h(SlotHostVdom, { child }) })
  mount({ render: () => h(SlotHost, { child }) })
  expect(types[0]).toBe('span')
  expect(typeof types[1]).toBe('symbol')
})

test('a ref to a Vapor component has no $el in the development build', () => {
  const table = ref()
  mount({ render: () => h(PriceTableVapor, { ref: table, rows }) })
  expect(table.value).toBeTruthy()
  expect(table.value.$el).toBeUndefined()
})

test('the rewritten badge works: inject, useId and a function directive', async () => {
  const price = ref(20)
  const el = mount({ render: () => h(PriceBadgeVapor, { price: price.value }) }, (app) =>
    app.provide('money', (n) => `$${n.toFixed(2)}`),
  )
  const badge = el.querySelector('p')
  expect(badge.textContent).toBe('$20.00')
  expect(badge.id).not.toBe('')
  expect(badge.classList.contains('highlight')).toBe(false)

  price.value = 80
  await nextTick()
  expect(badge.classList.contains('highlight')).toBe(true)
})
