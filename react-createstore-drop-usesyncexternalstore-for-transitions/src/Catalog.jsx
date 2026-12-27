import { Suspense, startTransition, use } from 'react';
import { CATEGORIES, getProducts } from './products.js';
import { useExternalStore } from './externalStore.js';
import { useStore } from './transitionStore.js';

function ProductList({ category }) {
  const products = use(getProducts(category));
  return (
    <ul>
      {products.map((name) => (
        <li key={name}>{name}</li>
      ))}
    </ul>
  );
}

function Catalog({ category, onPick }) {
  return (
    <section>
      <nav>
        {CATEGORIES.map((c) => (
          <button key={c} aria-pressed={c === category} onClick={() => onPick(c)}>
            {c}
          </button>
        ))}
      </nav>
      <Suspense fallback={<p>Loading products...</p>}>
        <ProductList category={category} />
      </Suspense>
    </section>
  );
}

// Before: startTransition is ignored for useSyncExternalStore updates.
export function BeforeCatalog({ store }) {
  const category = useExternalStore(store);
  return <Catalog category={category} onPick={(c) => startTransition(() => store.set(c))} />;
}

// After: store.update is a transition, so the old list stays on screen.
export function AfterCatalog({ store }) {
  const category = useStore(store);
  return <Catalog category={category} onPick={(c) => store.update(c)} />;
}
