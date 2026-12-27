import { describe, expect, it } from "vitest";
import request from "supertest";
import { createApp } from "../src/app";

const app = createApp({ port: 0, apiKey: "test-key" });

describe("products API", () => {
  it("answers the health check without a key", async () => {
    const res = await request(app).get("/health");
    expect(res.status).toBe(200);
    expect(res.body).toEqual({ status: "ok" });
  });

  it("rejects requests without the api key", async () => {
    const res = await request(app).get("/products");
    expect(res.status).toBe(401);
  });

  it("serves the catalog bundled from the JSON import", async () => {
    const res = await request(app).get("/products").set("x-api-key", "test-key");
    expect(res.status).toBe(200);
    expect(res.body).toHaveLength(3);
    expect(res.body[0]).toEqual({ id: "p-100", name: "USB-C cable", priceCents: 1299 });
  });

  it("returns 404 for an unknown product", async () => {
    const res = await request(app).get("/products/nope").set("x-api-key", "test-key");
    expect(res.status).toBe(404);
    expect(res.body.error).toBe("product nope not found");
  });
});
