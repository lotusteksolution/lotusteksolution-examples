import { useEffect } from 'react';

export default function EffectOrder({ step, log }) {
  useEffect(() => {
    log(`setup A${step}`);
    return () => log(`cleanup A${step}`);
  }, [step, log]);

  useEffect(() => {
    log(`setup B${step}`);
    return () => log(`cleanup B${step}`);
  }, [step, log]);

  return null;
}
