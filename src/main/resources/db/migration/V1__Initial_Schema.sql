-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT uk_users_email_tenant UNIQUE (email, tenant_id)
);

-- Create user_roles table
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Create categories table
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    CONSTRAINT uk_categories_name_tenant UNIQUE (name, tenant_id)
);

-- Create expenses table
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    description VARCHAR(255) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    date DATE NOT NULL,
    notes TEXT,
    category_id BIGINT,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_expenses_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_expenses_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Create incomes table
CREATE TABLE incomes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id VARCHAR(50) NOT NULL,
    description VARCHAR(255) NOT NULL,
    amount DECIMAL(19, 2) NOT NULL,
    date DATE NOT NULL,
    source VARCHAR(100),
    notes TEXT,
    user_id BIGINT NOT NULL,
    CONSTRAINT fk_incomes_user FOREIGN KEY (user_id) REFERENCES users (id)
);

-- Create indexes for tenant_id for better performance
CREATE INDEX idx_users_tenant ON users (tenant_id);
CREATE INDEX idx_categories_tenant ON categories (tenant_id);
CREATE INDEX idx_expenses_tenant ON expenses (tenant_id);
CREATE INDEX idx_incomes_tenant ON incomes (tenant_id);

-- Create indexes for common queries
CREATE INDEX idx_expenses_date ON expenses (date);
CREATE INDEX idx_expenses_user ON expenses (user_id);
CREATE INDEX idx_expenses_category ON expenses (category_id);
CREATE INDEX idx_incomes_date ON incomes (date);
CREATE INDEX idx_incomes_user ON incomes (user_id);