-- =====================================================
-- V1: Baseline migration - existing schema
-- =====================================================

-- User (rb_user to avoid reserved keyword conflict)
CREATE TABLE IF NOT EXISTS rb_user (
                                       id              BIGSERIAL       PRIMARY KEY,
                                       created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    name            VARCHAR(255)    NOT NULL,
    email           VARCHAR(255)    NOT NULL UNIQUE,
    password        VARCHAR(255)    NOT NULL,
    phone_number    VARCHAR(255),
    role            VARCHAR(50)     NOT NULL,
    preferred_language VARCHAR(50)  NOT NULL DEFAULT 'EN',
    no_show_count   INT             NOT NULL DEFAULT 0,
    enabled         BOOLEAN         NOT NULL DEFAULT TRUE,
    password_reset_token VARCHAR(255)
    );

-- Restaurant
CREATE TABLE IF NOT EXISTS restaurant (
                                          id                          BIGSERIAL       PRIMARY KEY,
                                          created_at                  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted                     BOOLEAN         NOT NULL DEFAULT FALSE,
    name                        VARCHAR(255)    NOT NULL,
    description                 TEXT,
    address                     VARCHAR(255)    NOT NULL,
    latitude                    DOUBLE PRECISION,
    longitude                   DOUBLE PRECISION,
    cuisine_type                VARCHAR(255),
    price_range                 INT,
    phone_number                VARCHAR(255),
    status                      VARCHAR(50)     NOT NULL DEFAULT 'PENDING_APPROVAL',
    manual_approval             BOOLEAN         NOT NULL DEFAULT FALSE,
    no_show_threshold           INT             DEFAULT 3,
    require_phone_verification  BOOLEAN         NOT NULL DEFAULT FALSE,
    owner_id                    BIGINT          NOT NULL REFERENCES rb_user(id),
    average_rating              DOUBLE PRECISION DEFAULT 0.0,
    review_count                INT             DEFAULT 0
    );

-- Restaurant translation
CREATE TABLE IF NOT EXISTS restaurant_translation (
                                                      id              BIGSERIAL       PRIMARY KEY,
                                                      created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    language        VARCHAR(50)     NOT NULL,
    name            VARCHAR(255)    NOT NULL,
    description     TEXT
--     UNIQUE (restaurant_id, language)
    );

CREATE UNIQUE INDEX uidx_rest_translation
ON restaurant_translation (restaurant_id, language)
WHERE deleted = false;

-- Restaurant table
CREATE TABLE IF NOT EXISTS restaurant_table (
                                                id              BIGSERIAL       PRIMARY KEY,
                                                created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    table_number    VARCHAR(255)    NOT NULL,
    min_capacity    INT             NOT NULL,
    max_capacity    INT             NOT NULL,
    zone            VARCHAR(50)     NOT NULL,
    active          BOOLEAN         NOT NULL DEFAULT TRUE
--     UNIQUE (restaurant_id, table_number)
    );

CREATE UNIQUE INDEX uidx_rest_table
ON restaurant_table (restaurant_id, table_number)
WHERE deleted = false;

-- Operating hour
CREATE TABLE IF NOT EXISTS operating_hour (
                                              id              BIGSERIAL       PRIMARY KEY,
                                              created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    day_of_week     VARCHAR(50)     NOT NULL,
    open_time       TIME            NOT NULL,
    close_time      TIME            NOT NULL,
    closed          BOOLEAN         NOT NULL DEFAULT FALSE
--     UNIQUE (restaurant_id, day_of_week)
    );

CREATE UNIQUE INDEX uidx_operating_hour
ON operating_hour (restaurant_id, day_of_week)
WHERE deleted = false;

-- Blocked date
CREATE TABLE IF NOT EXISTS blocked_date (
                                            id              BIGSERIAL       PRIMARY KEY,
                                            created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    blocked_date    DATE            NOT NULL,
    reason          VARCHAR(255)
--     UNIQUE (restaurant_id, blocked_date)
    );

CREATE UNIQUE INDEX uidx_blocked_date
ON blocked_date (restaurant_id, blocked_date)
WHERE deleted = false;

-- Reservation rule
CREATE TABLE IF NOT EXISTS reservation_rule (
                                                id                          BIGSERIAL       PRIMARY KEY,
                                                created_at                  TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted                     BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id               BIGINT          NOT NULL UNIQUE REFERENCES restaurant(id),
    slot_duration_minutes       INT             NOT NULL DEFAULT 60,
    buffer_minutes              INT             NOT NULL DEFAULT 15,
    max_advance_days            INT             NOT NULL DEFAULT 30,
    cancellation_window_hours   INT             NOT NULL DEFAULT 2
    );

-- Reservation
CREATE TABLE IF NOT EXISTS reservation (
                                           id                  BIGSERIAL       PRIMARY KEY,
                                           created_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted             BOOLEAN         NOT NULL DEFAULT FALSE,
    customer_id         BIGINT          NOT NULL REFERENCES rb_user(id),
    restaurant_id       BIGINT          NOT NULL REFERENCES restaurant(id),
    table_id            BIGINT          NOT NULL REFERENCES restaurant_table(id),
    reservation_date    DATE            NOT NULL,
    start_time          TIME            NOT NULL,
    end_time            TIME            NOT NULL,
    party_size          INT             NOT NULL,
    status              VARCHAR(50)     NOT NULL DEFAULT 'PENDING',
    special_requests    TEXT,
    cancellation_reason VARCHAR(255),
    version             BIGINT
    );

-- Review
CREATE TABLE IF NOT EXISTS review (
                                      id              BIGSERIAL       PRIMARY KEY,
                                      created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    customer_id     BIGINT          NOT NULL REFERENCES rb_user(id),
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    reservation_id  BIGINT          NOT NULL REFERENCES reservation(id),
    rating          INT             NOT NULL,
    comment         TEXT,
    owner_response  TEXT
--     UNIQUE (customer_id, reservation_id)
    );

CREATE UNIQUE INDEX uidx_review
ON review (customer_id, reservation_id)
WHERE deleted = false;

-- Favorite
CREATE TABLE IF NOT EXISTS favorite (
                                        id              BIGSERIAL       PRIMARY KEY,
                                        created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    user_id         BIGINT          NOT NULL REFERENCES rb_user(id),
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id)
--     UNIQUE (user_id, restaurant_id)
    );

CREATE UNIQUE INDEX uidx_favorite
ON favorite (user_id, restaurant_id)
WHERE deleted = false;

-- Restaurant staff
CREATE TABLE IF NOT EXISTS restaurant_staff (
                                                id              BIGSERIAL       PRIMARY KEY,
                                                created_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP       NOT NULL DEFAULT NOW(),
    deleted         BOOLEAN         NOT NULL DEFAULT FALSE,
    restaurant_id   BIGINT          NOT NULL REFERENCES restaurant(id),
    user_id         BIGINT          NOT NULL REFERENCES rb_user(id)
--     UNIQUE (restaurant_id, user_id)
    );

CREATE UNIQUE INDEX uidx_rest_staff
ON restaurant_staff (restaurant_id, user_id)
WHERE deleted = false;

-- Indexes for common queries
CREATE INDEX IF NOT EXISTS idx_restaurant_owner_id ON restaurant(owner_id);
CREATE INDEX IF NOT EXISTS idx_restaurant_status ON restaurant(status);
CREATE INDEX IF NOT EXISTS idx_reservation_customer_id ON reservation(customer_id);
CREATE INDEX IF NOT EXISTS idx_reservation_restaurant_id ON reservation(restaurant_id);
CREATE INDEX IF NOT EXISTS idx_reservation_table_id ON reservation(table_id);
CREATE INDEX IF NOT EXISTS idx_reservation_date ON reservation(reservation_date);
CREATE INDEX IF NOT EXISTS idx_reservation_status ON reservation(status);
CREATE INDEX IF NOT EXISTS idx_review_restaurant_id ON review(restaurant_id);
CREATE INDEX IF NOT EXISTS idx_favorite_user_id ON favorite(user_id);
CREATE INDEX IF NOT EXISTS idx_restaurant_staff_user_id ON restaurant_staff(user_id);
