import { useEffect, useState } from 'react';
import { searchProducts } from '../api.js';

export function useRacySearch(query) {
  const [items, setItems] = useState([]);

  useEffect(() => {
    searchProducts(query).then((found) => setItems(found));
  }, [query]);

  return { items };
}
