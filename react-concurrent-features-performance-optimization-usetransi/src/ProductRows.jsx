import Table from 'react-bootstrap/Table';
import { simulateSlowRow } from './slowRow.js';

function ProductRow({ product }) {
  simulateSlowRow();
  return (
    <tr>
      <td>{product.name}</td>
      <td className="text-end">${product.price}</td>
    </tr>
  );
}

export default function ProductRows({ products }) {
  return (
    <Table striped hover size="sm">
      <caption>{products.length} products</caption>
      <tbody>
        {products.map((p) => (
          <ProductRow key={p.id} product={p} />
        ))}
      </tbody>
    </Table>
  );
}
