import { Suspense, use, ViewTransition } from 'react';
import { fetchProducts } from './data.js';

export function HomePage() {
  return (
    <section>
      <h2>Home</h2>
      <p>Pick a tab. Moving right slides left, moving left slides right.</p>
    </section>
  );
}

function ProductList() {
  const products = use(fetchProducts());
  return (
    <ul className="products">
      {products.map((p) => (
        <li key={p.id}>
          {p.name} - ${p.price}
        </li>
      ))}
    </ul>
  );
}

function ProductsSkeleton() {
  return <p className="skeleton">Loading products...</p>;
}

export function ProductsPage() {
  return (
    <section>
      <h2>Products</h2>
      <ViewTransition update="auto" default="none">
        <Suspense fallback={<ProductsSkeleton />}>
          <ProductList />
        </Suspense>
      </ViewTransition>
    </section>
  );
}

export function AboutPage() {
  return (
    <section>
      <h2>About</h2>
      <p>A tiny router built on startTransition and addTransitionType.</p>
    </section>
  );
}
