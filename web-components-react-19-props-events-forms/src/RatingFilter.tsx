import { useState } from 'react'
import './star-rating'

const LEVELS = ['Poor', 'Okay', 'Good', 'Great']

export function RatingFilter() {
  const [minimum, setMinimum] = useState(0)

  return (
    <section>
      <star-rating
        levels={LEVELS}
        value={minimum}
        onrating-change={(event) => setMinimum(event.detail.value)}
      />
      <p>{minimum === 0 ? 'Showing all reviews' : `Showing ${minimum} stars and up`}</p>
      <button type="button" onClick={() => setMinimum(0)}>
        Clear filter
      </button>
    </section>
  )
}
