import { useEffect, useRef, useState } from 'react';
import { Button } from 'react-bootstrap';

export function Stopwatch() {
  const [elapsedMs, setElapsedMs] = useState(0);
  const intervalRef = useRef(null);

  function start() {
    if (intervalRef.current !== null) return; // already running
    const startedAt = Date.now() - elapsedMs;
    intervalRef.current = setInterval(() => {
      setElapsedMs(Date.now() - startedAt);
    }, 100);
  }

  function stop() {
    clearInterval(intervalRef.current);
    intervalRef.current = null;
  }

  useEffect(() => stop, []); // stop the timer when the component goes away

  return (
    <>
      <p className="display-6">{(elapsedMs / 1000).toFixed(1)} s</p>
      <Button onClick={start}>Start</Button>{' '}
      <Button variant="secondary" onClick={stop}>Stop</Button>
    </>
  );
}
