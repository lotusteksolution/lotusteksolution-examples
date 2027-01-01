export async function fetchProductPage(productId, { signal } = {}) {
  const response = await fetch(`/bff/products/${encodeURIComponent(productId)}`, {
    signal,
    headers: { Accept: 'application/json' },
  });

  if (!response.ok) {
    const error = new Error(`Failed to load product ${productId} (HTTP ${response.status})`);
    error.status = response.status;
    throw error;
  }

  return response.json();
}
