import { useMemo, useRef, useState } from 'react';
import { Alert, Button, Card, Form, InputGroup, ListGroup } from 'react-bootstrap';
import ProductRow from './ProductRow.jsx';
import { sortProducts } from './sortProducts.js';
import { useProductSearch } from './useProductSearch.js';

export default function ProductSearch({ onAdd }) {
  const [query, setQuery] = useState('');
  const [sortBy, setSortBy] = useState('name');
  const inputRef = useRef(null);
  const { items, error, isLoading } = useProductSearch(query);

  const sorted = useMemo(() => sortProducts(items, sortBy), [items, sortBy]);

  function clearSearch() {
    setQuery('');
    inputRef.current.focus();
  }

  return (
    <Card className="shadow-sm">
      <Card.Header as="h2" className="h5 mb-0 py-3">Products</Card.Header>
      <Card.Body>
        <InputGroup className="mb-3">
          <Form.Control
            ref={inputRef}
            aria-label="Search products"
            placeholder="Try typing: mo"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
          <Button variant="outline-secondary" onClick={clearSearch}>Clear</Button>
        </InputGroup>
        <Form.Select
          className="mb-3"
          aria-label="Sort by"
          value={sortBy}
          onChange={(e) => setSortBy(e.target.value)}
        >
          <option value="name">Sort by name</option>
          <option value="price">Sort by price</option>
        </Form.Select>
        {error && <Alert variant="danger">Search failed. Please try again.</Alert>}
        <p className="text-body-secondary small" role="status">
          {isLoading ? 'Searching...' : `${items.length} found`}
        </p>
        <ListGroup>
          {sorted.map((product) => (
            <ProductRow key={product.id} product={product} onAdd={onAdd} />
          ))}
        </ListGroup>
      </Card.Body>
    </Card>
  );
}
