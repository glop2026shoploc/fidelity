CREATE TABLE transaction_type
(
    transaction_type_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name                varchar(50) NOT NULL UNIQUE
);

INSERT INTO transaction_type (name) VALUES
    ('EARN'),
    ('REDEEM');

CREATE TABLE loyalty_account
(
    account_id     uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    client_id      uuid NOT NULL UNIQUE, -- client du service users : autre base, pas de FK
    city_id        uuid NOT NULL,        -- ville du service users : autre base, pas de FK
    points_balance integer NOT NULL DEFAULT 0 CHECK (points_balance >= 0),
    qr_code        varchar(255) NOT NULL UNIQUE,
    wallet_balance numeric(10, 2) NOT NULL DEFAULT 0 CHECK (wallet_balance >= 0),
    is_vfp         boolean NOT NULL DEFAULT false,
    lost_vfp_at    timestamptz
);

CREATE TABLE points_transaction
(
    points_transaction_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id            uuid NOT NULL REFERENCES loyalty_account (account_id),
    transaction_type_id   uuid NOT NULL REFERENCES transaction_type (transaction_type_id),
    points                integer NOT NULL CHECK (points <> 0),
    shop_id               uuid NOT NULL, -- commerce du service catalogue : autre base, pas de FK
    date_transaction      timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE reward
(
    reward_id  uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    city_id    uuid NOT NULL, -- ville du service users : autre base, pas de FK
    shop_id    uuid NOT NULL, -- commerce du service catalogue : autre base, pas de FK
    name       varchar(150) NOT NULL,
    points_cost integer NOT NULL CHECK (points_cost > 0),
    is_active  boolean NOT NULL DEFAULT true,
    vfp_only   boolean NOT NULL DEFAULT false
);

CREATE TABLE reward_client
(
    redemption_id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    account_id    uuid NOT NULL REFERENCES loyalty_account (account_id),
    reward_id     uuid NOT NULL REFERENCES reward (reward_id),
    acquired_at   timestamptz NOT NULL DEFAULT now(),
    expires_at    timestamptz,
    used_at       timestamptz
);

CREATE INDEX idx_points_transaction_account ON points_transaction (account_id, date_transaction);
CREATE INDEX idx_reward_city ON reward (city_id, is_active);
CREATE INDEX idx_reward_client_account ON reward_client (account_id);
