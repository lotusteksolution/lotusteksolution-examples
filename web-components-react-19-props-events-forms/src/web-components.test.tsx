import { act, createElement } from 'react'
import { hydrateRoot } from 'react-dom/client'
import { renderToString } from 'react-dom/server'
import { expect, test, vi } from 'vitest'
import { render } from 'vitest-browser-react'
import { HydratedRating } from './HydratedRating'
import { RatingFilter } from './RatingFilter'
import { ReviewForm } from './ReviewForm'
import type { StarRating } from './star-rating'

const LEVELS = ['Poor', 'Okay', 'Good', 'Great']

function ratingIn(container: Element) {
  return container.querySelector('star-rating') as StarRating
}

function clickStar(element: StarRating, label: string) {
  element.shadowRoot!.querySelector<HTMLButtonElement>(`[aria-label="${label}"]`)!.click()
}

test('assigns a property when the element has one, otherwise sets an attribute', async () => {
  const { container } = await render(<star-rating name="rating" levels={LEVELS} />)
  const element = ratingIn(container)

  expect(element.levels).toBe(LEVELS)
  expect(element.hasAttribute('levels')).toBe(false)
  expect(element.getAttribute('name')).toBe('rating')
})

test('listens for the exact event name after "on"', async () => {
  const exact = vi.fn()
  const camelCase = vi.fn()
  const { container } = await render(
    <star-rating
      levels={LEVELS}
      onrating-change={(event) => exact(event.detail.value)}
      // @ts-expect-error the typings reject the camelCase name
      onRatingChange={camelCase}
    />,
  )

  clickStar(ratingIn(container), 'Good')

  expect(exact).toHaveBeenCalledExactlyOnceWith(3)
  expect(camelCase).not.toHaveBeenCalled()
})

test('keeps React state and the element in sync', async () => {
  const screen = await render(<RatingFilter />)

  await screen.getByRole('button', { name: 'Great' }).click()
  await expect.element(screen.getByText('Showing 4 stars and up')).toBeVisible()

  await screen.getByRole('button', { name: 'Clear filter' }).click()
  await expect.element(screen.getByText('Showing all reviews')).toBeVisible()
  expect(ratingIn(screen.container).value).toBe(0)
})

test('does not force the element back when the value prop stays the same', async () => {
  const screen = await render(<star-rating levels={LEVELS} value={1} />)
  clickStar(ratingIn(screen.container), 'Great')

  await screen.rerender(<star-rating levels={LEVELS} value={1} />)

  expect(ratingIn(screen.container).value).toBe(4)
})

test('submits with a form action and resets to the default', async () => {
  const onSave = vi.fn(async () => {})
  const screen = await render(<ReviewForm onSave={onSave} />)
  const element = ratingIn(screen.container)
  expect(element.value).toBe(3)

  await screen.getByRole('button', { name: 'Great' }).click()
  await screen.getByLabelText('Comment').fill('Fast delivery')
  expect(element.value).toBe(4)
  await screen.getByRole('button', { name: 'Send review' }).click()

  await expect.poll(() => onSave.mock.calls).toEqual([[{ rating: 4, comment: 'Fast delivery' }]])
  await expect.poll(() => element.value).toBe(3)
})

test('loses object props when the element is defined after the first render', async () => {
  const { container } = await render(createElement('late-rating', { levels: LEVELS }))
  const element = container.querySelector('late-rating') as HTMLElement & { levels?: string[] }
  expect(element.getAttribute('levels')).toBe('Poor,Okay,Good,Great')

  customElements.define(
    'late-rating',
    class extends HTMLElement {
      levels: string[] = []
    },
  )

  expect(element.levels).toEqual([])
})

async function hydrate(ui: React.ReactElement) {
  const container = document.createElement('div')
  container.innerHTML = renderToString(ui)
  document.body.append(container)
  await act(async () => {
    hydrateRoot(container, ui)
  })
  return ratingIn(container)
}

test('hydration skips object props and on* listeners', async () => {
  const onRate = vi.fn()
  const element = await hydrate(<star-rating levels={LEVELS} onrating-change={onRate} />)

  expect(element.levels).toEqual([])
  element.dispatchEvent(new CustomEvent('rating-change', { detail: { value: 2 } }))
  expect(onRate).not.toHaveBeenCalled()
})

test('a callback ref works after hydration', async () => {
  const onRate = vi.fn()
  const element = await hydrate(<HydratedRating levels={LEVELS} onRate={onRate} />)

  clickStar(element, 'Okay')

  expect(onRate).toHaveBeenCalledExactlyOnceWith(2)
})
