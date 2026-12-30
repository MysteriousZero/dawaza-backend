-- Pharmacy identity and optional storefront customization schema

CREATE TABLE pharmacies (
    id UUID NOT NULL PRIMARY KEY,
    slug VARCHAR(80) NOT NULL UNIQUE,
    display_name VARCHAR(120) NOT NULL,
    tagline VARCHAR(200) NOT NULL DEFAULT '',
    status VARCHAR(32) NOT NULL,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    license_number VARCHAR(80) NOT NULL,
    licensing_authority VARCHAR(120) NOT NULL,
    supervising_pharmacist VARCHAR(120) NOT NULL,
    address VARCHAR(255) NOT NULL,
    operating_hours VARCHAR(120) NOT NULL,
    owner_subject VARCHAR(128) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE storefront_configs (
    pharmacy_id UUID NOT NULL PRIMARY KEY REFERENCES pharmacies (id) ON DELETE CASCADE,
    logo_url VARCHAR(512),
    theme_preset VARCHAR(32) NOT NULL DEFAULT 'teal',
    accent_hex VARCHAR(7),
    nav_links JSONB NOT NULL DEFAULT '[]'::jsonb,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
