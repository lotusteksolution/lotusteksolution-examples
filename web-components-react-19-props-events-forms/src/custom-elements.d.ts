import type { DetailedHTMLProps, HTMLAttributes } from 'react'
import type { RatingChangeDetail, StarRating } from './star-rating'

type StarRatingProps = DetailedHTMLProps<HTMLAttributes<StarRating>, StarRating> & {
  name?: string
  levels: string[]
  value?: number
  'default-value'?: number
  'onrating-change'?: (event: CustomEvent<RatingChangeDetail>) => void
}

declare module 'react' {
  namespace JSX {
    interface IntrinsicElements {
      'star-rating': StarRatingProps
    }
  }
}
