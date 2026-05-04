-- =============================================================================
-- V1 : Tenants, Utilisateurs, Refresh Tokens, Compteurs de documents
-- =============================================================================

-- ─── Tenants (entreprises clientes du SaaS) ───────────────────────────────────
CREATE TABLE tenants (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom                     VARCHAR(200)    NOT NULL,
    siret                   VARCHAR(14),
    rcs                     VARCHAR(100),
    adresse                 VARCHAR(255),
    ville                   VARCHAR(100),
    code_postal             VARCHAR(10),
    telephone               VARCHAR(20),
    email                   VARCHAR(255),
    logo_url                VARCHAR(500),
    rib_iban                VARCHAR(34),
    rib_bic                 VARCHAR(11),
    mentions_legales        TEXT,
    assurance_decennale     VARCHAR(255),
    numero_rge              VARCHAR(100),
    numero_qualibat         VARCHAR(100),
    stripe_customer_id      VARCHAR(100),
    stripe_subscription_id  VARCHAR(100),
    plan_type               VARCHAR(50)     NOT NULL DEFAULT 'FREE',
    actif                   BOOLEAN         NOT NULL DEFAULT TRUE,
    setup_complete          BOOLEAN         NOT NULL DEFAULT FALSE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP       NOT NULL DEFAULT NOW()
);

-- ─── Utilisateurs ─────────────────────────────────────────────────────────────
CREATE TABLE users (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    email                   VARCHAR(255)    NOT NULL,
    password                VARCHAR(255),           -- NULL pour les comptes OAuth2
    prenom                  VARCHAR(100)    NOT NULL,
    nom                     VARCHAR(100)    NOT NULL,
    role                    VARCHAR(50)     NOT NULL DEFAULT 'ROLE_VIEWER',
    auth_provider           VARCHAR(20)     NOT NULL DEFAULT 'LOCAL',
    provider_id             VARCHAR(255),           -- ID Google
    actif                   BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_users_email UNIQUE (email)
);

-- ─── Refresh Tokens ───────────────────────────────────────────────────────────
CREATE TABLE refresh_tokens (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id                 BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token                   VARCHAR(512)    NOT NULL,
    expiry_date             TIMESTAMP       NOT NULL,
    used                    BOOLEAN         NOT NULL DEFAULT FALSE, -- rotation : invalide après usage
    created_at              TIMESTAMP       NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_refresh_tokens_token UNIQUE (token)
);

-- ─── Compteurs de numérotation documents ──────────────────────────────────────
-- Garantit des numéros séquentiels DEV-2026-0001 / FAC-2026-0001 par tenant
CREATE TABLE document_counters (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tenant_id               BIGINT          NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    type_document           VARCHAR(10)     NOT NULL, -- 'DEV' ou 'FAC'
    annee                   INT             NOT NULL,
    compteur                INT             NOT NULL DEFAULT 0,
    CONSTRAINT uq_document_counters UNIQUE (tenant_id, type_document, annee)
);

-- ─── Index ────────────────────────────────────────────────────────────────────
CREATE INDEX idx_users_tenant_id          ON users(tenant_id);
CREATE INDEX idx_users_email              ON users(email);
CREATE INDEX idx_refresh_tokens_user_id   ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token     ON refresh_tokens(token);
CREATE INDEX idx_doc_counters_tenant      ON document_counters(tenant_id, type_document, annee);
