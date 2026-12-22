import {
  addTransitionType,
  createContext,
  startTransition,
  use,
  useEffect,
  useRef,
  useState,
} from 'react';
import { getNavigationType } from './routes.js';

const RouterContext = createContext(null);

export function Router({ children }) {
  const [path, setPath] = useState(() => window.location.pathname);
  const pathRef = useRef(path);

  function go(to) {
    const type = getNavigationType(pathRef.current, to);
    pathRef.current = to;
    startTransition(() => {
      addTransitionType(type);
      setPath(to);
    });
  }

  function navigate(to) {
    if (to === pathRef.current) return;
    window.history.pushState(null, '', to);
    go(to);
  }

  useEffect(() => {
    function onPopState() {
      go(window.location.pathname);
    }
    window.addEventListener('popstate', onPopState);
    return () => window.removeEventListener('popstate', onPopState);
  }, []);

  return <RouterContext value={{ path, navigate }}>{children}</RouterContext>;
}

export function useRouter() {
  return use(RouterContext);
}

export function Link({ to, children }) {
  const { path, navigate } = useRouter();
  return (
    <a
      href={to}
      aria-current={path === to ? 'page' : undefined}
      onClick={(event) => {
        event.preventDefault();
        navigate(to);
      }}
    >
      {children}
    </a>
  );
}
