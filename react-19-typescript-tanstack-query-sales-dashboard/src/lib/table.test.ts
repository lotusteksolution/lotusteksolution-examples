import { expect, test } from 'vitest'
import { testOrders } from '../test/orders'
import { findOrders, getPage } from './table'

const ids = (orders: { id: string }[]) => orders.map((order) => order.id)

test('search ignores case and extra spaces', () => {
  const found = findOrders(testOrders, '  AVA ', { key: 'date', ascending: true })
  expect(ids(found)).toEqual(['ORD-1', 'ORD-4'])
})

test('sorts amounts as numbers and leaves the original list alone', () => {
  const before = ids(testOrders)
  const sorted = findOrders(testOrders, '', { key: 'amountCents', ascending: true })

  expect(ids(sorted)).toEqual(['ORD-2', 'ORD-3', 'ORD-4', 'ORD-1'])
  expect(ids(testOrders)).toEqual(before)
})

test('cuts the rows into pages', () => {
  expect(getPage([1, 2, 3, 4, 5], 3, 2)).toEqual({ pageCount: 3, pageRows: [5] })
  expect(getPage([], 1, 2)).toEqual({ pageCount: 1, pageRows: [] })
})
