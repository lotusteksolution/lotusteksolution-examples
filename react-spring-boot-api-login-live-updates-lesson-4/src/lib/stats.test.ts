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

test('groups revenue by month and by category', () => {
  expect(revenueByMonth(testOrders.toReversed())).toEqual([
    { label: 'Jan 26', revenueCents: 25000 },
    { label: 'Feb 26', revenueCents: 11000 },
  ])
  expect(revenueByCategory(testOrders)).toEqual([
    { label: 'Computers', revenueCents: 31000 },
    { label: 'Audio', revenueCents: 5000 },
  ])
})
