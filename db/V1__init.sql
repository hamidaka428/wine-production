-- =====================================================================
-- Вариант 08 — Производство на вина
-- V1: начална схема на базата (PostgreSQL 14+)
--
-- Правило: този файл НЕ се редактира след като е в main.
-- Всяка промяна в схемата е нов файл: V2__..., V3__... и т.н.
-- =====================================================================

-- ---------------------------------------------------------------------
-- Потребители (отговорник: Студент Б)
-- ---------------------------------------------------------------------
CREATE TABLE app_user (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(100) NOT NULL,
    full_name      VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('ADMIN', 'OPERATOR', 'HOST')),
    active         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------------------
-- Склад: грозде (отговорник: Студент А)
-- ---------------------------------------------------------------------
CREATE TABLE grape_variety (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name            VARCHAR(100)  NOT NULL UNIQUE,
    category        VARCHAR(10)   NOT NULL CHECK (category IN ('WHITE', 'RED')),  -- бели / черни
    yield_l_per_kg  NUMERIC(6,3)  NOT NULL CHECK (yield_l_per_kg > 0 AND yield_l_per_kg <= 1),
    min_kg          NUMERIC(12,3) NOT NULL DEFAULT 0 CHECK (min_kg >= 0)          -- критичен минимум
);

-- ---------------------------------------------------------------------
-- Склад: бутилки (отговорник: Студент А)
-- ---------------------------------------------------------------------
CREATE TABLE bottle_type (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    volume_ml  INTEGER NOT NULL UNIQUE CHECK (volume_ml IN (750, 375, 200, 187)),
    min_count  INTEGER NOT NULL DEFAULT 0 CHECK (min_count >= 0)
);

-- ---------------------------------------------------------------------
-- Вина и рецепти (отговорник: Студент Б)
-- ---------------------------------------------------------------------
CREATE TABLE wine_type (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         VARCHAR(100) NOT NULL UNIQUE,
    description  VARCHAR(500)
);

-- Сорт в рецептата: какъв дял (%) от виното идва от този сорт.
-- Сумата на дяловете за едно вино = 100 — проверява се в service слоя (ФИ-12).
CREATE TABLE recipe_item (
    wine_type_id   BIGINT       NOT NULL REFERENCES wine_type(id) ON DELETE CASCADE,
    variety_id     BIGINT       NOT NULL REFERENCES grape_variety(id),
    share_percent  NUMERIC(5,2) NOT NULL CHECK (share_percent > 0 AND share_percent <= 100),
    PRIMARY KEY (wine_type_id, variety_id)
);
CREATE INDEX idx_recipe_item_variety ON recipe_item(variety_id);

-- ---------------------------------------------------------------------
-- Производство и бутилиране (отговорник: Студент Б)
-- ---------------------------------------------------------------------
CREATE TABLE production_batch (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    wine_type_id  BIGINT        NOT NULL REFERENCES wine_type(id),
    liters        NUMERIC(12,3) NOT NULL CHECK (liters > 0),
    produced_at   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id       BIGINT        NOT NULL REFERENCES app_user(id)
);
CREATE INDEX idx_batch_wine_type ON production_batch(wine_type_id);
CREATE INDEX idx_batch_user      ON production_batch(user_id);

CREATE TABLE bottling (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    batch_id    BIGINT    NOT NULL REFERENCES production_batch(id),
    bottled_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id     BIGINT    NOT NULL REFERENCES app_user(id)
);
CREATE INDEX idx_bottling_batch ON bottling(batch_id);
CREATE INDEX idx_bottling_user  ON bottling(user_id);
CREATE INDEX idx_bottling_date  ON bottling(bottled_at);

CREATE TABLE bottling_item (
    bottling_id     BIGINT  NOT NULL REFERENCES bottling(id) ON DELETE CASCADE,
    bottle_type_id  BIGINT  NOT NULL REFERENCES bottle_type(id),
    bottle_count    INTEGER NOT NULL CHECK (bottle_count > 0),
    PRIMARY KEY (bottling_id, bottle_type_id)
);
CREATE INDEX idx_bottling_item_type ON bottling_item(bottle_type_id);

-- ---------------------------------------------------------------------
-- Движения в склада (отговорник: Студент А)
-- Наличност = SUM(quantity) на всички движения до дадена дата.
-- Приход > 0, разход < 0. Така справките за период са една заявка.
-- ---------------------------------------------------------------------
CREATE TABLE grape_movement (
    id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    variety_id   BIGINT        NOT NULL REFERENCES grape_variety(id),
    quantity_kg  NUMERIC(12,3) NOT NULL CHECK (quantity_kg <> 0),
    reason       VARCHAR(20)   NOT NULL CHECK (reason IN ('DELIVERY', 'PRODUCTION', 'CORRECTION')),
    moved_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id      BIGINT        NOT NULL REFERENCES app_user(id),
    batch_id     BIGINT        REFERENCES production_batch(id),
    -- изписване за производство винаги сочи партидата, приходът — никога
    CHECK ((reason = 'PRODUCTION') = (batch_id IS NOT NULL)),
    CHECK (reason <> 'DELIVERY'   OR quantity_kg > 0),
    CHECK (reason <> 'PRODUCTION' OR quantity_kg < 0)
);
CREATE INDEX idx_grape_mov_variety_date ON grape_movement(variety_id, moved_at);
CREATE INDEX idx_grape_mov_user         ON grape_movement(user_id);
CREATE INDEX idx_grape_mov_batch        ON grape_movement(batch_id);

CREATE TABLE bottle_movement (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bottle_type_id  BIGINT      NOT NULL REFERENCES bottle_type(id),
    quantity        INTEGER     NOT NULL CHECK (quantity <> 0),
    reason          VARCHAR(20) NOT NULL CHECK (reason IN ('DELIVERY', 'BOTTLING', 'CORRECTION')),
    moved_at        TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    user_id         BIGINT      NOT NULL REFERENCES app_user(id),
    bottling_id     BIGINT      REFERENCES bottling(id),
    CHECK ((reason = 'BOTTLING') = (bottling_id IS NOT NULL)),
    CHECK (reason <> 'DELIVERY' OR quantity > 0),
    CHECK (reason <> 'BOTTLING' OR quantity < 0)
);
CREATE INDEX idx_bottle_mov_type_date ON bottle_movement(bottle_type_id, moved_at);
CREATE INDEX idx_bottle_mov_user      ON bottle_movement(user_id);
CREATE INDEX idx_bottle_mov_bottling  ON bottle_movement(bottling_id);

-- ---------------------------------------------------------------------
-- Известия (отговорник: Студент А)
-- Точно едно от variety_id / bottle_type_id е попълнено.
-- ---------------------------------------------------------------------
CREATE TABLE notification (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    kind            VARCHAR(10)  NOT NULL CHECK (kind IN ('LOW', 'EMPTY')),  -- под минимум / липса
    variety_id      BIGINT       REFERENCES grape_variety(id),
    bottle_type_id  BIGINT       REFERENCES bottle_type(id),
    message         VARCHAR(300) NOT NULL,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    seen            BOOLEAN      NOT NULL DEFAULT FALSE,
    CHECK ((variety_id IS NULL) <> (bottle_type_id IS NULL))
);
CREATE INDEX idx_notification_unseen  ON notification(seen) WHERE seen = FALSE;
CREATE INDEX idx_notification_variety ON notification(variety_id);
CREATE INDEX idx_notification_bottle  ON notification(bottle_type_id);

-- ---------------------------------------------------------------------
-- Начални данни
-- ---------------------------------------------------------------------
-- Администратор: потребител admin, парола admin (BCrypt).
-- СМЕНЕТЕ паролата след първия вход.
INSERT INTO app_user (username, password_hash, full_name, role)
VALUES ('admin', '$2a$10$vTvJDWVVVgjPzzs5PZybx.Cuf4CIyB6wOu0hQroC5oW265UYCNIsm', 'Администратор', 'ADMIN');

-- Четирите вида бутилки от заданието
INSERT INTO bottle_type (volume_ml, min_count) VALUES (750, 0), (375, 0), (200, 0), (187, 0);
