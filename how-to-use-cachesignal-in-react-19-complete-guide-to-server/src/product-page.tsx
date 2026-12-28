import { Suspense } from 'react'
import { renameProduct } from './action.tsx'
import { getProduct } from './lib/products.ts'
import { getReviews } from './lib/reviews.ts'

export function ProductPage({ id }: { id: string }) {
  return (
    <main>
      <ProductTitle id={id} />
      <ProductPrice id={id} />
      <form action={renameProduct.bind(null, id)}>
        <input name="name" aria-label="New name" required />
        <button>Rename</button>
      </form>
      <Suspense fallback={<p>Loading reviews...</p>}>
        <Reviews id={id} />
      </Suspense>
    </main>
  )
}

async function ProductTitle({ id }: { id: string }) {
  const product = await getProduct(id)
  return <h1>{product.name}</h1>
}

async function ProductPrice({ id }: { id: string }) {
  const product = await getProduct(id)
  return <p>Price: ${product.price}</p>
}

async function Reviews({ id }: { id: string }) {
  const reviews = await getReviews(id)
  return (
    <ul>
      {reviews.map((review) => (
        <li key={review.id}>{review.text}</li>
      ))}
    </ul>
  )
}
