import 'server-only'
import { totalSales } from '../db.ts'

export async function SalesReport() {
  return <p className="alert alert-info">Total sales: ${await totalSales()}</p>
}
