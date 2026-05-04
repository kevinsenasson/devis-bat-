type MetricCardProps = {
  label: string
  value: string
  tone?: 'warm' | 'cool' | 'neutral'
}

const toneStyles = {
  warm: 'linear-gradient(135deg, rgba(212,109,47,0.18), rgba(212,109,47,0.03))',
  cool: 'linear-gradient(135deg, rgba(31,95,115,0.18), rgba(31,95,115,0.03))',
  neutral: 'linear-gradient(135deg, rgba(20,34,43,0.08), rgba(20,34,43,0.02))',
}

export function MetricCard({ label, value, tone = 'neutral' }: MetricCardProps) {
  return (
    <div className="rounded-4 border p-4" style={{ background: toneStyles[tone] }}>
      <div className="small text-uppercase fw-bold text-soft mb-2">{label}</div>
      <div className="display-6 fw-bold">{value}</div>
    </div>
  )
}