import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';

export const fetchProducts = createAsyncThunk(
  'products/fetch',
  async (_, { signal }) => {
    const response = await fetch('/products.json', { signal });
    // fetch() does not throw on a 404 or 500, so check it yourself.
    if (!response.ok) {
      throw new Error(`Could not load products (HTTP ${response.status})`);
    }
    return response.json();
  },
  {
    // Skip the request if one is already running or has finished.
    condition: (_, { getState }) => {
      const { status } = getState().products;
      return status === 'idle' || status === 'failed';
    },
  },
);

const productsSlice = createSlice({
  name: 'products',
  initialState: { list: [], status: 'idle', error: null },
  reducers: {},
  extraReducers: (builder) => {
    builder
      .addCase(fetchProducts.pending, (state) => {
        state.status = 'loading';
        state.error = null;
      })
      .addCase(fetchProducts.fulfilled, (state, action) => {
        state.status = 'succeeded';
        state.list = action.payload;
      })
      .addCase(fetchProducts.rejected, (state, action) => {
        state.status = 'failed';
        state.error = action.error.message;
      });
  },
  selectors: {
    selectProducts: (products) => products.list,
    selectProductsStatus: (products) => products.status,
    selectProductsError: (products) => products.error,
  },
});

export const { selectProducts, selectProductsStatus, selectProductsError } =
  productsSlice.selectors;
export default productsSlice.reducer;
