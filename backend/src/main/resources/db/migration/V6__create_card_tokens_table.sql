CREATE TABLE card_tokens (
                             id UUID PRIMARY KEY,
                             merchant_id UUID NOT NULL REFERENCES merchants(id),
                             token VARCHAR(64) NOT NULL UNIQUE,
                             encrypted_pan TEXT NOT NULL,
                             card_last4 VARCHAR(4) NOT NULL,
                             card_network VARCHAR(20) NOT NULL,
                             expiry_month INT NOT NULL CHECK (expiry_month BETWEEN 1 AND 12),
                             expiry_year INT NOT NULL CHECK (expiry_year >= 2025),
                             cardholder_name VARCHAR(100) NOT NULL,
                             created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_card_tokens_merchant_id ON card_tokens(merchant_id);