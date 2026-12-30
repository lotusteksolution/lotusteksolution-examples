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
import { formatWholeMoney } from '../lib/format'
import type { ChartPoint } from '../lib/stats'

const tick = { fill: 'var(--color-muted)', fontSize: 12 }
const tooltipStyle = {
  background: 'var(--color-surface)',
  border: '1px solid var(--color-line)',
  borderRadius: 8,
  color: 'var(--color-ink)',
}
const tooltipText = { color: 'var(--color-ink)' }
const showMoney = (value: unknown) => formatWholeMoney(Number(value))

export function MonthChart({ data }: { data: ChartPoint[] }) {
  return (
    <ResponsiveContainer width="100%" height={260}>
      <AreaChart data={data}>
        <CartesianGrid vertical={false} stroke="var(--color-line)" />
        <XAxis dataKey="label" tick={tick} tickLine={false} stroke="var(--color-line)" />
        <YAxis tickFormatter={showMoney} tick={tick} tickLine={false} axisLine={false} width={64} />
        <Tooltip formatter={showMoney} contentStyle={tooltipStyle} itemStyle={tooltipText} />
        <Area
          dataKey="revenueCents"
          name="Revenue"
          stroke="var(--color-chart)"
          strokeWidth={2}
          fill="var(--color-chart)"
          fillOpacity={0.15}
        />
      </AreaChart>
    </ResponsiveContainer>
  )
}

export function CategoryChart({ data }: { data: ChartPoint[] }) {
  return (
    <ResponsiveContainer width="100%" height={260}>
      <BarChart data={data} layout="vertical">
        <CartesianGrid horizontal={false} stroke="var(--color-line)" />
        <XAxis type="number" tickFormatter={showMoney} tick={tick} tickLine={false} axisLine={false} />
        <YAxis type="category" dataKey="label" tick={tick} tickLine={false} stroke="var(--color-line)" width={80} />
        <Tooltip
          formatter={showMoney}
          contentStyle={tooltipStyle}
          itemStyle={tooltipText}
          cursor={{ fill: 'var(--color-page)' }}
        />
        <Bar dataKey="revenueCents" name="Revenue" fill="var(--color-chart)" barSize={24} radius={[0, 4, 4, 0]} />
      </BarChart>
    </ResponsiveContainer>
  )
}
