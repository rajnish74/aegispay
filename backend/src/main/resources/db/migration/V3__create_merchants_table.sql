CREATE TABLE merchants (
                           id UUID PRIMARY KEY,
                           user_id UUID NOT NULL UNIQUE REFERENCES users(id),
                           business_name VARCHAR(200) NOT NULL,
                           business_type VARCHAR(50) NOT NULL,
                           pan_number VARCHAR(20),
                           gstin VARCHAR(20),
                           kyc_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
                           is_live_mode BOOLEAN NOT NULL DEFAULT FALSE,
                           api_key_public VARCHAR(100) NOT NULL UNIQUE,
                           api_key_secret_hash VARCHAR(64) NOT NULL,
                           webhook_url VARCHAR(500),
                           webhook_secret VARCHAR(100),
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_merchants_api_key_secret_hash ON merchants(api_key_secret_hash);