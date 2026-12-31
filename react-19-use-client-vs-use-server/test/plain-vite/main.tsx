import { createRoot } from 'react-dom/client'
import { getPrice } from './price.ts'

createRoot(document.body).render(
  <button onClick={async () => alert(await getPrice())}>Load price</button>,
)
