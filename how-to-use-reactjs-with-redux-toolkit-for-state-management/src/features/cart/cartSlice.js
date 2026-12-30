import { createSlice } from '@reduxjs/toolkit';

const cartSlice = createSlice({
  name: 'cart',
  // Product id -> quantity, for example { keyboard: 2, mouse: 1 }
  initialState: { quantities: {} },
  reducers: {
    itemAdded: (state, action) => {
      const id = action.payload;
      state.quantities[id] = (state.quantities[id] ?? 0) + 1;
    },
    itemRemoved: (state, action) => {
      const id = action.payload;
      if (state.quantities[id] > 1) {
        state.quantities[id] -= 1;
      } else {
        delete state.quantities[id];
      }
    },
    cartCleared: (state) => {
      state.quantities = {};
    },
  },
  selectors: {
    selectQuantities: (cart) => cart.quantities,
    selectQuantity: (cart, id) => cart.quantities[id] ?? 0,
    selectCartCount: (cart) =>
      Object.values(cart.quantities).reduce((sum, n) => sum + n, 0),
  },
});

export const { itemAdded, itemRemoved, cartCleared } = cartSlice.actions;
export const { selectQuantities, selectQuantity, selectCartCount } =
  cartSlice.selectors;
export default cartSlice.reducer;
