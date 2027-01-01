import { useContext } from 'react';
import { LocaleContext } from './LocaleContext.js';

export default function Price({ cents }) {
  const locale = useContext(LocaleContext);
  const format = new Intl.NumberFormat(locale, {
    style: 'currency',
    currency: 'USD',
  });
  return <span>{format.format(cents / 100)}</span>;
}
