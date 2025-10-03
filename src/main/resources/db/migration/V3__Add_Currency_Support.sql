-- Create currencies table
CREATE TABLE currencies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(3) NOT NULL,
    name VARCHAR(100) NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    is_default BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_currency_code_tenant UNIQUE (code, tenant_id)
);

-- Create exchange_rates table
CREATE TABLE exchange_rates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_currency_id BIGINT NOT NULL,
    target_currency_id BIGINT NOT NULL,
    rate DECIMAL(19, 10) NOT NULL,
    rate_date DATE NOT NULL,
    tenant_id VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_exchange_rate_source FOREIGN KEY (source_currency_id) REFERENCES currencies (id),
    CONSTRAINT fk_exchange_rate_target FOREIGN KEY (target_currency_id) REFERENCES currencies (id),
    CONSTRAINT uk_exchange_rate_pair_date UNIQUE (source_currency_id, target_currency_id, rate_date, tenant_id)
);

-- Add currency_id column to expenses table
ALTER TABLE expenses
ADD COLUMN currency_id BIGINT NULL,
ADD CONSTRAINT fk_expense_currency FOREIGN KEY (currency_id) REFERENCES currencies (id);

-- Add currency_id column to incomes table
ALTER TABLE incomes
ADD COLUMN currency_id BIGINT NULL,
ADD CONSTRAINT fk_income_currency FOREIGN KEY (currency_id) REFERENCES currencies (id);

-- Insert default currencies
INSERT INTO currencies (code, name, symbol, is_default, tenant_id) VALUES
('BRL', 'Brazilian Real', 'R$', TRUE, 'tenant1'),
('USD', 'US Dollar', '$', FALSE, 'tenant1'),
('EUR', 'Euro', '€', FALSE, 'tenant1'),
('GBP', 'British Pound', '£', FALSE, 'tenant1');

-- Insert some initial exchange rates for today
INSERT INTO exchange_rates (source_currency_id, target_currency_id, rate, rate_date, tenant_id) VALUES
-- BRL to others (assuming BRL is id 1)
(1, 2, 0.2, CURRENT_DATE, 'tenant1'),  -- BRL to USD
(1, 3, 0.18, CURRENT_DATE, 'tenant1'), -- BRL to EUR
(1, 4, 0.16, CURRENT_DATE, 'tenant1'), -- BRL to GBP

-- USD to others (assuming USD is id 2)
(2, 1, 5.0, CURRENT_DATE, 'tenant1'),  -- USD to BRL
(2, 3, 0.9, CURRENT_DATE, 'tenant1'),  -- USD to EUR
(2, 4, 0.8, CURRENT_DATE, 'tenant1'),  -- USD to GBP

-- EUR to others (assuming EUR is id 3)
(3, 1, 5.55, CURRENT_DATE, 'tenant1'), -- EUR to BRL
(3, 2, 1.11, CURRENT_DATE, 'tenant1'), -- EUR to USD
(3, 4, 0.89, CURRENT_DATE, 'tenant1'), -- EUR to GBP

-- GBP to others (assuming GBP is id 4)
(4, 1, 6.25, CURRENT_DATE, 'tenant1'), -- GBP to BRL
(4, 2, 1.25, CURRENT_DATE, 'tenant1'), -- GBP to USD
(4, 3, 1.12, CURRENT_DATE, 'tenant1'); -- GBP to EUR