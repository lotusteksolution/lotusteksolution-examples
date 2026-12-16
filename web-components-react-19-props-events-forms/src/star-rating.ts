export type RatingChangeDetail = { value: number }

const STYLES = `
  button { font-size: 2rem; border: 0; background: none; cursor: pointer; color: #9aa3b2; }
  button[aria-pressed="true"] { color: #f39c34; }
`

export class StarRating extends HTMLElement {
  static formAssociated = true

  #internals = this.attachInternals()
  #root = this.attachShadow({ mode: 'open' })
  #levels: string[] = []
  #value = 0

  connectedCallback() {
    if (this.#value === 0) this.value = this.#defaultValue()
  }

  get levels() {
    return this.#levels
  }

  set levels(next: string[]) {
    this.#levels = next
    this.#renderButtons()
  }

  get value() {
    return this.#value
  }

  set value(next: number) {
    this.#value = next
    this.#internals.setFormValue(next === 0 ? null : String(next))
    this.#paint()
  }

  // The browser calls this when the surrounding form is reset.
  formResetCallback() {
    this.value = this.#defaultValue()
  }

  #defaultValue() {
    return Number(this.getAttribute('default-value') ?? 0)
  }

  #select(value: number) {
    this.value = value
    this.dispatchEvent(
      new CustomEvent<RatingChangeDetail>('rating-change', {
        detail: { value },
        bubbles: true,
      }),
    )
  }

  #renderButtons() {
    const style = document.createElement('style')
    style.textContent = STYLES
    const buttons = this.#levels.map((label, index) => {
      const button = document.createElement('button')
      button.type = 'button'
      button.textContent = '★'
      button.setAttribute('aria-label', label)
      button.addEventListener('click', () => this.#select(index + 1))
      return button
    })
    this.#root.replaceChildren(style, ...buttons)
    this.#paint()
  }

  #paint() {
    this.#root.querySelectorAll('button').forEach((button, index) => {
      button.setAttribute('aria-pressed', String(index < this.#value))
    })
  }
}

if (!customElements.get('star-rating')) {
  customElements.define('star-rating', StarRating)
}
