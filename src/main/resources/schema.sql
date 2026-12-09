CREATE TABLE IF NOT EXISTS payments (
    idempotency_key TEXT PRIMARY KEY,
    payment_reference UUID NOT NULL UNIQUE,
    amount NUMERIC NOT NULL CHECK (amount > 0),
    currency TEXT NOT NULL
);