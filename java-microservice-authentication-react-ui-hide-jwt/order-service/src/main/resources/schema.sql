CREATE TABLE IF NOT EXISTS orders (
    id       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    owner_id VARCHAR(128)   NOT NULL,
    product  VARCHAR(255)   NOT NULL,
    total    NUMERIC(10, 2) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_orders_owner_id ON orders (owner_id);
