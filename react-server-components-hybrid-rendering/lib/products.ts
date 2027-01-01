import "server-only";
import { cacheLife } from "next/cache";
import { connection } from "next/server";

export type Product = {
  id: number;
  name: string;
  price: number;
  supplierCost: number; // private: must never reach the browser
  guide: string; // Markdown written by the shop team
};

// Stand-ins for two database tables.
const products: Product[] = [
  {
    id: 1,
    name: "Mechanical keyboard",
    price: 89,
    supplierCost: 41.37,
    guide: "### Setup\n\n1. Plug in the **USB-C** cable\n2. Press `Fn + 1` to pair",
  },
  {
    id: 2,
    name: "Laptop stand",
    price: 45,
    supplierCost: 17.82,
    guide: "### Setup\n\n- Unfold both legs\n- Keep the load under **8 kg**",
  },
];
const stock = new Map([[1, 12], [2, 3]]);

// Same for every visitor, so cache it and put it in the static shell.
export async function getProducts() {
  "use cache";
  cacheLife("hours");
  return products;
}

// Must be fresh, so wait for a real request before reading it.
export async function getStock(productId: number) {
  await connection();
  await new Promise((resolve) => setTimeout(resolve, 300)); // a slow query
  return stock.get(productId) ?? 0;
}
