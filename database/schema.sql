-- PostgreSQL Schema for Dairy Management System

-- Enable UUID extension if needed in future (optional)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- =========================================================================
-- 1. COWS TABLE
-- Stores information about each animal on the dairy farm.
-- =========================================================================
CREATE TABLE cows (
    cow_id BIGSERIAL PRIMARY KEY,
    tag_number VARCHAR(50) NOT NULL UNIQUE,
    breed VARCHAR(100) NOT NULL,
    dob DATE NOT NULL,
    weight DECIMAL(6,2),                 -- Weight in kilograms
    purchase_price DECIMAL(10,2),       -- Purchase cost (if bought)
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' 
        CHECK (status IN ('ACTIVE', 'SOLD', 'DECEASED')),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index on tag_number for fast lookups
CREATE INDEX idx_cows_tag_number ON cows(tag_number);

-- =========================================================================
-- 2. MILK RECORDS TABLE
-- Tracks daily morning and evening milk production per cow.
-- =========================================================================
CREATE TABLE milk_records (
    record_id BIGSERIAL PRIMARY KEY,
    cow_id BIGINT NOT NULL,
    date DATE NOT NULL,
    morning_milk DECIMAL(5,2) NOT NULL DEFAULT 0.00 CHECK (morning_milk >= 0),
    evening_milk DECIMAL(5,2) NOT NULL DEFAULT 0.00 CHECK (evening_milk >= 0),
    -- total_milk is calculated automatically as the sum of morning and evening milk yields
    total_milk DECIMAL(5,2) GENERATED ALWAYS AS (morning_milk + evening_milk) STORED,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_milk_records_cow FOREIGN KEY (cow_id) 
        REFERENCES cows(cow_id) ON DELETE CASCADE,
    -- Prevent duplicate records for the same cow on the same date
    CONSTRAINT uq_cow_date UNIQUE (cow_id, date)
);

CREATE INDEX idx_milk_records_date ON milk_records(date);
CREATE INDEX idx_milk_records_cow ON milk_records(cow_id);

-- =========================================================================
-- 3. VACCINATIONS TABLE
-- Records administered vaccines and schedules future booster dates.
-- =========================================================================
CREATE TABLE vaccinations (
    vaccine_id BIGSERIAL PRIMARY KEY,
    cow_id BIGINT NOT NULL,
    vaccine_name VARCHAR(150) NOT NULL,
    date_given DATE NOT NULL,
    next_due DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_vaccinations_cow FOREIGN KEY (cow_id) 
        REFERENCES cows(cow_id) ON DELETE CASCADE,
    -- Next due date must be after the date given
    CONSTRAINT chk_dates CHECK (next_due IS NULL OR next_due > date_given)
);

CREATE INDEX idx_vaccinations_cow ON vaccinations(cow_id);
CREATE INDEX idx_vaccinations_next_due ON vaccinations(next_due);

-- =========================================================================
-- 4. EXPENSES TABLE
-- Tracks farm operational expenditures.
-- =========================================================================
CREATE TABLE expenses (
    expense_id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,          -- e.g. FEED, MEDICAL, BREEDING, UTILITIES, SALARIES
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    date DATE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_expenses_date ON expenses(date);
CREATE INDEX idx_expenses_type ON expenses(type);

-- =========================================================================
-- 5. PROFITS TABLE
-- Stores pre-calculated or aggregated monthly financial statistics.
-- =========================================================================
CREATE TABLE profits (
    profit_id BIGSERIAL PRIMARY KEY,
    -- Date representing the first day of the target month (e.g. '2026-06-01' for June 2026)
    month DATE NOT NULL UNIQUE, 
    income DECIMAL(12,2) NOT NULL DEFAULT 0.00 CHECK (income >= 0),
    expenses DECIMAL(12,2) NOT NULL DEFAULT 0.00 CHECK (expenses >= 0),
    -- net_profit is calculated automatically as income - expenses
    net_profit DECIMAL(12,2) GENERATED ALWAYS AS (income - expenses) STORED,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_profits_month ON profits(month);
