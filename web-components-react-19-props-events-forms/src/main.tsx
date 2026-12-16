import { StrictMode, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { RatingFilter } from './RatingFilter'
import { ReviewForm, type Review } from './ReviewForm'

function App() {
  const [saved, setSaved] = useState<Review[]>([])

  return (
    <main>
      <h1>Reviews</h1>
      <h2>Filter</h2>
      <RatingFilter />
      <h2>Write a review</h2>
      <ReviewForm onSave={async (review) => setSaved((all) => [...all, review])} />
      <ul>
        {saved.map((review, index) => (
          <li key={index}>
            {review.rating} stars: {review.comment}
          </li>
        ))}
      </ul>
    </main>
  )
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
