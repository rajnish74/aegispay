CREATE TABLE orders (
                        id UUID PRIMARY KEY,
                        merchant_id UUID NOT NULL REFERENCES merchants(id),
                        amount BIGINT NOT NULL CHECK (amount > 0),
                        currency VARCHAR(3) NOT NULL DEFAULT 'INR',
                        receipt VARCHAR(100) NOT NULL,
                        status VARCHAR(30) NOT NULL DEFAULT 'CREATED',
                        notes TEXT,
                        created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_orders_merchant_id ON orders(merchant_id);
CREATE INDEX idx_orders_merchant_status ON orders(merchant_id, status);