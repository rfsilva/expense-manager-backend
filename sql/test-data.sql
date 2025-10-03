-- Test data for expense manager application with multi-tenancy support
-- This script creates test data for three tenants: tenant01, tenant02, and tenant03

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
-- EXCHANGE RATES
-- =============================================

-- tenant01 exchange rates
INSERT INTO exchange_rates (from_currency_id, to_currency_id, rate, date, tenant_id) VALUES 
(1, 2, 0.85, CURRENT_DATE, 'tenant01'),
(1, 3, 0.75, CURRENT_DATE, 'tenant01'),
(2, 1, 1.18, CURRENT_DATE, 'tenant01'),
(2, 3, 0.88, CURRENT_DATE, 'tenant01'),
(3, 1, 1.33, CURRENT_DATE, 'tenant01'),
(3, 2, 1.14, CURRENT_DATE, 'tenant01');

-- tenant02 exchange rates
INSERT INTO exchange_rates (from_currency_id, to_currency_id, rate, date, tenant_id) VALUES 
(4, 5, 0.20, CURRENT_DATE, 'tenant02'),
(4, 6, 0.17, CURRENT_DATE, 'tenant02'),
(5, 4, 5.00, CURRENT_DATE, 'tenant02'),
(5, 6, 0.85, CURRENT_DATE, 'tenant02'),
(6, 4, 5.88, CURRENT_DATE, 'tenant02'),
(6, 5, 1.18, CURRENT_DATE, 'tenant02');

-- tenant03 exchange rates
INSERT INTO exchange_rates (from_currency_id, to_currency_id, rate, date, tenant_id) VALUES 
(7, 8, 0.0091, CURRENT_DATE, 'tenant03'),
(7, 9, 0.0077, CURRENT_DATE, 'tenant03'),
(8, 7, 110.0, CURRENT_DATE, 'tenant03'),
(8, 9, 0.85, CURRENT_DATE, 'tenant03'),
(9, 7, 129.4, CURRENT_DATE, 'tenant03'),
(9, 8, 1.18, CURRENT_DATE, 'tenant03');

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
-- EXPENSES
-- =============================================

-- tenant01 expenses for John Doe
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Monthly Rent', 1200.00, CURRENT_DATE - INTERVAL '1 day', 1, 1, 1, 'Apartment rent', 'tenant01'),
('Grocery Shopping', 85.75, CURRENT_DATE - INTERVAL '2 day', 3, 1, 1, 'Weekly groceries', 'tenant01'),
('Gas', 45.50, CURRENT_DATE - INTERVAL '3 day', 2, 1, 1, 'Car refuel', 'tenant01'),
('Internet Bill', 65.00, CURRENT_DATE - INTERVAL '4 day', 4, 1, 1, 'Monthly internet', 'tenant01'),
('Movie Tickets', 25.00, CURRENT_DATE - INTERVAL '5 day', 5, 1, 1, 'Weekend movie', 'tenant01'),
('Doctor Visit', 120.00, CURRENT_DATE - INTERVAL '10 day', 6, 1, 1, 'Annual checkup', 'tenant01'),
('New Shoes', 89.99, CURRENT_DATE - INTERVAL '15 day', 7, 1, 1, 'Running shoes', 'tenant01'),
('Online Course', 199.00, CURRENT_DATE - INTERVAL '20 day', 8, 1, 1, 'Programming course', 'tenant01'),
('Flight Tickets', 450.00, CURRENT_DATE - INTERVAL '30 day', 9, 1, 1, 'Vacation flight', 'tenant01'),
('Office Supplies', 35.25, CURRENT_DATE - INTERVAL '7 day', 10, 1, 1, 'Notebooks and pens', 'tenant01');

-- tenant01 expenses for Jane Smith
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Apartment Rent', 950.00, CURRENT_DATE - INTERVAL '1 day', 1, 2, 1, 'Monthly rent', 'tenant01'),
('Supermarket', 65.30, CURRENT_DATE - INTERVAL '2 day', 3, 2, 1, 'Food for the week', 'tenant01'),
('Uber Rides', 32.45, CURRENT_DATE - INTERVAL '3 day', 2, 2, 1, 'Work commute', 'tenant01'),
('Electricity Bill', 78.20, CURRENT_DATE - INTERVAL '4 day', 4, 2, 1, 'Monthly electricity', 'tenant01'),
('Netflix Subscription', 15.99, CURRENT_DATE - INTERVAL '5 day', 5, 2, 1, 'Monthly subscription', 'tenant01'),
('Pharmacy', 45.75, CURRENT_DATE - INTERVAL '10 day', 6, 2, 1, 'Medications', 'tenant01'),
('Clothing', 120.50, CURRENT_DATE - INTERVAL '15 day', 7, 2, 1, 'New work clothes', 'tenant01'),
('Books', 55.00, CURRENT_DATE - INTERVAL '20 day', 8, 2, 1, 'Professional development', 'tenant01'),
('Hotel Booking', 350.00, CURRENT_DATE - INTERVAL '30 day', 9, 2, 1, 'Weekend getaway', 'tenant01'),
('Gift', 50.00, CURRENT_DATE - INTERVAL '7 day', 10, 2, 1, 'Birthday present', 'tenant01');

-- tenant01 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Paris Hotel', 200.00, CURRENT_DATE - INTERVAL '40 day', 9, 1, 2, 'Vacation in Europe', 'tenant01'),
('London Dinner', 75.00, CURRENT_DATE - INTERVAL '41 day', 3, 1, 3, 'Restaurant in London', 'tenant01'),
('Rome Shopping', 150.00, CURRENT_DATE - INTERVAL '42 day', 7, 2, 2, 'Clothes shopping in Italy', 'tenant01'),
('Edinburgh Tour', 30.00, CURRENT_DATE - INTERVAL '43 day', 9, 2, 3, 'City tour in Scotland', 'tenant01');

-- tenant02 expenses for Carlos Silva
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Aluguel Mensal', 2500.00, CURRENT_DATE - INTERVAL '1 day', 11, 3, 4, 'Aluguel do apartamento', 'tenant02'),
('Compras no Supermercado', 450.75, CURRENT_DATE - INTERVAL '2 day', 13, 3, 4, 'Compras da semana', 'tenant02'),
('Combustível', 200.50, CURRENT_DATE - INTERVAL '3 day', 12, 3, 4, 'Abastecimento do carro', 'tenant02'),
('Conta de Internet', 120.00, CURRENT_DATE - INTERVAL '4 day', 14, 3, 4, 'Internet mensal', 'tenant02'),
('Ingressos Cinema', 60.00, CURRENT_DATE - INTERVAL '5 day', 15, 3, 4, 'Filme de fim de semana', 'tenant02'),
('Consulta Médica', 250.00, CURRENT_DATE - INTERVAL '10 day', 16, 3, 4, 'Check-up anual', 'tenant02'),
('Tênis Novo', 350.99, CURRENT_DATE - INTERVAL '15 day', 17, 3, 4, 'Tênis para corrida', 'tenant02'),
('Curso Online', 500.00, CURRENT_DATE - INTERVAL '20 day', 18, 3, 4, 'Curso de programação', 'tenant02'),
('Passagens Aéreas', 1200.00, CURRENT_DATE - INTERVAL '30 day', 19, 3, 4, 'Viagem de férias', 'tenant02'),
('Material de Escritório', 75.25, CURRENT_DATE - INTERVAL '7 day', 20, 3, 4, 'Cadernos e canetas', 'tenant02');

-- tenant02 expenses for Maria Santos
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Aluguel', 1800.00, CURRENT_DATE - INTERVAL '1 day', 11, 4, 4, 'Aluguel mensal', 'tenant02'),
('Mercado', 320.30, CURRENT_DATE - INTERVAL '2 day', 13, 4, 4, 'Comida para a semana', 'tenant02'),
('Uber', 150.45, CURRENT_DATE - INTERVAL '3 day', 12, 4, 4, 'Deslocamento para o trabalho', 'tenant02'),
('Conta de Luz', 200.20, CURRENT_DATE - INTERVAL '4 day', 14, 4, 4, 'Eletricidade mensal', 'tenant02'),
('Assinatura Netflix', 55.99, CURRENT_DATE - INTERVAL '5 day', 15, 4, 4, 'Assinatura mensal', 'tenant02'),
('Farmácia', 120.75, CURRENT_DATE - INTERVAL '10 day', 16, 4, 4, 'Medicamentos', 'tenant02'),
('Roupas', 450.50, CURRENT_DATE - INTERVAL '15 day', 17, 4, 4, 'Roupas novas para o trabalho', 'tenant02'),
('Livros', 180.00, CURRENT_DATE - INTERVAL '20 day', 18, 4, 4, 'Desenvolvimento profissional', 'tenant02'),
('Reserva de Hotel', 800.00, CURRENT_DATE - INTERVAL '30 day', 19, 4, 4, 'Fim de semana', 'tenant02'),
('Presente', 150.00, CURRENT_DATE - INTERVAL '7 day', 20, 4, 4, 'Presente de aniversário', 'tenant02');

-- tenant02 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('Hotel em Nova York', 300.00, CURRENT_DATE - INTERVAL '40 day', 19, 3, 5, 'Viagem aos EUA', 'tenant02'),
('Jantar em Paris', 100.00, CURRENT_DATE - INTERVAL '41 day', 13, 3, 6, 'Restaurante na França', 'tenant02'),
('Compras em Miami', 250.00, CURRENT_DATE - INTERVAL '42 day', 17, 4, 5, 'Shopping nos EUA', 'tenant02'),
('Tour em Lisboa', 80.00, CURRENT_DATE - INTERVAL '43 day', 19, 4, 6, 'City tour em Portugal', 'tenant02');

-- tenant03 expenses for Takashi Yamamoto
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('家賃', 120000.00, CURRENT_DATE - INTERVAL '1 day', 21, 5, 7, 'アパートの家賃', 'tenant03'),
('食料品', 8500.75, CURRENT_DATE - INTERVAL '2 day', 23, 5, 7, '週間の食料品', 'tenant03'),
('ガソリン', 5000.50, CURRENT_DATE - INTERVAL '3 day', 22, 5, 7, '車の給油', 'tenant03'),
('インターネット料金', 6500.00, CURRENT_DATE - INTERVAL '4 day', 24, 5, 7, '月間インターネット', 'tenant03'),
('映画チケット', 3000.00, CURRENT_DATE - INTERVAL '5 day', 25, 5, 7, '週末の映画', 'tenant03'),
('医師の診察', 12000.00, CURRENT_DATE - INTERVAL '10 day', 26, 5, 7, '年次健康診断', 'tenant03'),
('新しい靴', 9000.99, CURRENT_DATE - INTERVAL '15 day', 27, 5, 7, 'ランニングシューズ', 'tenant03'),
('オンラインコース', 20000.00, CURRENT_DATE - INTERVAL '20 day', 28, 5, 7, 'プログラミングコース', 'tenant03'),
('航空券', 45000.00, CURRENT_DATE - INTERVAL '30 day', 29, 5, 7, '休暇の飛行機', 'tenant03'),
('事務用品', 3500.25, CURRENT_DATE - INTERVAL '7 day', 30, 5, 7, 'ノートとペン', 'tenant03');

-- tenant03 expenses for Yuki Tanaka
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('アパート家賃', 95000.00, CURRENT_DATE - INTERVAL '1 day', 21, 6, 7, '月間家賃', 'tenant03'),
('スーパーマーケット', 6500.30, CURRENT_DATE - INTERVAL '2 day', 23, 6, 7, '週の食料', 'tenant03'),
('タクシー', 3200.45, CURRENT_DATE - INTERVAL '3 day', 22, 6, 7, '通勤', 'tenant03'),
('電気代', 7800.20, CURRENT_DATE - INTERVAL '4 day', 24, 6, 7, '月間電気料金', 'tenant03'),
('Netflixサブスクリプション', 1599.99, CURRENT_DATE - INTERVAL '5 day', 25, 6, 7, '月間サブスクリプション', 'tenant03'),
('薬局', 4500.75, CURRENT_DATE - INTERVAL '10 day', 26, 6, 7, '薬', 'tenant03'),
('衣類', 12000.50, CURRENT_DATE - INTERVAL '15 day', 27, 6, 7, '新しい仕事着', 'tenant03'),
('書籍', 5500.00, CURRENT_DATE - INTERVAL '20 day', 28, 6, 7, '専門能力開発', 'tenant03'),
('ホテル予約', 35000.00, CURRENT_DATE - INTERVAL '30 day', 29, 6, 7, '週末旅行', 'tenant03'),
('ギフト', 5000.00, CURRENT_DATE - INTERVAL '7 day', 30, 6, 7, '誕生日プレゼント', 'tenant03');

-- tenant03 expenses in different currencies
INSERT INTO expenses (description, amount, date, category_id, user_id, currency_id, notes, tenant_id) VALUES 
('ニューヨークホテル', 300.00, CURRENT_DATE - INTERVAL '40 day', 29, 5, 8, 'アメリカ旅行', 'tenant03'),
('パリディナー', 100.00, CURRENT_DATE - INTERVAL '41 day', 23, 5, 9, 'フランスのレストラン', 'tenant03'),
('ロサンゼルスショッピング', 250.00, CURRENT_DATE - INTERVAL '42 day', 27, 6, 8, 'アメリカでの買い物', 'tenant03'),
('ローマツアー', 80.00, CURRENT_DATE - INTERVAL '43 day', 29, 6, 9, 'イタリアの都市ツアー', 'tenant03');

-- =============================================
-- INCOMES
-- =============================================

-- tenant01 incomes for John Doe
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salary', 3500.00, CURRENT_DATE - INTERVAL '1 day', 1, 1, 'ABC Company', 'Monthly salary', 'tenant01'),
('Freelance Work', 500.00, CURRENT_DATE - INTERVAL '10 day', 1, 1, 'XYZ Client', 'Website development', 'tenant01'),
('Dividend', 120.00, CURRENT_DATE - INTERVAL '15 day', 1, 1, 'Stock Investment', 'Quarterly dividend', 'tenant01'),
('Tax Refund', 750.00, CURRENT_DATE - INTERVAL '45 day', 1, 1, 'IRS', 'Annual tax refund', 'tenant01'),
('Gift', 200.00, CURRENT_DATE - INTERVAL '60 day', 1, 1, 'Family', 'Birthday gift', 'tenant01');

-- tenant01 incomes for Jane Smith
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salary', 4200.00, CURRENT_DATE - INTERVAL '1 day', 2, 1, 'DEF Corporation', 'Monthly salary', 'tenant01'),
('Side Project', 350.00, CURRENT_DATE - INTERVAL '12 day', 2, 1, 'Personal Client', 'Logo design', 'tenant01'),
('Interest', 85.00, CURRENT_DATE - INTERVAL '20 day', 2, 1, 'Savings Account', 'Monthly interest', 'tenant01'),
('Bonus', 1000.00, CURRENT_DATE - INTERVAL '90 day', 2, 1, 'DEF Corporation', 'Performance bonus', 'tenant01'),
('Rent Income', 800.00, CURRENT_DATE - INTERVAL '5 day', 2, 1, 'Property', 'Rental property income', 'tenant01');

-- tenant01 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Consulting Fee', 500.00, CURRENT_DATE - INTERVAL '25 day', 1, 2, 'European Client', 'Remote consulting', 'tenant01'),
('Royalties', 200.00, CURRENT_DATE - INTERVAL '35 day', 2, 3, 'UK Publisher', 'Book royalties', 'tenant01');

-- tenant02 incomes for Carlos Silva
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salário', 8500.00, CURRENT_DATE - INTERVAL '1 day', 3, 4, 'Empresa XYZ', 'Salário mensal', 'tenant02'),
('Trabalho Freelance', 2000.00, CURRENT_DATE - INTERVAL '10 day', 3, 4, 'Cliente ABC', 'Desenvolvimento de site', 'tenant02'),
('Dividendos', 500.00, CURRENT_DATE - INTERVAL '15 day', 3, 4, 'Investimento em Ações', 'Dividendo trimestral', 'tenant02'),
('Restituição de Imposto', 3000.00, CURRENT_DATE - INTERVAL '45 day', 3, 4, 'Receita Federal', 'Restituição anual', 'tenant02'),
('Presente', 500.00, CURRENT_DATE - INTERVAL '60 day', 3, 4, 'Família', 'Presente de aniversário', 'tenant02');

-- tenant02 incomes for Maria Santos
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Salário', 9500.00, CURRENT_DATE - INTERVAL '1 day', 4, 4, 'Corporação ABC', 'Salário mensal', 'tenant02'),
('Projeto Paralelo', 1500.00, CURRENT_DATE - INTERVAL '12 day', 4, 4, 'Cliente Pessoal', 'Design de logo', 'tenant02'),
('Juros', 350.00, CURRENT_DATE - INTERVAL '20 day', 4, 4, 'Conta Poupança', 'Juros mensais', 'tenant02'),
('Bônus', 4000.00, CURRENT_DATE - INTERVAL '90 day', 4, 4, 'Corporação ABC', 'Bônus de desempenho', 'tenant02'),
('Renda de Aluguel', 2500.00, CURRENT_DATE - INTERVAL '5 day', 4, 4, 'Propriedade', 'Renda de imóvel alugado', 'tenant02');

-- tenant02 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('Taxa de Consultoria', 1000.00, CURRENT_DATE - INTERVAL '25 day', 3, 5, 'Cliente Americano', 'Consultoria remota', 'tenant02'),
('Royalties', 800.00, CURRENT_DATE - INTERVAL '35 day', 4, 6, 'Editora Europeia', 'Royalties de livro', 'tenant02');

-- tenant03 incomes for Takashi Yamamoto
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('給料', 350000.00, CURRENT_DATE - INTERVAL '1 day', 5, 7, '株式会社ABC', '月給', 'tenant03'),
('フリーランス', 50000.00, CURRENT_DATE - INTERVAL '10 day', 5, 7, 'クライアントXYZ', 'ウェブサイト開発', 'tenant03'),
('配当金', 12000.00, CURRENT_DATE - INTERVAL '15 day', 5, 7, '株式投資', '四半期配当', 'tenant03'),
('税金還付', 75000.00, CURRENT_DATE - INTERVAL '45 day', 5, 7, '国税庁', '年間税金還付', 'tenant03'),
('ギフト', 20000.00, CURRENT_DATE - INTERVAL '60 day', 5, 7, '家族', '誕生日プレゼント', 'tenant03');

-- tenant03 incomes for Yuki Tanaka
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('給料', 420000.00, CURRENT_DATE - INTERVAL '1 day', 6, 7, 'DEF株式会社', '月給', 'tenant03'),
('副業', 35000.00, CURRENT_DATE - INTERVAL '12 day', 6, 7, '個人クライアント', 'ロゴデザイン', 'tenant03'),
('利子', 8500.00, CURRENT_DATE - INTERVAL '20 day', 6, 7, '普通預金', '月間利子', 'tenant03'),
('ボーナス', 100000.00, CURRENT_DATE - INTERVAL '90 day', 6, 7, 'DEF株式会社', '業績ボーナス', 'tenant03'),
('賃貸収入', 80000.00, CURRENT_DATE - INTERVAL '5 day', 6, 7, '不動産', '賃貸物件収入', 'tenant03');

-- tenant03 incomes in different currencies
INSERT INTO incomes (description, amount, date, user_id, currency_id, source, notes, tenant_id) VALUES 
('コンサルティング料', 1000.00, CURRENT_DATE - INTERVAL '25 day', 5, 8, 'アメリカのクライアント', 'リモートコンサルティング', 'tenant03'),
('ロイヤリティ', 800.00, CURRENT_DATE - INTERVAL '35 day', 6, 9, 'ヨーロッパの出版社', '書籍のロイヤリティ', 'tenant03');