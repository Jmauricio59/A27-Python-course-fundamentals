-- DDL - Sistema de Renta de Vehículos (PostgreSQL 17)
-- Idempotente: se puede ejecutar varias veces sin error ni pérdida de datos.

CREATE TABLE IF NOT EXISTS employee (
    id              BIGSERIAL PRIMARY KEY,
    full_name       VARCHAR(150) NOT NULL,
    employee_number VARCHAR(30)  NOT NULL UNIQUE,
    birth_date      DATE         NOT NULL,
    phone           VARCHAR(20)  NOT NULL,
    username        VARCHAR(50)  NOT NULL UNIQUE,
    password_hash   VARCHAR(100) NOT NULL,
    role            VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE'
                    CHECK (role IN ('EMPLOYEE'))
);

CREATE TABLE IF NOT EXISTS customer (
    id         BIGSERIAL PRIMARY KEY,
    full_name  VARCHAR(150) NOT NULL,
    address    VARCHAR(250) NOT NULL,
    birth_date DATE         NOT NULL,
    phone      VARCHAR(20)  NOT NULL
);

CREATE TABLE IF NOT EXISTS vehicle_category (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50)    NOT NULL UNIQUE,
    description VARCHAR(200),
    daily_rate  NUMERIC(10,2)  NOT NULL CHECK (daily_rate > 0)
);

CREATE TABLE IF NOT EXISTS vehicle (
    id          BIGSERIAL PRIMARY KEY,
    plate       VARCHAR(15) NOT NULL UNIQUE,
    brand       VARCHAR(50) NOT NULL,
    model       VARCHAR(50) NOT NULL,
    year        INT         NOT NULL CHECK (year BETWEEN 1990 AND 2100),
    color       VARCHAR(30),
    category_id BIGINT      NOT NULL REFERENCES vehicle_category(id),
    status      VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                CHECK (status IN ('AVAILABLE','RENTED','MAINTENANCE','FAULTY'))
);

CREATE TABLE IF NOT EXISTS rental (
    id                BIGSERIAL PRIMARY KEY,
    customer_id       BIGINT        NOT NULL REFERENCES customer(id),
    vehicle_id        BIGINT        NOT NULL REFERENCES vehicle(id),
    employee_id       BIGINT        NOT NULL REFERENCES employee(id),
    start_date        DATE          NOT NULL,
    expected_end_date DATE          NOT NULL,
    actual_return_date DATE,
    daily_rate        NUMERIC(10,2) NOT NULL,
    total_amount      NUMERIC(12,2),
    status            VARCHAR(20)   NOT NULL DEFAULT 'ACTIVE'
                      CHECK (status IN ('ACTIVE','FINISHED')),
    vehicle_status_at_start  VARCHAR(20) NOT NULL,
    vehicle_status_at_return VARCHAR(20),
    notes             VARCHAR(300),
    CHECK (expected_end_date >= start_date)
);

-- Un vehículo solo puede tener UNA renta activa a la vez (regla de negocio a nivel BD)
CREATE UNIQUE INDEX IF NOT EXISTS uq_rental_active_vehicle
    ON rental(vehicle_id) WHERE status = 'ACTIVE';

CREATE INDEX IF NOT EXISTS idx_rental_customer ON rental(customer_id);
CREATE INDEX IF NOT EXISTS idx_vehicle_status  ON vehicle(status);
