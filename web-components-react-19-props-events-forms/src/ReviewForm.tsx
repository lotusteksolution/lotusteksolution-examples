import './star-rating'

const LEVELS = ['Poor', 'Okay', 'Good', 'Great']

export type Review = { rating: number; comment: string }

export function ReviewForm({ onSave }: { onSave: (review: Review) => Promise<void> }) {
  async function submitReview(formData: FormData) {
    await onSave({
      rating: Number(formData.get('rating')),
      comment: String(formData.get('comment')),
    })
  }

  return (
    <form action={submitReview}>
      <star-rating name="rating" default-value={3} levels={LEVELS} />
      <label>
        Comment <input name="comment" />
      </label>
      <button type="submit">Send review</button>
    </form>
  )
}
