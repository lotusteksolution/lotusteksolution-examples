'use client'

import { useState, useTransition } from 'react'
import Button from 'react-bootstrap/Button'

export type CardOrder = {
  id: string
  item: string
  total: number
  status: 'processing' | 'cancelled'
}

export type CancelResult = { error: string | null }

type Props = {
  order: CardOrder
  cancel: (orderId: string) => Promise<CancelResult>
}

export function OrderCard({ order, cancel }: Props) {
  const [open, setOpen] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [isPending, startTransition] = useTransition()

  function handleCancel() {
    startTransition(async () => {
      const result = await cancel(order.id)
      setError(result.error)
    })
  }

  return (
    <div className="card shadow-sm mb-3">
      <div className="card-body">
        <div className="d-flex justify-content-between align-items-center">
          <h2 className="h5 mb-0">{order.item}</h2>
          <span
            className={
              order.status === 'cancelled'
                ? 'badge text-bg-secondary'
                : 'badge text-bg-success'
            }
          >
            {order.status}
          </span>
        </div>

        {open && (
          <p className="mt-3 mb-0">
            Order {order.id}, total ${order.total}
          </p>
        )}
        {error && <div className="alert alert-danger mt-3 mb-0">{error}</div>}

        <div className="mt-3 d-flex gap-2">
          <Button
            size="sm"
            variant="outline-primary"
            onClick={() => setOpen(!open)}
          >
            {open ? 'Hide details' : 'Show details'}
          </Button>
          <Button
            size="sm"
            variant="outline-danger"
            disabled={isPending || order.status === 'cancelled'}
            onClick={handleCancel}
          >
            {isPending ? 'Cancelling...' : 'Cancel order'}
          </Button>
        </div>
      </div>
    </div>
  )
}
