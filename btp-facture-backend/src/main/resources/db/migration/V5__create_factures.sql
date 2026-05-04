-- =============================================================================
-- V5 : Factures et Lignes de Factures
-- =============================================================================

-- ─── Factures ─────────────────────────────────────────────────────────────────
CREATE TABLE factures (
    id                              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id                       BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    devis_id                        BIGINT          REFERENCES devis(id),   -- NULL si facture sans devis
    chantier_id                     BIGINT          REFERENCES chantiers(id),
    -- FAC-2026-0001
    numero                          VARCHAR(30)     NOT NULL,
    -- CLASSIQUE, ACOMPTE, SITUATION, SOLDE, AVOIR
    type_facture                    VARCHAR(30)     NOT NULL DEFAULT 'CLASSIQUE',
    -- Pour les acomptes et factures de situation : pourcentage du devis total
    pourcentage_acompte             DECIMAL(5, 2),
    date_emission                   DATE            NOT NULL,
    date_echeance                   DATE,
    -- BROUILLON, EMISE, PARTIELLEMENT_PAYEE, PAYEE, EN_RETARD, ANNULEE
    statut                          VARCHAR(30)     NOT NULL DEFAULT 'BROUILLON',
    notes                           TEXT,
    conditions_paiement             TEXT,
    total_ht                        DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    total_tva                       DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    total_ttc                       DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    montant_deja_regle              DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    solde_restant                   DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    pdf_url                         VARCHAR(500),
    yousign_signature_request_id    VARCHAR(255),
    created_at                      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at                      TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_factures_numero UNIQUE (tenant_id, numero)
);

-- ─── Lignes de Factures ───────────────────────────────────────────────────────
CREATE TABLE facture_lignes (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    facture_id              BIGINT          NOT NULL REFERENCES factures(id) ON DELETE CASCADE,
    lot                     VARCHAR(100),
    ordre                   INT             NOT NULL DEFAULT 0,
    designation             VARCHAR(255)    NOT NULL,
    description             TEXT,
    unite                   VARCHAR(20)     DEFAULT 'U',
    quantite                DECIMAL(15, 3)  NOT NULL,
    prix_unitaire_ht        DECIMAL(15, 4)  NOT NULL,
    taux_tva                DECIMAL(5, 2)   NOT NULL DEFAULT 20.00,
    remise_ligne_pourcent   DECIMAL(5, 2)   NOT NULL DEFAULT 0.00,
    montant_ht              DECIMAL(15, 2)  NOT NULL,
    montant_tva             DECIMAL(15, 2)  NOT NULL,
    montant_ttc             DECIMAL(15, 2)  NOT NULL
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_factures_tenant_id           ON factures(tenant_id);
CREATE INDEX idx_factures_devis_id            ON factures(devis_id);
CREATE INDEX idx_factures_chantier_id         ON factures(chantier_id);
CREATE INDEX idx_factures_statut              ON factures(tenant_id, statut);
CREATE INDEX idx_factures_date_emission       ON factures(tenant_id, date_emission);
CREATE INDEX idx_factures_date_echeance       ON factures(tenant_id, date_echeance);
CREATE INDEX idx_facture_lignes_facture_id    ON facture_lignes(facture_id);
