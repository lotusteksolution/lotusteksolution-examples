import { useEffect } from 'react';
import { Alert, Button, Col, Row, Spinner } from 'react-bootstrap';
import { useDispatch, useSelector } from 'react-redux';
import ProductCard from './ProductCard';
import {
  fetchProducts,
  selectProducts,
  selectProductsError,
  selectProductsStatus,
} from './productsSlice';

export default function ProductList() {
  const dispatch = useDispatch();
  const products = useSelector(selectProducts);
  const status = useSelector(selectProductsStatus);
  const error = useSelector(selectProductsError);

  useEffect(() => {
    dispatch(fetchProducts());
  }, [dispatch]);

  if (status === 'failed') {
    return (
      <Alert variant="danger">
        <p>{error}</p>
        <Button variant="danger" onClick={() => dispatch(fetchProducts())}>
          Try again
        </Button>
      </Alert>
    );
  }

  if (status !== 'succeeded') {
    return <Spinner role="status" aria-label="Loading products" />;
  }

  return (
    <Row xs={1} md={2} className="g-3">
      {products.map((product) => (
        <Col key={product.id}>
          <ProductCard product={product} />
        </Col>
      ))}
    </Row>
  );
}
