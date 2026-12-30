import Card from 'react-bootstrap/Card'
import Col from 'react-bootstrap/Col'
import Row from 'react-bootstrap/Row'
import {
  Area,
  AreaChart,
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts'
import type { Order } from '../api/orders'
import { formatWholeMoney } from '../lib/format'
import { revenueByCategory, revenueByMonth } from '../lib/stats'

const line = 'var(--bs-border-color)'
const color = 'var(--bs-primary)'
const tick = { fill: 'var(--bs-secondary-color)', fontSize: 12 }
const tooltip = { background: 'var(--bs-body-bg)', border: `1px solid ${line}`, borderRadius: 8 }
const showMoney = (value: unknown) => formatWholeMoney(Number(value))

export function Charts({ orders }: { orders: Order[] }) {
  return (
    <Row className="g-3">
      <Col lg={7}>
        <Card body className="h-100">
          <h2 className="h6 mb-3">Revenue by month</h2>
          <ResponsiveContainer width="100%" height={260}>
            <AreaChart data={revenueByMonth(orders)}>
              <CartesianGrid vertical={false} stroke={line} />
              <XAxis dataKey="label" tick={tick} tickLine={false} stroke={line} />
              <YAxis tickFormatter={showMoney} tick={tick} tickLine={false} axisLine={false} width={64} />
              <Tooltip formatter={showMoney} contentStyle={tooltip} />
              <Area dataKey="revenueCents" name="Revenue" stroke={color} strokeWidth={2} fill={color} fillOpacity={0.15} />
            </AreaChart>
          </ResponsiveContainer>
        </Card>
      </Col>
      <Col lg={5}>
        <Card body className="h-100">
          <h2 className="h6 mb-3">Revenue by category</h2>
          <ResponsiveContainer width="100%" height={260}>
            <BarChart data={revenueByCategory(orders)} layout="vertical">
              <CartesianGrid horizontal={false} stroke={line} />
              <XAxis type="number" tickFormatter={showMoney} tick={tick} tickLine={false} axisLine={false} />
              <YAxis type="category" dataKey="label" tick={tick} tickLine={false} stroke={line} width={80} />
              <Tooltip formatter={showMoney} contentStyle={tooltip} cursor={{ fill: 'var(--bs-tertiary-bg)' }} />
              <Bar dataKey="revenueCents" name="Revenue" fill={color} barSize={24} radius={[0, 4, 4, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </Card>
      </Col>
    </Row>
  )
}
