CREATE TABLE budgets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    category_id BIGINT NOT NULL REFERENCES categories(id),
    year_month VARCHAR(7) NOT NULL,
    amount NUMERIC(19,4) NOT NULL CHECK (amount > 0),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,

    CONSTRAINT uk_budgets_user_category_month UNIQUE (user_id, category_id, year_month)
);

CREATE INDEX idx_budgets_user_year_month ON budgets(user_id, year_month);
