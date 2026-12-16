import { useState } from 'react'

interface CartSummaryProps {
  unitPrice: number
  initialQuantity?: number
}

export function CartSummary({ unitPrice, initialQuantity = 1 }: CartSummaryProps) {
  const [quantity, setQuantity] = useState<number>(initialQuantity)

  return (
    <section>
      <p>Total: {(unitPrice * quantity).toFixed(2)}</p>
      <button type="button" onClick={() => setQuantity((q) => q + 1)}>
        Add one
      </button>
    </section>
  )
}
