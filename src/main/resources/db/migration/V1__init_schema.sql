CREATE TABLE users
(
    id            UUID PRIMARY KEY      DEFAULT pg_catalog.gen_random_uuid(),
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE categories
(
    id                   UUID PRIMARY KEY DEFAULT pg_catalog.gen_random_uuid(),
    user_id              UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    name                 VARCHAR(100) NOT NULL,
    monthly_budget_limit NUMERIC(12, 2) CHECK (monthly_budget_limit >= 0),
    CONSTRAINT uq_categories_user_name UNIQUE (user_id, name)
);

CREATE TABLE subscriptions
(
    id                UUID PRIMARY KEY        DEFAULT pg_catalog.gen_random_uuid(),
    user_id           UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    category_id       UUID           REFERENCES categories (id) ON DELETE SET NULL,
    name              VARCHAR(150)   NOT NULL,
    amount            NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    billing_cycle     VARCHAR(20)    NOT NULL CHECK (billing_cycle IN ('MONTHLY', 'YEARLY')),
    next_billing_date DATE           NOT NULL,
    status            VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELLED'))
);

CREATE TABLE transactions
(
    id              UUID PRIMARY KEY        DEFAULT pg_catalog.gen_random_uuid(),
    user_id         UUID           NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    subscription_id UUID           REFERENCES subscriptions (id) ON DELETE SET NULL,
    category_id     UUID           REFERENCES categories (id) ON DELETE SET NULL,
    amount          NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    billed_at       TIMESTAMPTZ    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_categories_user_id ON categories (user_id);
CREATE INDEX idx_subscriptions_user_id ON subscriptions (user_id);
CREATE INDEX idx_subscriptions_next_billing_date ON subscriptions (next_billing_date);
CREATE INDEX idx_transactions_user_id ON transactions (user_id);
CREATE INDEX idx_transactions_billed_at ON transactions (billed_at);