import { act, cleanup, fireEvent, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { StrictMode } from 'react';
import { afterEach, describe, expect, test, vi } from 'vitest';
import { App } from './App.jsx';
import { LikeCounter } from './LikeCounter.jsx';
import { PriceTag } from './PriceTag.jsx';
import { SearchForm } from './SearchForm.jsx';
import { Stopwatch } from './Stopwatch.jsx';
import { TrackList } from './TrackList.jsx';
import { RenderCounter } from './broken/RenderCounter.jsx';
import { StaleCounter } from './broken/StaleCounter.jsx';
import { usePreviousRef } from './broken/usePreviousRef.js';

const click = (name) => userEvent.click(screen.getByRole('button', { name }));

afterEach(() => {
  cleanup();
  vi.useRealTimers();
});

describe('the broken versions', () => {
  test('a ref on the screen stays stale until something else re-renders', async () => {
    render(<StaleCounter />);
    await click('Like');
    await click('Like');
    await click('Like');
    expect(screen.getByText('Likes: 0')).toBeTruthy();

    await click('Show details');
    expect(screen.getByText('Likes: 3')).toBeTruthy();
  });

  test('the render counter is right without Strict Mode, wrong with it', async () => {
    const { unmount } = render(<RenderCounter />);
    await click('Click me');
    expect(screen.getByText('Component rendered: 2 times')).toBeTruthy();
    unmount();

    render(<RenderCounter />, { wrapper: StrictMode });
    await click('Click me');
    expect(screen.getByText('Component rendered: 3 times')).toBeTruthy();
  });

  test('usePrevious with a ref forgets the old price on an unrelated render', async () => {
    render(<PriceTag usePrev={usePreviousRef} />);
    await click('Raise price');
    expect(screen.getByText('Before: 10')).toBeTruthy();

    await click('Add to cart');
    expect(screen.getByText('Before: 15')).toBeTruthy(); // wrong: 15 is the current price
  });
});

describe('the fixed versions', () => {
  test('a count kept in state shows up at once', async () => {
    render(<LikeCounter />, { wrapper: StrictMode });
    await click('Like');
    await click('Like');
    await click('Like');
    expect(screen.getByText('Likes: 3')).toBeTruthy();
  });

  test('usePrevious with state keeps the old price', async () => {
    render(<PriceTag />, { wrapper: StrictMode });
    await click('Raise price');
    await click('Add to cart');
    expect(screen.getByText('Now: 15')).toBeTruthy();
    expect(screen.getByText('Before: 10')).toBeTruthy();
  });

  test('Clear empties the field and focuses it through a ref prop', async () => {
    render(<SearchForm />, { wrapper: StrictMode });
    const input = screen.getByLabelText('Search');
    await userEvent.type(input, 'hooks');
    await click('Clear and focus');
    expect(input.value).toBe('');
    expect(document.activeElement).toBe(input);
  });

  test('pressing Start twice creates one interval, and unmount clears it', () => {
    vi.useFakeTimers();
    const { unmount } = render(<Stopwatch />, { wrapper: StrictMode });
    fireEvent.click(screen.getByText('Start'));
    fireEvent.click(screen.getByText('Start'));
    expect(vi.getTimerCount()).toBe(1);

    act(() => vi.advanceTimersByTime(1500));
    expect(screen.getByText('1.5 s')).toBeTruthy();

    unmount();
    expect(vi.getTimerCount()).toBe(0);
  });

  test('the list scrolls to the right node, also after a track is removed', async () => {
    const scrolled = [];
    Element.prototype.scrollIntoView = function () {
      scrolled.push(this.textContent);
    };
    const tracks = [{ id: 1, title: 'One' }, { id: 2, title: 'Two' }, { id: 3, title: 'Three' }];
    const { rerender } = render(<TrackList tracks={tracks} />, { wrapper: StrictMode });
    await click('Go to last track');
    rerender(<TrackList tracks={tracks.slice(0, 2)} />);
    await click('Go to last track');
    expect(scrolled).toEqual(['Three', 'Two']);
  });
});

test('the whole demo page renders', () => {
  render(<App />, { wrapper: StrictMode });
  expect(screen.getByText('React useRef examples')).toBeTruthy();
});
