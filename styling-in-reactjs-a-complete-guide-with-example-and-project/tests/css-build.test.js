// @vitest-environment node
import postcss from 'postcss'
import { build } from 'vite'

// Builds for production and returns the CSS that would be shipped.
async function buildCss(input) {
  const result = await build({
    logLevel: 'silent',
    build: { write: false, rollupOptions: { input } },
  })
  const css = result.output.find((file) => file.fileName.endsWith('.css'))
  return String(css.source)
}

test('before: the page CSS is shipped first, so the button CSS wins', async () => {
  const css = await buildCss('src/before/main.jsx')

  expect(css).toContain('orangeButton')
  expect(css.indexOf('orangeButton')).toBeLessThan(css.indexOf('primaryButton'))
})

test('after: the layer order comes first and every rule is in a layer', async () => {
  const root = postcss.parse(await buildCss('index.html'))

  const layers = []
  root.walkAtRules('layer', (rule) => {
    for (const name of rule.params.split(',')) {
      if (!layers.includes(name.trim())) layers.push(name.trim())
    }
  })
  expect(layers).toEqual(['base', 'components', 'pages'])

  const unlayered = root.nodes.filter((node) => node.name !== 'layer')
  expect(unlayered.map(String)).toEqual([])
})
