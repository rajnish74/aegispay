CREATE TABLE refunds (
                         id UUID PRIMARY KEY,
                         payment_id UUID NOT NULL REFERENCES payments(id),
                         merchant_id UUID NOT NULL REFERENCES merchants(id),
                         amount BIGINT NOT NULL CHECK (amount > 0),
                         currency VARCHAR(3) NOT NULL DEFAULT 'INR',
                         status VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
                         reason VARCHAR(255),
                         idempotency_key VARCHAR(128) NOT NULL,
                         provider_reference VARCHAR(100),
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                         updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                         CONSTRAINT uq_refunds_merchant_idempotency UNIQUE (merchant_id, idempotency_key)
);

CREATE INDEX idx_refunds_payment_id ON refunds(payment_id);
CREATE INDEX idx_refunds_merchant_id ON refunds(merchant_id);