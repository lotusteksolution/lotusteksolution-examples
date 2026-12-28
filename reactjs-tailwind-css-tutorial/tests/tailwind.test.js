// @vitest-environment node
import { fileURLToPath } from 'node:url'
import tailwindcss from '@tailwindcss/vite'
import { build } from 'vite'
import { expect, test } from 'vitest'

// Runs a real production build in memory and returns the CSS it would ship.
async function buildCss(options) {
  const { output } = await build({ logLevel: 'silent', build: { write: false }, ...options })
  return output
    .filter((file) => file.fileName.endsWith('.css'))
    .map((file) => String(file.source))
    .join('\n')
}

test('the production CSS has the classes the app uses, and only those', async () => {
  const css = await buildCss()

  expect(css.includes('.bg-brand-600')).toBe(true)
  expect(css.includes('.sm\\:grid-cols-2')).toBe(true)
  expect(css.includes('.bg-red-600')).toBe(true)

  // Real Tailwind classes that nothing in src/ uses.
  expect(css.includes('.bg-pink-500')).toBe(false)
  expect(css.includes('.bg-green-600')).toBe(false)
})

test('a class name glued together at runtime gets no CSS', async () => {
  const css = await buildCss({
    root: fileURLToPath(new URL('./fixtures/dynamic-class', import.meta.url)),
    configFile: false,
    plugins: [tailwindcss()],
  })

  expect(css.includes('.text-white')).toBe(true)
  expect(css.includes('.bg-green-600')).toBe(false)
})
