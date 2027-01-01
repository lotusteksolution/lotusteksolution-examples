import { useState } from 'react';
import { Button } from 'react-bootstrap';
import { usePrevious } from './usePrevious.js';

export function PriceTag({ usePrev = usePrevious }) {
  const [price, setPrice] = useState(10);
  const [inCart, setInCart] = useState(false);
  const previousPrice = usePrev(price);

  return (
    <>
      <p>Now: {price}</p>
      <p>Before: {previousPrice ?? 'none'}</p>
      <Button onClick={() => setPrice(price + 5)}>Raise price</Button>{' '}
      <Button variant="secondary" onClick={() => setInCart(!inCart)}>
        {inCart ? 'Remove from cart' : 'Add to cart'}
      </Button>
    </>
  );
}
