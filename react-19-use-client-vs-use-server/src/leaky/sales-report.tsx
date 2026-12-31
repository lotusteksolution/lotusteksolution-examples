'use server' // wrong: this does not mean "Server Component"

import { totalSales } from '../db.ts'

export async function SalesReport() {
  return <p className="alert alert-info">Total sales: ${await totalSales()}</p>
}
