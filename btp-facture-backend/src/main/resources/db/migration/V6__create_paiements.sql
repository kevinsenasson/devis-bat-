-- =============================================================================
-- V6 : Paiements
-- =============================================================================

-- ─── Paiements ────────────────────────────────────────────────────────────────
CREATE TABLE paiements (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    facture_id              BIGINT          NOT NULL REFERENCES factures(id) ON DELETE RESTRICT,
    date_paiement           DATE            NOT NULL,
    montant                 DECIMAL(15, 2)  NOT NULL,
    -- VIREMENT, CHEQUE, ESPECES, CARTE, AUTRE
    mode_paiement           VARCHAR(30)     NOT NULL DEFAULT 'VIREMENT',
    reference               VARCHAR(100),
    notes                   TEXT,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_paiements_tenant_id      ON paiements(tenant_id);
CREATE INDEX idx_paiements_facture_id     ON paiements(facture_id);
CREATE INDEX idx_paiements_date           ON paiements(tenant_id, date_paiement);
