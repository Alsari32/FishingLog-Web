interface Props {
  label: string
  value: string | number
}

export default function StatCard({ label, value }: Props) {
  return (
    <div className="card stat-card">
      <span className="muted">{label}</span>
      <strong>{value}</strong>
    </div>
  )
}
