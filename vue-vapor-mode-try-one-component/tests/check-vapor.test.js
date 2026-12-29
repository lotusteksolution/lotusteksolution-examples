// @vitest-environment node
import { readFileSync } from 'node:fs'
import { expect, test } from 'vitest'
import { checkSource } from '../scripts/check-vapor.mjs'

const read = (path) => readFileSync(`${import.meta.dirname}/${path}`, 'utf8')
const messages = (source, name = 'Test.vue') => checkSource(source, name).map((f) => f.message)

test('finds every blocker in the old badge', () => {
  const found = messages(read('fixtures/OldPriceBadge.vue')).join('\n')
  expect(found).toContain('getCurrentInstance()')
  expect(found).toContain('v-highlight')
  expect(found).toContain('@vue:mounted')
  expect(found).toContain('$money')
})

test('passes the table we moved to Vapor', () => {
  expect(messages(read('../src/components/PriceTable.vue'))).toEqual([])
})

test('flags Options API, v-memo, $el and direct slot calls', () => {
  expect(messages('<script>export default { data: () => ({}) }</script>')[0]).toContain('Options API')
  expect(messages('<template><p v-memo="[a]" /></template>')).toEqual(['v-memo is ignored in Vapor'])
  expect(messages('const a = table.value.$el\nslots.default()', 'use.js')).toHaveLength(2)
})

test('reports the line in the .vue file', () => {
  expect(checkSource(read('fixtures/OldPriceBadge.vue'), 'OldPriceBadge.vue')[0].line).toBe(6)
})
