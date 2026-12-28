import { useEffect, useState } from "react";

export default function OrderStatus() {
  const [checks, setChecks] = useState(0);

  useEffect(() => {
    // In a real app, call your order API here.
    const id = setInterval(() => setChecks((c) => c + 1), 3000);
    return () => clearInterval(id);
  }, []);

  return <p>Status checked {checks} times</p>;
}
