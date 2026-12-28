import { useLayoutEffect, useRef } from "react";

export default function KitchenVideo({ src }: { src: string }) {
  const ref = useRef<HTMLVideoElement>(null);

  useLayoutEffect(() => {
    const video = ref.current;
    return () => video?.pause();
  }, []);

  return <video ref={ref} src={src} controls playsInline width={480} />;
}
