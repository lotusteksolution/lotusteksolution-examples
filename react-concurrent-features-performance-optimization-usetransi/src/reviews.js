const cache = new Map();

function fetchReview(productId) {
  // Replace with fetch(`/api/products/${productId}/review`) in a real app.
  return new Promise((resolve) => {
    setTimeout(() => resolve(`Review for product ${productId}: works as described.`), 600);
  });
}

// use() needs the same promise on every render, so keep one per product.
export function getReview(productId) {
  if (!cache.has(productId)) cache.set(productId, fetchReview(productId));
  return cache.get(productId);
}
