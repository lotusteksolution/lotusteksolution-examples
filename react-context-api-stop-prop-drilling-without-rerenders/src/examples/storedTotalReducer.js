// Buggy on purpose: the total is stored next to the items it comes from.
export function storedTotalReducer(state, action) {
  switch (action.type) {
    case 'added':
      return {
        items: [...state.items, action.product],
        totalCents: state.totalCents + action.product.priceCents,
      };
    case 'removed': {
      const removed = state.items.find((item) => item.id === action.id);
      return {
        items: state.items.filter((item) => item.id !== action.id),
        totalCents: state.totalCents - (removed?.priceCents ?? 0),
      };
    }
    default:
      return state;
  }
}
