import { expect, test } from 'vitest'
import { testOrders } from '../test/orders'
import { getStats, revenueByCategory, revenueByMonth } from './stats'

test('counts revenue from paid orders only', () => {
  expect(getStats(testOrders)).toEqual({
    revenueCents: 36000,
    orderCount: 4,
    averageCents: 12000,
    refundRate: 0.25,
  })
})

test('returns zeros instead of NaN when there are no orders', () => {
  expect(getStats([])).toEqual({ revenueCents: 0, orderCount: 0, averageCents: 0, refundRate: 0 })
})

test('groups revenue by month, oldest first', () => {
  expect(revenueByMonth(testOrders.toReversed())).toEqual([
    { label: 'Jan', revenueCents: 25000 },
    { label: 'Feb', revenueCents: 11000 },
  ])
})

test('groups revenue by category, biggest first', () => {
  expect(revenueByCategory(testOrders)).toEqual([
    { label: 'Computers', revenueCents: 31000 },
    { label: 'Audio', revenueCents: 5000 },
  ])
})
