import { useEffect, useRef, useState } from 'react';
import { Button } from 'react-bootstrap';

export function RenderCounter() {
  const [count, setCount] = useState(0);
  const renderCount = useRef(1);

  useEffect(() => {
    renderCount.current += 1;
  });

  return (
    <>
      <p>Button clicked: {count} times</p>
      <p>Component rendered: {renderCount.current} times</p>
      <Button onClick={() => setCount(count + 1)}>Click me</Button>
    </>
  );
}
