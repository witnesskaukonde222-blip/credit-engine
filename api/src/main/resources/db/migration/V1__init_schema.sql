-- V1__init_schema.sql

CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE tenant (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name                VARCHAR(128) NOT NULL,
    institution_type    VARCHAR(16) NOT NULL,
    rbz_license_number  VARCHAR(64) UNIQUE,
    interest_rate_cap   NUMERIC(6,4) NOT NULL DEFAULT 0.0850,
    max_loan_usd        NUMERIC(18,4) NOT NULL DEFAULT 10000,
    branding            JSONB,
    status              VARCHAR(16) NOT NULL DEFAULT 'ONBOARDING',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE customer (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID NOT NULL REFERENCES tenant(id),
    national_id_hash    VARCHAR(64) NOT NULL,
    date_of_birth       DATE NOT NULL,
    gender              VARCHAR(1) CHECK (gender IN ('M','F','X')),
    region              VARCHAR(64),
    kyc_status          VARCHAR(16) NOT NULL DEFAULT 'PENDING',
    kyc_verified_at     TIMESTAMPTZ,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    version             BIGINT NOT NULL DEFAULT 0,
    UNIQUE (tenant_id, national_id_hash)
);

CREATE TABLE mobile_wallet (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID NOT NULL REFERENCES tenant(id),
    customer_id         UUID NOT NULL REFERENCES customer(id),
    provider            VARCHAR(16) NOT NULL,
    msisdn_hash         VARCHAR(64) NOT NULL,
    account_open_date   DATE,
    status              VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    UNIQUE (provider, msisdn_hash)
);

CREATE TABLE transaction_record (
    id                          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id                   UUID NOT NULL REFERENCES tenant(id),
    wallet_id                   UUID NOT NULL REFERENCES mobile_wallet(id),
    external_id                 VARCHAR(128) NOT NULL,
    posted_at                   TIMESTAMPTZ NOT NULL,
    direction                   VARCHAR(3) NOT NULL CHECK (direction IN ('IN','OUT')),
    amount                      NUMERIC(18,4) NOT NULL CHECK (amount > 0),
    currency                    VARCHAR(3) NOT NULL,
    counterparty_msisdn_hash    VARCHAR(64),
    counterparty_name           VARCHAR(128),
    category                    VARCHAR(32) NOT NULL,
    raw_payload                 JSONB,
    ingested_at                 TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (wallet_id, external_id)
);

CREATE INDEX tx_wallet_posted_idx ON transaction_record (wallet_id, posted_at DESC);
CREATE INDEX tx_posted_idx        ON transaction_record (posted_at);
CREATE INDEX tx_tenant_idx        ON transaction_record (tenant_id);

CREATE TABLE utility_bill (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID NOT NULL REFERENCES tenant(id),
    customer_id         UUID NOT NULL REFERENCES customer(id),
    provider            VARCHAR(32) NOT NULL,
    account_ref_hash    VARCHAR(64) NOT NULL,
    billed_at           DATE NOT NULL,
    due_at              DATE NOT NULL,
    paid_at             DATE,
    amount              NUMERIC(18,4) NOT NULL,
    status              VARCHAR(16) NOT NULL
);

CREATE TABLE customer_features (
    customer_id         UUID NOT NULL REFERENCES customer(id),
    as_of_date          DATE NOT NULL,
    features            JSONB NOT NULL,
    computed_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (customer_id, as_of_date)
);

CREATE TABLE loan (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id           UUID NOT NULL REFERENCES tenant(id),
    customer_id         UUID NOT NULL REFERENCES customer(id),
    principal           NUMERIC(18,4) NOT NULL,
    interest_rate       NUMERIC(6,4) NOT NULL,
    term_days           INTEGER NOT NULL,
    currency            VARCHAR(3) NOT NULL,
    status              VARCHAR(16) NOT NULL,
    disbursement_rail   VARCHAR(16) NOT NULL DEFAULT 'WALLET',
    disbursed_at        TIMESTAMPTZ,
    due_at              TIMESTAMPTZ,
    disbursement_ref    VARCHAR(128),
    decision_id         UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    version             BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX loan_tenant_idx   ON loan (tenant_id);
CREATE INDEX loan_customer_idx ON loan (customer_id);
CREATE INDEX loan_status_idx   ON loan (status);

CREATE TABLE decision (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    tenant_id       UUID NOT NULL REFERENCES tenant(id),
    loan_id         UUID REFERENCES loan(id),
    score           INTEGER NOT NULL CHECK (score BETWEEN 0 AND 1000),
    pd              NUMERIC(6,4) NOT NULL,
    rules_fired     JSONB NOT NULL,
    model_version   VARCHAR(32) NOT NULL,
    features        JSONB NOT NULL,
    decision        VARCHAR(16) NOT NULL,
    decided_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    decided_by      VARCHAR(64) NOT NULL,
    reason_codes    TEXT[] NOT NULL
);

CREATE TABLE model_version (
    id              VARCHAR(32) PRIMARY KEY,
    tenant_id       UUID REFERENCES tenant(id),
    trained_at      TIMESTAMPTZ NOT NULL,
    auc             NUMERIC(5,4),
    ks_statistic    NUMERIC(5,4),
    gini            NUMERIC(5,4),
    psi             NUMERIC(5,4),
    status          VARCHAR(16) NOT NULL DEFAULT 'ARCHIVED',
    weights_uri     VARCHAR(256) NOT NULL
);

CREATE TABLE audit_event (
    id          BIGSERIAL PRIMARY KEY,
    tenant_id   UUID REFERENCES tenant(id),
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    actor       VARCHAR(64) NOT NULL,
    entity_type VARCHAR(64) NOT NULL,
    entity_id   UUID NOT NULL,
    action      VARCHAR(64) NOT NULL,
    payload     JSONB NOT NULL,
    prev_hash   VARCHAR(64) NOT NULL,
    hash        VARCHAR(64) NOT NULL
);

CREATE INDEX audit_entity_idx ON audit_event (entity_type, entity_id);

-- Default tenant — always present so the API works immediately after first boot
INSERT INTO tenant (id, name, institution_type, rbz_license_number, interest_rate_cap, max_loan_usd, status)
VALUES ('00000000-0000-0000-0000-000000000001', 'Demo Bank', 'BANK', 'RBZ-DEMO-0001', 0.0850, 10000, 'Active');
