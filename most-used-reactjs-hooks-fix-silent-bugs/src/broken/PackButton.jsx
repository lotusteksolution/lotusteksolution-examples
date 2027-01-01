import { useState } from 'react';

export default function PackButton() {
  const [quantity, setQuantity] = useState(1);

  function addThree() {
    setQuantity(quantity + 1);
    setQuantity(quantity + 1);
    setQuantity(quantity + 1);
  }

  return <button onClick={addThree}>+3 (now {quantity})</button>;
}
