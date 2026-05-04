import type { PropsWithChildren, ReactNode } from 'react'

type ResourcePanelProps = PropsWithChildren<{
  title: string
  subtitle?: string
  actions?: ReactNode
}>

export function ResourcePanel({ title, subtitle, actions, children }: ResourcePanelProps) {
  return (
    <section className="rounded-5 bg-white border p-4 h-100">
      <div className="d-flex justify-content-between align-items-start gap-3 flex-wrap mb-4">
        <div>
          <h3 className="h4 fw-bold mb-1">{title}</h3>
          {subtitle ? <p className="text-soft mb-0">{subtitle}</p> : null}
        </div>
        {actions}
      </div>
      {children}
    </section>
  )
}