import { useRef, useState } from 'react';
import { Button } from 'react-bootstrap';

export function StaleCounter() {
  const likes = useRef(0);
  const [open, setOpen] = useState(false);

  return (
    <>
      <p>Likes: {likes.current}</p>
      <Button onClick={() => { likes.current += 1; }}>Like</Button>{' '}
      <Button variant="secondary" onClick={() => setOpen(!open)}>
        {open ? 'Hide' : 'Show'} details
      </Button>
      {open && <p className="mt-3">Some details.</p>}
    </>
  );
}
