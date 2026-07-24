CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE artikel (
    id                    UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title                 VARCHAR(500),
    description           TEXT,
    category              VARCHAR(255),
    brand                 VARCHAR(255),
    color                 VARCHAR(255),
    material              VARCHAR(255),
    size                  VARCHAR(100),
    dimensions            VARCHAR(255),
    condition             VARCHAR(50) CHECK (condition IN ('NEW', 'LIKE_NEW', 'GOOD', 'FAIR', 'POOR')),
    price                 NUMERIC(10, 2),
    price_suggestion_min  NUMERIC(10, 2),
    price_suggestion_max  NUMERIC(10, 2),
    status                VARCHAR(20) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ACTIVE', 'SOLD')),
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_artikel_status ON artikel (status);

CREATE TABLE artikel_bild (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    artikel_id    UUID NOT NULL REFERENCES artikel (id) ON DELETE CASCADE,
    original_url  VARCHAR(1000) NOT NULL,
    processed_url VARCHAR(1000),
    is_primary    BOOLEAN NOT NULL DEFAULT false
);

CREATE INDEX idx_artikel_bild_artikel_id ON artikel_bild (artikel_id);

CREATE TABLE plattform_listing (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    artikel_id  UUID NOT NULL REFERENCES artikel (id) ON DELETE CASCADE,
    plattform   VARCHAR(30) NOT NULL CHECK (plattform IN ('EBAY', 'VESTIAIRE_COLLECTIVE', 'VINTED', 'DEPOP', 'KLEINANZEIGEN')),
    external_id VARCHAR(255),
    status      VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACTIVE', 'SOLD', 'ERROR', 'DELETED')),
    listed_at   TIMESTAMPTZ,
    url         VARCHAR(1000),
    last_error  VARCHAR(2000)
);

CREATE INDEX idx_plattform_listing_artikel_id ON plattform_listing (artikel_id);
CREATE INDEX idx_plattform_listing_status ON plattform_listing (status);
CREATE INDEX idx_plattform_listing_plattform ON plattform_listing (plattform);

CREATE TABLE plattform_credential (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    plattform              VARCHAR(30) NOT NULL UNIQUE CHECK (plattform IN ('EBAY', 'VESTIAIRE_COLLECTIVE', 'VINTED', 'DEPOP', 'KLEINANZEIGEN')),
    encrypted_credentials  TEXT,
    updated_at             TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE delist_log_entry (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    artikel_id  UUID NOT NULL REFERENCES artikel (id) ON DELETE CASCADE,
    plattform   VARCHAR(30) NOT NULL,
    listing_id  UUID,
    occurred_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    result      VARCHAR(20) NOT NULL CHECK (result IN ('SUCCESS', 'ERROR')),
    message     VARCHAR(2000)
);

CREATE INDEX idx_delist_log_artikel_id ON delist_log_entry (artikel_id);
