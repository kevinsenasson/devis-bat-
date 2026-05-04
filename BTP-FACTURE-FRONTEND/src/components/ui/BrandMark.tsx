export function BrandMark() {
  return (
    <div className="d-inline-flex align-items-center gap-3">
      <div
        className="d-inline-flex align-items-center justify-content-center rounded-circle"
        style={{
          width: 48,
          height: 48,
          background: 'linear-gradient(135deg, #d46d2f 0%, #1f5f73 100%)',
          color: '#fff',
          fontWeight: 800,
        }}
      >
        BF
      </div>
      <div>
        <div className="fw-bold">BTP Facture</div>
        <div className="small text-soft">Devis, factures et pilotage terrain</div>
      </div>
    </div>
  )
}