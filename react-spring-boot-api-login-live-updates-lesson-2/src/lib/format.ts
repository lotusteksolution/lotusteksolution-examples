const money = new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' })
const wholeMoney = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0,
})
const month = new Intl.DateTimeFormat('en-US', { month: 'short', year: '2-digit', timeZone: 'UTC' })
const day = new Intl.DateTimeFormat('en-US', { dateStyle: 'medium', timeZone: 'UTC' })

export const formatDate = (date: string) => day.format(new Date(date))
export const formatMoney = (cents: number) => money.format(cents / 100)
export const formatWholeMoney = (cents: number) => wholeMoney.format(cents / 100)
export const formatMonth = (yearMonth: string) => month.format(new Date(`${yearMonth}-01`))
