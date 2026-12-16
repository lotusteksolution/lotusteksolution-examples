import { useCallback } from 'react'
import type { RatingChangeDetail, StarRating } from './star-rating'

type Props = { levels: string[]; onRate: (value: number) => void }

export function HydratedRating({ levels, onRate }: Props) {
  const ref = useCallback(
    (element: StarRating | null) => {
      if (!element) return
      const listener = (event: Event) =>
        onRate((event as CustomEvent<RatingChangeDetail>).detail.value)
      element.levels = levels
      element.addEventListener('rating-change', listener)
      return () => element.removeEventListener('rating-change', listener)
    },
    [levels, onRate],
  )

  return <star-rating ref={ref} levels={levels} />
}
