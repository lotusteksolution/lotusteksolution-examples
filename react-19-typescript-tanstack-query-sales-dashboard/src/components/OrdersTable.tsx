import { useMemo, useState } from 'react'
import type { Order } from '../api/orders'
import { formatDate, formatMoney } from '../lib/format'
import { findOrders, getPage, type Sort, type SortKey } from '../lib/table'

const PAGE_SIZE = 10

const columns: { key: SortKey; label: string }[] = [
  { key: 'date', label: 'Date' },
  { key: 'customer', label: 'Customer' },
  { key: 'product', label: 'Product' },
  { key: 'status', label: 'Status' },
  { key: 'amountCents', label: 'Amount' },
]

const buttonStyle =
  'rounded-lg border border-line px-3 py-1.5 hover:bg-page disabled:cursor-not-allowed disabled:opacity-50'

export function OrdersTable({ orders }: { orders: Order[] }) {
  const [search, setSearch] = useState('')
  const [sort, setSort] = useState<Sort>({ key: 'date', ascending: false })
  const [page, setPage] = useState(1)

  const rows = useMemo(() => findOrders(orders, search, sort), [orders, search, sort])
  const { pageCount, pageRows } = getPage(rows, page, PAGE_SIZE)

  function changeSearch(text: string) {
    setSearch(text)
    setPage(1)
  }

  function changeSort(key: SortKey) {
    setSort({ key, ascending: sort.key === key ? !sort.ascending : true })
    setPage(1)
  }

  return (
    <>
      <input
        type="search"
        aria-label="Search orders"
        placeholder="Search by customer, product or status"
        value={search}
        onChange={(event) => changeSearch(event.target.value)}
        className="mb-4 w-full max-w-sm rounded-lg border border-line bg-surface px-3 py-2"
      />

      <table className="w-full text-left text-sm">
        <thead>
          <tr className="border-b border-line">
            {columns.map(({ key, label }) => {
              const isSorted = sort.key === key
              const direction = sort.ascending ? 'ascending' : 'descending'
              return (
                <th key={key} aria-sort={isSorted ? direction : 'none'} className="py-2 pr-4">
                  <button type="button" onClick={() => changeSort(key)} className="font-semibold">
                    {label}
                    <span aria-hidden="true">{isSorted ? (sort.ascending ? ' ↑' : ' ↓') : ''}</span>
                  </button>
                </th>
              )
            })}
          </tr>
        </thead>
        <tbody>
          {pageRows.map((order) => (
            <tr key={order.id} className="border-b border-line">
              <td className="py-2.5 pr-4 whitespace-nowrap">{formatDate(order.date)}</td>
              <td className="py-2.5 pr-4 whitespace-nowrap">{order.customer}</td>
              <td className="py-2.5 pr-4 whitespace-nowrap">{order.product}</td>
              <td className="py-2.5 pr-4 capitalize">{order.status}</td>
              <td className="py-2.5 pr-4 tabular-nums">{formatMoney(order.amountCents)}</td>
            </tr>
          ))}
        </tbody>
      </table>
      {rows.length === 0 && <p className="py-6 text-muted">No orders match your search.</p>}

      <div className="mt-4 flex items-center gap-3 text-sm">
        <button type="button" className={buttonStyle} disabled={page === 1} onClick={() => setPage(page - 1)}>
          Previous
        </button>
        <span aria-live="polite">
          Page {page} of {pageCount} ({rows.length} found)
        </span>
        <button type="button" className={buttonStyle} disabled={page === pageCount} onClick={() => setPage(page + 1)}>
          Next
        </button>
      </div>
    </>
  )
}
