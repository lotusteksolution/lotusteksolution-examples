// The order of the tabs decides the slide direction.
export const ROUTES = ['/', '/products', '/about'];

export function getNavigationType(from, to) {
  const fromIndex = ROUTES.indexOf(from);
  const toIndex = ROUTES.indexOf(to);
  if (fromIndex === -1 || toIndex === -1 || fromIndex === toIndex) {
    return 'nav-replace';
  }
  return toIndex > fromIndex ? 'nav-forward' : 'nav-back';
}
