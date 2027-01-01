import { getStock } from "@/lib/products";

export default async function LiveStock({ productId }: { productId: number }) {
  const left = await getStock(productId);
  return <span className="badge text-bg-success">{`${left} in stock`}</span>;
}
