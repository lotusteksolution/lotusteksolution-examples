import { Suspense } from "react";
import AddToCart from "@/components/AddToCart";
import BeforePanel from "@/components/BeforePanel";
import LiveStock from "@/components/LiveStock";
import { getProducts } from "@/lib/products";

// The same page with the two mistakes from the article. Do not copy this one.
export default async function BeforePage() {
  const products = await getProducts();

  return (
    <div className="row g-4">
      {products.map((product) => (
        <div className="col-md-6" key={product.id}>
          <div className="card shadow-sm h-100">
            <div className="card-body">
              <h2 className="card-title h5">{product.name}</h2>
              <p>
                ${product.price}{" "}
                <Suspense fallback={<span className="badge text-bg-light">Checking stock</span>}>
                  <LiveStock productId={product.id} />
                </Suspense>
              </p>
              <div className="mb-3">
                <AddToCart name={product.name} />
              </div>
              <BeforePanel product={product} />
            </div>
          </div>
        </div>
      ))}
    </div>
  );
}
