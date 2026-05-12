-- Transfers table
CREATE TABLE transfers (
    id BIGSERIAL PRIMARY KEY,
    debit_transaction_id BIGINT NOT NULL REFERENCES transactions(id),
    credit_transaction_id BIGINT NOT NULL REFERENCES transactions(id),
    source_account_id BIGINT NOT NULL REFERENCES accounts(id),
    destination_account_id BIGINT NOT NULL REFERENCES accounts(id),
    amount NUMERIC(19,4) NOT NULL,
    description VARCHAR(500),
    transfer_date DATE NOT NULL,
    user_id BIGINT REFERENCES users(id),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP,
    deleted_at TIMESTAMP
);

-- Add transfer_id to transactions
ALTER TABLE transactions ADD COLUMN transfer_id BIGINT REFERENCES transfers(id);

-- Exchange rates table
CREATE TABLE exchange_rates (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    from_currency VARCHAR(3) NOT NULL,
    to_currency VARCHAR(3) NOT NULL,
    rate NUMERIC(19,6) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP,
    UNIQUE(user_id, from_currency, to_currency)
);

-- Index for transfer lookups
CREATE INDEX idx_transfers_user_id ON transfers(user_id);
CREATE INDEX idx_transfers_source_account ON transfers(source_account_id);
CREATE INDEX idx_transfers_destination_account ON transfers(destination_account_id);
CREATE INDEX idx_transactions_transfer_id ON transactions(transfer_id);
CREATE INDEX idx_exchange_rates_user_currency ON exchange_rates(user_id, from_currency, to_currency);
