import express, { type Express } from "express";
import type { Config } from "./config";
// A static JSON import is bundled into the binary.
// readFileSync("./data/products.json") would not be.
import products from "./data/products.json";

export interface Product {
  id: string;
  name: string;
  priceCents: number;
}

const catalog: Product[] = products;

export function createApp(config: Config): Express {
  const app = express();

  app.get("/health", (_req, res) => {
    res.json({ status: "ok" });
  });

  app.use("/products", (req, res, next) => {
    if (req.get("x-api-key") !== config.apiKey) {
      res.status(401).json({ error: "invalid api key" });
      return;
    }
    next();
  });

  app.get("/products", (_req, res) => {
    res.json(catalog);
  });

  app.get("/products/:id", (req, res) => {
    const product = catalog.find((p) => p.id === req.params.id);
    if (!product) {
      res.status(404).json({ error: `product ${req.params.id} not found` });
      return;
    }
    res.json(product);
  });

  return app;
}
