import type { ReactNode } from 'react'

type PageIntroProps = {
  kicker: string
  title: string
  description: string
  actions?: ReactNode
}

export function PageIntro({ kicker, title, description, actions }: PageIntroProps) {
  return (
    <div className="d-flex justify-content-between align-items-start gap-3 flex-wrap mb-4">
      <div>
        <div className="section-kicker mb-2">{kicker}</div>
        <h2 className="h2 fw-bold mb-2">{title}</h2>
        <p className="text-soft mb-0">{description}</p>
      </div>
      {actions ? <div className="d-flex gap-2 flex-wrap">{actions}</div> : null}
    </div>
  )
}