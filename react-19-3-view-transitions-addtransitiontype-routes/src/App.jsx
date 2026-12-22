import { ViewTransition } from 'react';
import { Link, Router, useRouter } from './Router.jsx';
import { AboutPage, HomePage, ProductsPage } from './pages.jsx';

const PAGES = {
  '/': HomePage,
  '/products': ProductsPage,
  '/about': AboutPage,
};

function CurrentPage() {
  const { path } = useRouter();
  const Page = PAGES[path] ?? HomePage;

  return (
    <ViewTransition
      key={path}
      enter={{
        'nav-forward': 'slide-from-right',
        'nav-back': 'slide-from-left',
        default: 'none',
      }}
      exit={{
        'nav-forward': 'slide-to-left',
        'nav-back': 'slide-to-right',
        default: 'none',
      }}
      default="none"
    >
      <main className="page">
        <Page />
      </main>
    </ViewTransition>
  );
}

export default function App() {
  return (
    <Router>
      <nav>
        <Link to="/">Home</Link>
        <Link to="/products">Products</Link>
        <Link to="/about">About</Link>
      </nav>
      <CurrentPage />
    </Router>
  );
}
