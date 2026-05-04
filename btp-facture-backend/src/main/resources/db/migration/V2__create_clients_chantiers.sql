-- =============================================================================
-- V2 : Clients et Chantiers
-- =============================================================================

-- ─── Clients (clients des entreprises BTP) ────────────────────────────────────
CREATE TABLE clients (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    type_client             VARCHAR(20)     NOT NULL DEFAULT 'PARTICULIER', -- PARTICULIER, PROFESSIONNEL
    -- Particulier
    prenom                  VARCHAR(100),
    nom                     VARCHAR(100),
    -- Professionnel
    raison_sociale          VARCHAR(200),
    siret                   VARCHAR(14),
    -- Commun
    adresse                 VARCHAR(255),
    ville                   VARCHAR(100),
    code_postal             VARCHAR(10),
    telephone               VARCHAR(20),
    email                   VARCHAR(255),
    notes                   TEXT,
    actif                   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── Chantiers ────────────────────────────────────────────────────────────────
CREATE TABLE chantiers (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    client_id               BIGINT          NOT NULL REFERENCES clients(id),
    reference               VARCHAR(50),
    libelle                 VARCHAR(255)    NOT NULL,
    -- Adresse du chantier (peut différer de l'adresse de facturation)
    adresse_chantier        VARCHAR(255),
    ville_chantier          VARCHAR(100),
    code_postal_chantier    VARCHAR(10),
    date_debut              DATE,
    date_fin_prevue         DATE,
    date_fin_reelle         DATE,
    statut                  VARCHAR(50)     NOT NULL DEFAULT 'EN_PREPARATION',
    -- EN_PREPARATION, EN_COURS, TERMINE, ANNULE
    notes                   TEXT,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_clients_tenant_id        ON clients(tenant_id);
CREATE INDEX idx_chantiers_tenant_id      ON chantiers(tenant_id);
CREATE INDEX idx_chantiers_client_id      ON chantiers(client_id);
CREATE INDEX idx_chantiers_statut         ON chantiers(statut);
