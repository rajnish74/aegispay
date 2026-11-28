CREATE TABLE payments (
                          id UUID PRIMARY KEY,
                          order_id UUID NOT NULL REFERENCES orders(id),
                          merchant_id UUID NOT NULL REFERENCES merchants(id),
                          amount BIGINT NOT NULL CHECK (amount > 0),
                          currency VARCHAR(3) NOT NULL DEFAULT 'INR',
                          method VARCHAR(30) NOT NULL,
                          status VARCHAR(30) NOT NULL DEFAULT 'INITIATED',
                          idempotency_key VARCHAR(128) NOT NULL,
                          provider_reference VARCHAR(100),
                          failure_reason VARCHAR(255),
                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT uq_payments_merchant_idempotency UNIQUE (merchant_id, idempotency_key)
);

CREATE INDEX idx_payments_order_id ON payments(order_id);
CREATE INDEX idx_payments_merchant_status ON payments(merchant_id, status);