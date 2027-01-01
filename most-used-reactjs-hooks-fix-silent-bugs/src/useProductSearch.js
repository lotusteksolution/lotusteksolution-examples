import { useEffect, useState } from 'react';
import { searchProducts } from './api.js';

const NOTHING_YET = { query: null, items: [], error: null };

export function useProductSearch(query) {
  const [result, setResult] = useState(NOTHING_YET);

  useEffect(() => {
    let ignore = false;

    searchProducts(query).then(
      (items) => {
        if (!ignore) setResult({ query, items, error: null });
      },
      (error) => {
        if (!ignore) setResult({ query, items: [], error });
      }
    );

    return () => {
      ignore = true;
    };
  }, [query]);

  // No extra state needed: we are loading until the answer matches the question.
  return { ...result, isLoading: result.query !== query };
}
