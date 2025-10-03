-- Test queries for multi-tenant data
-- These queries can be used to verify the data in each tenant

-- =============================================
-- TENANT CONTEXT SETTING
-- =============================================

-- Set tenant context to tenant01
-- Note: In a real application, this would be handled by the TenantContext class
-- SELECT set_config('app.tenant_id', 'tenant01', false);

-- =============================================
-- USER QUERIES
-- =============================================

-- Count users per tenant
SELECT tenant_id, COUNT(*) as user_count 
FROM users 
GROUP BY tenant_id;

-- List all users for tenant01
SELECT * FROM users WHERE tenant_id = 'tenant01';

-- List all users for tenant02
SELECT * FROM users WHERE tenant_id = 'tenant02';

-- List all users for tenant03
SELECT * FROM users WHERE tenant_id = 'tenant03';

-- =============================================
-- CATEGORY QUERIES
-- =============================================

-- Count categories per tenant
SELECT tenant_id, COUNT(*) as category_count 
FROM categories 
GROUP BY tenant_id;

-- List all categories for tenant01
SELECT * FROM categories WHERE tenant_id = 'tenant01';

-- List all categories for tenant02
SELECT * FROM categories WHERE tenant_id = 'tenant02';

-- List all categories for tenant03
SELECT * FROM categories WHERE tenant_id = 'tenant03';

-- =============================================
-- EXPENSE QUERIES
-- =============================================

-- Count expenses per tenant
SELECT tenant_id, COUNT(*) as expense_count 
FROM expenses 
GROUP BY tenant_id;

-- Sum of expenses per tenant
SELECT tenant_id, SUM(amount) as total_expenses 
FROM expenses 
GROUP BY tenant_id;

-- List expenses for tenant01
SELECT e.id, e.description, e.amount, e.date, c.name as category, u.name as user, cu.code as currency
FROM expenses e
JOIN categories c ON e.category_id = c.id
JOIN users u ON e.user_id = u.id
JOIN currencies cu ON e.currency_id = cu.id
WHERE e.tenant_id = 'tenant01'
ORDER BY e.date DESC;

-- List expenses for tenant02
SELECT e.id, e.description, e.amount, e.date, c.name as category, u.name as user, cu.code as currency
FROM expenses e
JOIN categories c ON e.category_id = c.id
JOIN users u ON e.user_id = u.id
JOIN currencies cu ON e.currency_id = cu.id
WHERE e.tenant_id = 'tenant02'
ORDER BY e.date DESC;

-- List expenses for tenant03
SELECT e.id, e.description, e.amount, e.date, c.name as category, u.name as user, cu.code as currency
FROM expenses e
JOIN categories c ON e.category_id = c.id
JOIN users u ON e.user_id = u.id
JOIN currencies cu ON e.currency_id = cu.id
WHERE e.tenant_id = 'tenant03'
ORDER BY e.date DESC;

-- Expenses by category for tenant01
SELECT c.name as category, SUM(e.amount) as total
FROM expenses e
JOIN categories c ON e.category_id = c.id
WHERE e.tenant_id = 'tenant01'
GROUP BY c.name
ORDER BY total DESC;

-- Expenses by user for tenant01
SELECT u.name as user, SUM(e.amount) as total
FROM expenses e
JOIN users u ON e.user_id = u.id
WHERE e.tenant_id = 'tenant01'
GROUP BY u.name
ORDER BY total DESC;

-- Expenses by currency for tenant01
SELECT cu.code as currency, SUM(e.amount) as total
FROM expenses e
JOIN currencies cu ON e.currency_id = cu.id
WHERE e.tenant_id = 'tenant01'
GROUP BY cu.code
ORDER BY total DESC;

-- =============================================
-- INCOME QUERIES
-- =============================================

-- Count incomes per tenant
SELECT tenant_id, COUNT(*) as income_count 
FROM incomes 
GROUP BY tenant_id;

-- Sum of incomes per tenant
SELECT tenant_id, SUM(amount) as total_incomes 
FROM incomes 
GROUP BY tenant_id;

-- List incomes for tenant01
SELECT i.id, i.description, i.amount, i.date, i.source, u.name as user, cu.code as currency
FROM incomes i
JOIN users u ON i.user_id = u.id
JOIN currencies cu ON i.currency_id = cu.id
WHERE i.tenant_id = 'tenant01'
ORDER BY i.date DESC;

-- List incomes for tenant02
SELECT i.id, i.description, i.amount, i.date, i.source, u.name as user, cu.code as currency
FROM incomes i
JOIN users u ON i.user_id = u.id
JOIN currencies cu ON i.currency_id = cu.id
WHERE i.tenant_id = 'tenant02'
ORDER BY i.date DESC;

-- List incomes for tenant03
SELECT i.id, i.description, i.amount, i.date, i.source, u.name as user, cu.code as currency
FROM incomes i
JOIN users u ON i.user_id = u.id
JOIN currencies cu ON i.currency_id = cu.id
WHERE i.tenant_id = 'tenant03'
ORDER BY i.date DESC;

-- Incomes by user for tenant01
SELECT u.name as user, SUM(i.amount) as total
FROM incomes i
JOIN users u ON i.user_id = u.id
WHERE i.tenant_id = 'tenant01'
GROUP BY u.name
ORDER BY total DESC;

-- Incomes by source for tenant01
SELECT i.source, SUM(i.amount) as total
FROM incomes i
WHERE i.tenant_id = 'tenant01'
GROUP BY i.source
ORDER BY total DESC;

-- =============================================
-- BALANCE QUERIES
-- =============================================

-- Balance (income - expenses) per tenant
SELECT 
    i.tenant_id,
    SUM(i.amount) as total_income,
    SUM(e.amount) as total_expenses,
    SUM(i.amount) - SUM(e.amount) as balance
FROM 
    (SELECT tenant_id, SUM(amount) as amount FROM incomes GROUP BY tenant_id) i
JOIN 
    (SELECT tenant_id, SUM(amount) as amount FROM expenses GROUP BY tenant_id) e
ON 
    i.tenant_id = e.tenant_id
GROUP BY 
    i.tenant_id;

-- Balance per user for tenant01
SELECT 
    u.id,
    u.name,
    COALESCE(i.total_income, 0) as total_income,
    COALESCE(e.total_expenses, 0) as total_expenses,
    COALESCE(i.total_income, 0) - COALESCE(e.total_expenses, 0) as balance
FROM 
    users u
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_income FROM incomes WHERE tenant_id = 'tenant01' GROUP BY user_id) i
ON 
    u.id = i.user_id
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_expenses FROM expenses WHERE tenant_id = 'tenant01' GROUP BY user_id) e
ON 
    u.id = e.user_id
WHERE 
    u.tenant_id = 'tenant01';

-- Balance per user for tenant02
SELECT 
    u.id,
    u.name,
    COALESCE(i.total_income, 0) as total_income,
    COALESCE(e.total_expenses, 0) as total_expenses,
    COALESCE(i.total_income, 0) - COALESCE(e.total_expenses, 0) as balance
FROM 
    users u
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_income FROM incomes WHERE tenant_id = 'tenant02' GROUP BY user_id) i
ON 
    u.id = i.user_id
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_expenses FROM expenses WHERE tenant_id = 'tenant02' GROUP BY user_id) e
ON 
    u.id = e.user_id
WHERE 
    u.tenant_id = 'tenant02';

-- Balance per user for tenant03
SELECT 
    u.id,
    u.name,
    COALESCE(i.total_income, 0) as total_income,
    COALESCE(e.total_expenses, 0) as total_expenses,
    COALESCE(i.total_income, 0) - COALESCE(e.total_expenses, 0) as balance
FROM 
    users u
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_income FROM incomes WHERE tenant_id = 'tenant03' GROUP BY user_id) i
ON 
    u.id = i.user_id
LEFT JOIN 
    (SELECT user_id, SUM(amount) as total_expenses FROM expenses WHERE tenant_id = 'tenant03' GROUP BY user_id) e
ON 
    u.id = e.user_id
WHERE 
    u.tenant_id = 'tenant03';

-- =============================================
-- CURRENCY QUERIES
-- =============================================

-- List all currencies per tenant
SELECT tenant_id, COUNT(*) as currency_count 
FROM currencies 
GROUP BY tenant_id;

-- Default currency per tenant
SELECT tenant_id, code, name, symbol 
FROM currencies 
WHERE is_default = true;

-- Exchange rates for tenant01
SELECT 
    fc.code as from_currency,
    tc.code as to_currency,
    er.rate,
    er.date
FROM 
    exchange_rates er
JOIN 
    currencies fc ON er.from_currency_id = fc.id
JOIN 
    currencies tc ON er.to_currency_id = tc.id
WHERE 
    er.tenant_id = 'tenant01';

-- =============================================
-- CROSS-TENANT ISOLATION TEST
-- =============================================

-- This query should return 0 rows if tenant isolation is working correctly
-- It attempts to join data from different tenants
SELECT 
    e.id as expense_id, 
    e.description as expense_desc,
    e.tenant_id as expense_tenant,
    c.id as category_id,
    c.name as category_name,
    c.tenant_id as category_tenant
FROM 
    expenses e
JOIN 
    categories c ON e.category_id = c.id
WHERE 
    e.tenant_id != c.tenant_id;

-- This query should return 0 rows if tenant isolation is working correctly
-- It attempts to join data from different tenants
SELECT 
    i.id as income_id, 
    i.description as income_desc,
    i.tenant_id as income_tenant,
    u.id as user_id,
    u.name as user_name,
    u.tenant_id as user_tenant
FROM 
    incomes i
JOIN 
    users u ON i.user_id = u.id
WHERE 
    i.tenant_id != u.tenant_id;