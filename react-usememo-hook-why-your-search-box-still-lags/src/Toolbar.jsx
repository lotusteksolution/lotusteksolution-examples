import { CATEGORIES } from './products.js';

export default function Toolbar({ search, onSearch, category, onCategory, cartCount }) {
  return (
    <div>
      <input
        type="search"
        aria-label="Search"
        value={search}
        onChange={(e) => onSearch(e.target.value)}
      />
      <select
        aria-label="Category"
        value={category}
        onChange={(e) => onCategory(e.target.value)}
      >
        <option>All</option>
        {CATEGORIES.map((c) => (
          <option key={c}>{c}</option>
        ))}
      </select>
      <span>Cart: {cartCount}</span>
    </div>
  );
}
