import { Suspense, use, useState, useTransition } from 'react';
import Button from 'react-bootstrap/Button';
import { getReview } from './reviews.js';

function Review({ productId }) {
  return <p className="mb-0">{use(getReview(productId))}</p>;
}

export default function ReviewPanel() {
  const [productId, setProductId] = useState(1);
  const [isPending, startTransition] = useTransition();

  function showNext() {
    startTransition(() => {
      setProductId((id) => id + 1);
    });
  }

  return (
    <>
      <Suspense fallback={<p className="mb-0">Loading review...</p>}>
        <div style={{ opacity: isPending ? 0.5 : 1 }}>
          <Review productId={productId} />
        </div>
      </Suspense>
      <Button className="mt-3" size="sm" onClick={showNext} disabled={isPending}>
        {isPending ? 'Loading...' : 'Next review'}
      </Button>
    </>
  );
}
