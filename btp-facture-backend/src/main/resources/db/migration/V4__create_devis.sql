-- =============================================================================
-- V4 : Devis et Lignes de Devis
-- =============================================================================

-- ─── Devis ────────────────────────────────────────────────────────────────────
CREATE TABLE devis (
    id                              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id                       BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    chantier_id                     BIGINT          REFERENCES chantiers(id),
    -- DEV-2026-0001
    numero                          VARCHAR(30)     NOT NULL,
    objet                           VARCHAR(255),
    date_emission                   DATE            NOT NULL,
    date_validite                   DATE,
    -- BROUILLON, ENVOYE, ACCEPTE, REFUSE, EXPIRE
    statut                          VARCHAR(30)     NOT NULL DEFAULT 'BROUILLON',
    notes                           TEXT,
    conditions_paiement             TEXT,
    remise_globale_pourcent         DECIMAL(5, 2)   NOT NULL DEFAULT 0.00,
    total_ht                        DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    total_tva                       DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    total_ttc                       DECIMAL(15, 2)  NOT NULL DEFAULT 0.00,
    pdf_url                         VARCHAR(500),
    yousign_signature_request_id    VARCHAR(255),
    date_signature                  TIMESTAMP,
    created_at                      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at                      TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_devis_numero UNIQUE (tenant_id, numero)
);

-- ─── Lignes de Devis ──────────────────────────────────────────────────────────
CREATE TABLE devis_lignes (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    devis_id                BIGINT          NOT NULL REFERENCES devis(id) ON DELETE CASCADE,
    -- Lot / section (ex: "Lot 1 - Démolition")
    lot                     VARCHAR(100),
    -- Ordre d'affichage dans le devis
    ordre                   INT             NOT NULL DEFAULT 0,
    designation             VARCHAR(255)    NOT NULL,
    description             TEXT,
    unite                   VARCHAR(20)     DEFAULT 'U',
    quantite                DECIMAL(15, 3)  NOT NULL,
    prix_unitaire_ht        DECIMAL(15, 4)  NOT NULL,
    taux_tva                DECIMAL(5, 2)   NOT NULL DEFAULT 20.00,
    remise_ligne_pourcent   DECIMAL(5, 2)   NOT NULL DEFAULT 0.00,
    -- Montants calculés et stockés pour performance
    montant_ht              DECIMAL(15, 2)  NOT NULL,
    montant_tva             DECIMAL(15, 2)  NOT NULL,
    montant_ttc             DECIMAL(15, 2)  NOT NULL
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_devis_tenant_id          ON devis(tenant_id);
CREATE INDEX idx_devis_chantier_id        ON devis(chantier_id);
CREATE INDEX idx_devis_statut             ON devis(tenant_id, statut);
CREATE INDEX idx_devis_date_emission      ON devis(tenant_id, date_emission);
CREATE INDEX idx_devis_lignes_devis_id    ON devis_lignes(devis_id);
