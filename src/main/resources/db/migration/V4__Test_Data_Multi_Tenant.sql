-- V4__Test_Data_Multi_Tenant.sql
-- Flyway migration script to create test data for three tenants: tenant01, tenant02, and tenant03

-- =============================================
-- CURRENCIES (shared across tenants but with tenant_id)
-- =============================================

-- tenant01 currencies
INSERT INTO currencies (code, name, symbol, is_default, tenant_id) VALUES 
('USD', 'US Dollar', '$', true, 'tenant01'),
('EUR', 'Euro', '€', false, 'tenant01'),
('GBP', 'British Pound', '£', false, 'tenant01');

-- tenant02 currencies
INSERT INTO currencies (code, name, symbol, is_default, tenant_id) VALUES 
('BRL', 'Brazilian Real', 'R$', true, 'tenant02'),
('USD', 'US Dollar', '$', false, 'tenant02'),
('EUR', 'Euro', '€', false, 'tenant02');

-- tenant03 currencies
INSERT INTO currencies (code, name, symbol, is_default, tenant_id) VALUES 
('JPY', 'Japanese Yen', '¥', true, 'tenant03'),
('USD', 'US Dollar', '$', false, 'tenant03'),
('EUR', 'Euro', '€', false, 'tenant03');

-- =============================================
-- USERS
-- =============================================

-- tenant01 users
INSERT INTO users (name, email, password, tenant_id) VALUES 
('John Doe', 'john@tenant01.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant01'), -- password: password
('Jane Smith', 'jane@tenant01.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant01'); -- password: password

-- tenant02 users
INSERT INTO users (name, email, password, tenant_id) VALUES 
('Carlos Silva', 'carlos@tenant02.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant02'), -- password: password
('Maria Santos', 'maria@tenant02.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant02'); -- password: password

-- tenant03 users
INSERT INTO users (name, email, password, tenant_id) VALUES 
('Takashi Yamamoto', 'takashi@tenant03.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant03'), -- password: password
('Yuki Tanaka', 'yuki@tenant03.com', '$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG', 'tenant03'); -- password: password

-- Add roles to users
INSERT INTO user_roles (user_id, role) VALUES 
(1, 'ROLE_USER'), (1, 'ROLE_ADMIN'),
(2, 'ROLE_USER'),
(3, 'ROLE_USER'), (3, 'ROLE_ADMIN'),
(4, 'ROLE_USER'),
(5, 'ROLE_USER'), (5, 'ROLE_ADMIN'),
(6, 'ROLE_USER');

-- =============================================
-- CATEGORIES
-- =============================================

-- tenant01 categories
INSERT INTO categories (name, description, tenant_id) VALUES 
('Housing', 'Rent, mortgage, repairs, etc.', 'tenant01'),
('Transportation', 'Car payments, gas, public transit, etc.', 'tenant01'),
('Food', 'Groceries, restaurants, etc.', 'tenant01'),
('Utilities', 'Electricity, water, internet, etc.', 'tenant01'),
('Entertainment', 'Movies, concerts, subscriptions, etc.', 'tenant01'),
('Healthcare', 'Insurance, medications, doctor visits, etc.', 'tenant01'),
('Personal', 'Clothing, haircuts, gym, etc.', 'tenant01'),
('Education', 'Tuition, books, courses, etc.', 'tenant01'),
('Travel', 'Flights, hotels, activities, etc.', 'tenant01'),
('Miscellaneous', 'Other expenses', 'tenant01');

-- tenant02 categories
INSERT INTO categories (name, description, tenant_id) VALUES 
('Moradia', 'Aluguel, hipoteca, reparos, etc.', 'tenant02'),
('Transporte', 'Pagamentos de carro, gasolina, transporte público, etc.', 'tenant02'),
('Alimentação', 'Supermercado, restaurantes, etc.', 'tenant02'),
('Serviços', 'Eletricidade, água, internet, etc.', 'tenant02'),
('Entretenimento', 'Filmes, shows, assinaturas, etc.', 'tenant02'),
('Saúde', 'Seguro, medicamentos, consultas médicas, etc.', 'tenant02'),
('Pessoal', 'Roupas, cortes de cabelo, academia, etc.', 'tenant02'),
('Educação', 'Mensalidades, livros, cursos, etc.', 'tenant02'),
('Viagem', 'Voos, hotéis, atividades, etc.', 'tenant02'),
('Diversos', 'Outras despesas', 'tenant02');

-- tenant03 categories
INSERT INTO categories (name, description, tenant_id) VALUES 
('住宅', '家賃、住宅ローン、修理など', 'tenant03'),
('交通', '車の支払い、ガソリン、公共交通機関など', 'tenant03'),
('食品', '食料品、レストランなど', 'tenant03'),
('公共料金', '電気、水道、インターネットなど', 'tenant03'),
('娯楽', '映画、コンサート、サブスクリプションなど', 'tenant03'),
('医療', '保険、薬、医師の診察など', 'tenant03'),
('個人', '衣類、散髪、ジムなど', 'tenant03'),
('教育', '授業料、書籍、コースなど', 'tenant03'),
('旅行', '飛行機、ホテル、アクティビティなど', 'tenant03'),
('その他', 'その他の費用', 'tenant03');

-- =============================================
-- EXCHANGE RATES
-- =============================================

-- Get currency IDs for tenant01
SET @usd_tenant01 = (SELECT id FROM currencies WHERE code = 'USD' AND tenant_id = 'tenant01');
SET @eur_tenant01 = (SELECT id FROM currencies WHERE code = 'EUR' AND tenant_id = 'tenant01');
SET @gbp_tenant01 = (SELECT id FROM currencies WHERE code = 'GBP' AND tenant_id = 'tenant01');

-- Get currency IDs for tenant02
SET @brl_tenant02 = (SELECT id FROM currencies WHERE code = 'BRL' AND tenant_id = 'tenant02');
SET @usd_tenant02 = (SELECT id FROM currencies WHERE code = 'USD' AND tenant_id = 'tenant02');
SET @eur_tenant02 = (SELECT id FROM currencies WHERE code = 'EUR' AND tenant_id = 'tenant02');

-- Get currency IDs for tenant03
SET @jpy_tenant03 = (SELECT id FROM currencies WHERE code = 'JPY' AND tenant_id = 'tenant03');
SET @usd_tenant03 = (SELECT id FROM currencies WHERE code = 'USD' AND tenant_id = 'tenant03');
SET @eur_tenant03 = (SELECT id FROM currencies WHERE code = 'EUR' AND tenant_id = 'tenant03');

-- tenant01 exchange rates
INSERT INTO exchange_rates (source_currency_id, target_currency_id, rate, rate_date, tenant_id) VALUES 
(@usd_tenant01, @eur_tenant01, 0.85, CURRENT_DATE, 'tenant01'),
(@usd_tenant01, @gbp_tenant01, 0.75, CURRENT_DATE, 'tenant01'),
(@eur_tenant01, @usd_tenant01, 1.18, CURRENT_DATE, 'tenant01'),
(@eur_tenant01, @gbp_tenant01, 0.88, CURRENT_DATE, 'tenant01'),
(@gbp_tenant01, @usd_tenant01, 1.33, CURRENT_DATE, 'tenant01'),
(@gbp_tenant01, @eur_tenant01, 1.14, CURRENT_DATE, 'tenant01');

-- tenant02 exchange rates
INSERT INTO exchange_rates (source_currency_id, target_currency_id, rate, rate_date, tenant_id) VALUES 
(@brl_tenant02, @usd_tenant02, 0.20, CURRENT_DATE, 'tenant02'),
(@brl_tenant02, @eur_tenant02, 0.17, CURRENT_DATE, 'tenant02'),
(@usd_tenant02, @brl_tenant02, 5.00, CURRENT_DATE, 'tenant02'),
(@usd_tenant02, @eur_tenant02, 0.85, CURRENT_DATE, 'tenant02'),
(@eur_tenant02, @brl_tenant02, 5.88, CURRENT_DATE, 'tenant02'),
(@eur_tenant02, @usd_tenant02, 1.18, CURRENT_DATE, 'tenant02');

-- tenant03 exchange rates
INSERT INTO exchange_rates (source_currency_id, target_currency_id, rate, rate_date, tenant_id) VALUES 
(@jpy_tenant03, @usd_tenant03, 0.0091, CURRENT_DATE, 'tenant03'),
(@jpy_tenant03, @eur_tenant03, 0.0077, CURRENT_DATE, 'tenant03'),
(@usd_tenant03, @jpy_tenant03, 110.0, CURRENT_DATE, 'tenant03'),
(@usd_tenant03, @eur_tenant03, 0.85, CURRENT_DATE, 'tenant03'),
(@eur_tenant03, @jpy_tenant03, 129.4, CURRENT_DATE, 'tenant03'),
(@eur_tenant03, @usd_tenant03, 1.18, CURRENT_DATE, 'tenant03');

-- =============================================
-- EXPENSES
-- =============================================

-- tenant01 expenses for John Doe
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Monthly Rent', 1200.00, CURRENT_DATE - INTERVAL 1 DAY, 1, 1, @usd_tenant01, 'Apartment rent', 'tenant01'),
('Grocery Shopping', 85.75, CURRENT_DATE - INTERVAL 2 DAY, 3, 1, @usd_tenant01, 'Weekly groceries', 'tenant01'),
('Gas', 45.50, CURRENT_DATE - INTERVAL 3 DAY, 2, 1, @usd_tenant01, 'Car refuel', 'tenant01'),
('Internet Bill', 65.00, CURRENT_DATE - INTERVAL 4 DAY, 4, 1, @usd_tenant01, 'Monthly internet', 'tenant01'),
('Movie Tickets', 25.00, CURRENT_DATE - INTERVAL 5 DAY, 5, 1, @usd_tenant01, 'Weekend movie', 'tenant01'),
('Doctor Visit', 120.00, CURRENT_DATE - INTERVAL 10 DAY, 6, 1, @usd_tenant01, 'Annual checkup', 'tenant01'),
('New Shoes', 89.99, CURRENT_DATE - INTERVAL 15 DAY, 7, 1, @usd_tenant01, 'Running shoes', 'tenant01'),
('Online Course', 199.00, CURRENT_DATE - INTERVAL 20 DAY, 8, 1, @usd_tenant01, 'Programming course', 'tenant01'),
('Flight Tickets', 450.00, CURRENT_DATE - INTERVAL 30 DAY, 9, 1, @usd_tenant01, 'Vacation flight', 'tenant01'),
('Office Supplies', 35.25, CURRENT_DATE - INTERVAL 7 DAY, 10, 1, @usd_tenant01, 'Notebooks and pens', 'tenant01');

-- tenant01 expenses for Jane Smith
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Apartment Rent', 950.00, CURRENT_DATE - INTERVAL 1 DAY, 1, 2, @usd_tenant01, 'Monthly rent', 'tenant01'),
('Supermarket', 65.30, CURRENT_DATE - INTERVAL 2 DAY, 3, 2, @usd_tenant01, 'Food for the week', 'tenant01'),
('Uber Rides', 32.45, CURRENT_DATE - INTERVAL 3 DAY, 2, 2, @usd_tenant01, 'Work commute', 'tenant01'),
('Electricity Bill', 78.20, CURRENT_DATE - INTERVAL 4 DAY, 4, 2, @usd_tenant01, 'Monthly electricity', 'tenant01'),
('Netflix Subscription', 15.99, CURRENT_DATE - INTERVAL 5 DAY, 5, 2, @usd_tenant01, 'Monthly subscription', 'tenant01'),
('Pharmacy', 45.75, CURRENT_DATE - INTERVAL 10 DAY, 6, 2, @usd_tenant01, 'Medications', 'tenant01'),
('Clothing', 120.50, CURRENT_DATE - INTERVAL 15 DAY, 7, 2, @usd_tenant01, 'New work clothes', 'tenant01'),
('Books', 55.00, CURRENT_DATE - INTERVAL 20 DAY, 8, 2, @usd_tenant01, 'Professional development', 'tenant01'),
('Hotel Booking', 350.00, CURRENT_DATE - INTERVAL 30 DAY, 9, 2, @usd_tenant01, 'Weekend getaway', 'tenant01'),
('Gift', 50.00, CURRENT_DATE - INTERVAL 7 DAY, 10, 2, @usd_tenant01, 'Birthday present', 'tenant01');

-- tenant01 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Paris Hotel', 200.00, CURRENT_DATE - INTERVAL 40 DAY, 9, 1, @eur_tenant01, 'Vacation in Europe', 'tenant01'),
('London Dinner', 75.00, CURRENT_DATE - INTERVAL 41 DAY, 3, 1, @gbp_tenant01, 'Restaurant in London', 'tenant01'),
('Rome Shopping', 150.00, CURRENT_DATE - INTERVAL 42 DAY, 7, 2, @eur_tenant01, 'Clothes shopping in Italy', 'tenant01'),
('Edinburgh Tour', 30.00, CURRENT_DATE - INTERVAL 43 DAY, 9, 2, @gbp_tenant01, 'City tour in Scotland', 'tenant01');

-- tenant02 expenses for Carlos Silva
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Aluguel Mensal', 2500.00, CURRENT_DATE - INTERVAL 1 DAY, 11, 3, @brl_tenant02, 'Aluguel do apartamento', 'tenant02'),
('Compras no Supermercado', 450.75, CURRENT_DATE - INTERVAL 2 DAY, 13, 3, @brl_tenant02, 'Compras da semana', 'tenant02'),
('Combustível', 200.50, CURRENT_DATE - INTERVAL 3 DAY, 12, 3, @brl_tenant02, 'Abastecimento do carro', 'tenant02'),
('Conta de Internet', 120.00, CURRENT_DATE - INTERVAL 4 DAY, 14, 3, @brl_tenant02, 'Internet mensal', 'tenant02'),
('Ingressos Cinema', 60.00, CURRENT_DATE - INTERVAL 5 DAY, 15, 3, @brl_tenant02, 'Filme de fim de semana', 'tenant02'),
('Consulta Médica', 250.00, CURRENT_DATE - INTERVAL 10 DAY, 16, 3, @brl_tenant02, 'Check-up anual', 'tenant02'),
('Tênis Novo', 350.99, CURRENT_DATE - INTERVAL 15 DAY, 17, 3, @brl_tenant02, 'Tênis para corrida', 'tenant02'),
('Curso Online', 500.00, CURRENT_DATE - INTERVAL 20 DAY, 18, 3, @brl_tenant02, 'Curso de programação', 'tenant02'),
('Passagens Aéreas', 1200.00, CURRENT_DATE - INTERVAL 30 DAY, 19, 3, @brl_tenant02, 'Viagem de férias', 'tenant02'),
('Material de Escritório', 75.25, CURRENT_DATE - INTERVAL 7 DAY, 20, 3, @brl_tenant02, 'Cadernos e canetas', 'tenant02');

-- tenant02 expenses for Maria Santos
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Aluguel', 1800.00, CURRENT_DATE - INTERVAL 1 DAY, 11, 4, @brl_tenant02, 'Aluguel mensal', 'tenant02'),
('Mercado', 320.30, CURRENT_DATE - INTERVAL 2 DAY, 13, 4, @brl_tenant02, 'Comida para a semana', 'tenant02'),
('Uber', 150.45, CURRENT_DATE - INTERVAL 3 DAY, 12, 4, @brl_tenant02, 'Deslocamento para o trabalho', 'tenant02'),
('Conta de Luz', 200.20, CURRENT_DATE - INTERVAL 4 DAY, 14, 4, @brl_tenant02, 'Eletricidade mensal', 'tenant02'),
('Assinatura Netflix', 55.99, CURRENT_DATE - INTERVAL 5 DAY, 15, 4, @brl_tenant02, 'Assinatura mensal', 'tenant02'),
('Farmácia', 120.75, CURRENT_DATE - INTERVAL 10 DAY, 16, 4, @brl_tenant02, 'Medicamentos', 'tenant02'),
('Roupas', 450.50, CURRENT_DATE - INTERVAL 15 DAY, 17, 4, @brl_tenant02, 'Roupas novas para o trabalho', 'tenant02'),
('Livros', 180.00, CURRENT_DATE - INTERVAL 20 DAY, 18, 4, @brl_tenant02, 'Desenvolvimento profissional', 'tenant02'),
('Reserva de Hotel', 800.00, CURRENT_DATE - INTERVAL 30 DAY, 19, 4, @brl_tenant02, 'Fim de semana', 'tenant02'),
('Presente', 150.00, CURRENT_DATE - INTERVAL 7 DAY, 20, 4, @brl_tenant02, 'Presente de aniversário', 'tenant02');

-- tenant02 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Hotel em Nova York', 300.00, CURRENT_DATE - INTERVAL 40 DAY, 19, 3, @usd_tenant02, 'Viagem aos EUA', 'tenant02'),
('Jantar em Paris', 100.00, CURRENT_DATE - INTERVAL 41 DAY, 13, 3, @eur_tenant02, 'Restaurante na França', 'tenant02'),
('Compras em Miami', 250.00, CURRENT_DATE - INTERVAL 42 DAY, 17, 4, @usd_tenant02, 'Shopping nos EUA', 'tenant02'),
('Tour em Lisboa', 80.00, CURRENT_DATE - INTERVAL 43 DAY, 19, 4, @eur_tenant02, 'City tour em Portugal', 'tenant02');

-- tenant03 expenses for Takashi Yamamoto
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('家賃', 120000.00, CURRENT_DATE - INTERVAL 1 DAY, 21, 5, @jpy_tenant03, 'アパートの家賃', 'tenant03'),
('食料品', 8500.75, CURRENT_DATE - INTERVAL 2 DAY, 23, 5, @jpy_tenant03, '週間の食料品', 'tenant03'),
('ガソリン', 5000.50, CURRENT_DATE - INTERVAL 3 DAY, 22, 5, @jpy_tenant03, '車の給油', 'tenant03'),
('インターネット料金', 6500.00, CURRENT_DATE - INTERVAL 4 DAY, 24, 5, @jpy_tenant03, '月間インターネット', 'tenant03'),
('映画チケット', 3000.00, CURRENT_DATE - INTERVAL 5 DAY, 25, 5, @jpy_tenant03, '週末の映画', 'tenant03'),
('医師の診察', 12000.00, CURRENT_DATE - INTERVAL 10 DAY, 26, 5, @jpy_tenant03, '年次健康診断', 'tenant03'),
('新しい靴', 9000.99, CURRENT_DATE - INTERVAL 15 DAY, 27, 5, @jpy_tenant03, 'ランニングシューズ', 'tenant03'),
('オンラインコース', 20000.00, CURRENT_DATE - INTERVAL 20 DAY, 28, 5, @jpy_tenant03, 'プログラミングコース', 'tenant03'),
('航空券', 45000.00, CURRENT_DATE - INTERVAL 30 DAY, 29, 5, @jpy_tenant03, '休暇の飛行機', 'tenant03'),
('事務用品', 3500.25, CURRENT_DATE - INTERVAL 7 DAY, 30, 5, @jpy_tenant03, 'ノートとペン', 'tenant03');

-- tenant03 expenses for Yuki Tanaka
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('アパート家賃', 95000.00, CURRENT_DATE - INTERVAL 1 DAY, 21, 6, @jpy_tenant03, '月間家賃', 'tenant03'),
('スーパーマーケット', 6500.30, CURRENT_DATE - INTERVAL 2 DAY, 23, 6, @jpy_tenant03, '週の食料', 'tenant03'),
('タクシー', 3200.45, CURRENT_DATE - INTERVAL 3 DAY, 22, 6, @jpy_tenant03, '通勤', 'tenant03'),
('電気代', 7800.20, CURRENT_DATE - INTERVAL 4 DAY, 24, 6, @jpy_tenant03, '月間電気料金', 'tenant03'),
('Netflixサブスクリプション', 1599.99, CURRENT_DATE - INTERVAL 5 DAY, 25, 6, @jpy_tenant03, '月間サブスクリプション', 'tenant03'),
('薬局', 4500.75, CURRENT_DATE - INTERVAL 10 DAY, 26, 6, @jpy_tenant03, '薬', 'tenant03'),
('衣類', 12000.50, CURRENT_DATE - INTERVAL 15 DAY, 27, 6, @jpy_tenant03, '新しい仕事着', 'tenant03'),
('書籍', 5500.00, CURRENT_DATE - INTERVAL 20 DAY, 28, 6, @jpy_tenant03, '専門能力開発', 'tenant03'),
('ホテル予約', 35000.00, CURRENT_DATE - INTERVAL 30 DAY, 29, 6, @jpy_tenant03, '週末旅行', 'tenant03'),
('ギフト', 5000.00, CURRENT_DATE - INTERVAL 7 DAY, 30, 6, @jpy_tenant03, '誕生日プレゼント', 'tenant03');

-- tenant03 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('ニューヨークホテル', 300.00, CURRENT_DATE - INTERVAL 40 DAY, 29, 5, @usd_tenant03, 'アメリカ旅行', 'tenant03'),
('パリディナー', 100.00, CURRENT_DATE - INTERVAL 41 DAY, 23, 5, @eur_tenant03, 'フランスのレストラン', 'tenant03'),
('ロサンゼルスショッピング', 250.00, CURRENT_DATE - INTERVAL 42 DAY, 27, 6, @usd_tenant03, 'アメリカでの買い物', 'tenant03'),
('ローマツアー', 80.00, CURRENT_DATE - INTERVAL 43 DAY, 29, 6, @eur_tenant03, 'イタリアの都市ツアー', 'tenant03');

-- =============================================
-- INCOMES
-- =============================================

-- tenant01 incomes for John Doe
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salary', 3500.00, CURRENT_DATE - INTERVAL 1 DAY, 1, @usd_tenant01, 'ABC Company', 'Monthly salary', 'tenant01'),
('Freelance Work', 500.00, CURRENT_DATE - INTERVAL 10 DAY, 1, @usd_tenant01, 'XYZ Client', 'Website development', 'tenant01'),
('Dividend', 120.00, CURRENT_DATE - INTERVAL 15 DAY, 1, @usd_tenant01, 'Stock Investment', 'Quarterly dividend', 'tenant01'),
('Tax Refund', 750.00, CURRENT_DATE - INTERVAL 45 DAY, 1, @usd_tenant01, 'IRS', 'Annual tax refund', 'tenant01'),
('Gift', 200.00, CURRENT_DATE - INTERVAL 60 DAY, 1, @usd_tenant01, 'Family', 'Birthday gift', 'tenant01');

-- tenant01 incomes for Jane Smith
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salary', 4200.00, CURRENT_DATE - INTERVAL 1 DAY, 2, @usd_tenant01, 'DEF Corporation', 'Monthly salary', 'tenant01'),
('Side Project', 350.00, CURRENT_DATE - INTERVAL 12 DAY, 2, @usd_tenant01, 'Personal Client', 'Logo design', 'tenant01'),
('Interest', 85.00, CURRENT_DATE - INTERVAL 20 DAY, 2, @usd_tenant01, 'Savings Account', 'Monthly interest', 'tenant01'),
('Bonus', 1000.00, CURRENT_DATE - INTERVAL 90 DAY, 2, @usd_tenant01, 'DEF Corporation', 'Performance bonus', 'tenant01'),
('Rent Income', 800.00, CURRENT_DATE - INTERVAL 5 DAY, 2, @usd_tenant01, 'Property', 'Rental property income', 'tenant01');

-- tenant01 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Consulting Fee', 500.00, CURRENT_DATE - INTERVAL 25 DAY, 1, @eur_tenant01, 'European Client', 'Remote consulting', 'tenant01'),
('Royalties', 200.00, CURRENT_DATE - INTERVAL 35 DAY, 2, @gbp_tenant01, 'UK Publisher', 'Book royalties', 'tenant01');

-- tenant02 incomes for Carlos Silva
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salário', 8500.00, CURRENT_DATE - INTERVAL 1 DAY, 3, @brl_tenant02, 'Empresa XYZ', 'Salário mensal', 'tenant02'),
('Trabalho Freelance', 2000.00, CURRENT_DATE - INTERVAL 10 DAY, 3, @brl_tenant02, 'Cliente ABC', 'Desenvolvimento de site', 'tenant02'),
('Dividendos', 500.00, CURRENT_DATE - INTERVAL 15 DAY, 3, @brl_tenant02, 'Investimento em Ações', 'Dividendo trimestral', 'tenant02'),
('Restituição de Imposto', 3000.00, CURRENT_DATE - INTERVAL 45 DAY, 3, @brl_tenant02, 'Receita Federal', 'Restituição anual', 'tenant02'),
('Presente', 500.00, CURRENT_DATE - INTERVAL 60 DAY, 3, @brl_tenant02, 'Família', 'Presente de aniversário', 'tenant02');

-- tenant02 incomes for Maria Santos
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salário', 9500.00, CURRENT_DATE - INTERVAL 1 DAY, 4, @brl_tenant02, 'Corporação ABC', 'Salário mensal', 'tenant02'),
('Projeto Paralelo', 1500.00, CURRENT_DATE - INTERVAL 12 DAY, 4, @brl_tenant02, 'Cliente Pessoal', 'Design de logo', 'tenant02'),
('Juros', 350.00, CURRENT_DATE - INTERVAL 20 DAY, 4, @brl_tenant02, 'Conta Poupança', 'Juros mensais', 'tenant02'),
('Bônus', 4000.00, CURRENT_DATE - INTERVAL 90 DAY, 4, @brl_tenant02, 'Corporação ABC', 'Bônus de desempenho', 'tenant02'),
('Renda de Aluguel', 2500.00, CURRENT_DATE - INTERVAL 5 DAY, 4, @brl_tenant02, 'Propriedade', 'Renda de imóvel alugado', 'tenant02');

-- tenant02 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Taxa de Consultoria', 1000.00, CURRENT_DATE - INTERVAL 25 DAY, 3, @usd_tenant02, 'Cliente Americano', 'Consultoria remota', 'tenant02'),
('Royalties', 800.00, CURRENT_DATE - INTERVAL 35 DAY, 4, @eur_tenant02, 'Editora Europeia', 'Royalties de livro', 'tenant02');

-- tenant03 incomes for Takashi Yamamoto
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('給料', 350000.00, CURRENT_DATE - INTERVAL 1 DAY, 5, @jpy_tenant03, '株式会社ABC', '月給', 'tenant03'),
('フリーランス', 50000.00, CURRENT_DATE - INTERVAL 10 DAY, 5, @jpy_tenant03, 'クライアントXYZ', 'ウェブサイト開発', 'tenant03'),
('配当金', 12000.00, CURRENT_DATE - INTERVAL 15 DAY, 5, @jpy_tenant03, '株式投資', '四半期配当', 'tenant03'),
('税金還付', 75000.00, CURRENT_DATE - INTERVAL 45 DAY, 5, @jpy_tenant03, '国税庁', '年間税金還付', 'tenant03'),
('ギフト', 20000.00, CURRENT_DATE - INTERVAL 60 DAY, 5, @jpy_tenant03, '家族', '誕生日プレゼント', 'tenant03');

-- tenant03 incomes for Yuki Tanaka
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('給料', 420000.00, CURRENT_DATE - INTERVAL 1 DAY, 6, @jpy_tenant03, 'DEF株式会社', '月給', 'tenant03'),
('副業', 35000.00, CURRENT_DATE - INTERVAL 12 DAY, 6, @jpy_tenant03, '個人クライアント', 'ロゴデザイン', 'tenant03'),
('利子', 8500.00, CURRENT_DATE - INTERVAL 20 DAY, 6, @jpy_tenant03, '普通預金', '月間利子', 'tenant03'),
('ボーナス', 100000.00, CURRENT_DATE - INTERVAL 90 DAY, 6, @jpy_tenant03, 'DEF株式会社', '業績ボーナス', 'tenant03'),
('賃貸収入', 80000.00, CURRENT_DATE - INTERVAL 5 DAY, 6, @jpy_tenant03, '不動産', '賃貸物件収入', 'tenant03');

-- tenant03 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('コンサルティング料', 1000.00, CURRENT_DATE - INTERVAL 25 DAY, 5, @usd_tenant03, 'アメリカのクライアント', 'リモートコンサルティング', 'tenant03'),
('ロイヤリティ', 800.00, CURRENT_DATE - INTERVAL 35 DAY, 6, @eur_tenant03, 'ヨーロッパの出版社', '書籍のロイヤリティ', 'tenant03');