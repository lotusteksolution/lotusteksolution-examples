import { useMemo, useState } from 'react'
import Badge from 'react-bootstrap/Badge'
import Button from 'react-bootstrap/Button'
import Card from 'react-bootstrap/Card'
import Form from 'react-bootstrap/Form'
import Table from 'react-bootstrap/Table'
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

const statusColor = { paid: 'success', pending: 'warning', refunded: 'secondary' }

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
    <Card body>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <h2 className="h6 mb-0">Orders</h2>
        <Form.Control
          type="search"
          size="sm"
          aria-label="Search orders"
          placeholder="Search customer, product or status"
          value={search}
          onChange={(event) => changeSearch(event.target.value)}
          style={{ maxWidth: 280 }}
        />
      </div>

      <Table hover responsive className="align-middle mb-0">
        <thead>
          <tr>
            {columns.map(({ key, label }) => (
              <th
                key={key}
                aria-sort={sort.key !== key ? 'none' : sort.ascending ? 'ascending' : 'descending'}
              >
                <Button variant="link" className="p-0 fw-semibold text-body text-decoration-none" onClick={() => changeSort(key)}>
                  {label}
                  <span aria-hidden="true">{sort.key === key ? (sort.ascending ? ' ↑' : ' ↓') : ''}</span>
                </Button>
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {pageRows.map((order) => (
            <tr key={order.id}>
              <td className="text-nowrap">{formatDate(order.date)}</td>
              <td className="text-nowrap">{order.customer}</td>
              <td className="text-nowrap">{order.product}</td>
              <td>
                <Badge bg={statusColor[order.status]} className="text-capitalize">
                  {order.status}
                </Badge>
              </td>
              <td>{formatMoney(order.amountCents)}</td>
            </tr>
          ))}
        </tbody>
      </Table>
      {rows.length === 0 && <p className="text-body-secondary mt-3 mb-0">No orders found.</p>}

      <div className="d-flex align-items-center gap-3 mt-3 small">
        <Button variant="outline-secondary" size="sm" disabled={page === 1} onClick={() => setPage(page - 1)}>
          Previous
        </Button>
        <span aria-live="polite">
          Page {page} of {pageCount} ({rows.length} found)
        </span>
        <Button variant="outline-secondary" size="sm" disabled={page >= pageCount} onClick={() => setPage(page + 1)}>
          Next
        </Button>
      </div>
    </Card>
  )
}
