-- =============================================================================
-- V3 : Catalogue Articles
-- =============================================================================

-- ─── Articles (catalogue de l'entreprise BTP) ─────────────────────────────────
CREATE TABLE articles (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    reference               VARCHAR(50),
    designation             VARCHAR(255)    NOT NULL,
    description             TEXT,
    -- Unité : U (unité), M2 (m²), ML (mètre linéaire), H (heure), FORFAIT, etc.
    unite                   VARCHAR(20)     NOT NULL DEFAULT 'U',
    prix_unitaire_ht        DECIMAL(15, 4)  NOT NULL,
    -- Taux TVA BTP France : 5.5 / 10 / 20
    taux_tva                DECIMAL(5, 2)   NOT NULL DEFAULT 20.00,
    categorie               VARCHAR(100),
    actif                   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_articles_tenant_id       ON articles(tenant_id);
CREATE INDEX idx_articles_designation     ON articles(tenant_id, designation);
CREATE INDEX idx_articles_actif           ON articles(tenant_id, actif);
