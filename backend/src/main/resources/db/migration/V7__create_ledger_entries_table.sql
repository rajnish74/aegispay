CREATE TABLE ledger_entries (
                                id UUID PRIMARY KEY,
                                transaction_group_id UUID NOT NULL,
                                merchant_id UUID NOT NULL REFERENCES merchants(id),
                                payment_id UUID REFERENCES payments(id),
                                account_type VARCHAR(40) NOT NULL,
                                entry_type VARCHAR(10) NOT NULL CHECK (entry_type IN ('DEBIT', 'CREDIT')),
                                amount BIGINT NOT NULL CHECK (amount > 0),
                                currency VARCHAR(3) NOT NULL DEFAULT 'INR',
                                description VARCHAR(255) NOT NULL,
                                created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_ledger_merchant_account ON ledger_entries(merchant_id, account_type);
CREATE INDEX idx_ledger_payment_id ON ledger_entries(payment_id);
CREATE INDEX idx_ledger_tx_group ON ledger_entries(transaction_group_id);