import './index.css'
import { ProductPage } from './product-page.tsx'

export function Root(_props: { url: URL }) {
  return (
    <html lang="en">
      <head>
        <meta charSet="UTF-8" />
        <link rel="icon" type="image/svg+xml" href="/vite.svg" />
        <meta name="viewport" content="width=device-width, initial-scale=1.0" />
        <title>cacheSignal demo</title>
      </head>
      <body>
        <ProductPage id="1" />
      </body>
    </html>
  )
}
