package com.example.expensemanager.util;

import com.example.expensemanager.dto.*;
import com.example.expensemanager.entity.*;
import com.example.expensemanager.repository.*;
import com.example.expensemanager.service.*;
import com.example.expensemanager.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/**
 * Utility class to generate test data for the application.
 * This class is only active when the "test-data" profile is active.
 * 
 * To use this class, run the application with the following VM argument:
 * -Dspring.profiles.active=test-data
 */
@Component
@Profile("test-data")
public class TestDataGenerator implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Autowired
    private ExpenseRepository expenseRepository;
    
    @Autowired
    private IncomeRepository incomeRepository;
    
    @Autowired
    private CurrencyRepository currencyRepository;
    
    @Autowired
    private ExchangeRateRepository exchangeRateRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        System.out.println("Generating test data...");
        
        // Generate data for tenant01
        generateDataForTenant("tenant01");
        
        // Generate data for tenant02
        generateDataForTenant("tenant02");
        
        // Generate data for tenant03
        generateDataForTenant("tenant03");
        
        System.out.println("Test data generation completed!");
    }
    
    private void generateDataForTenant(String tenantId) {
        System.out.println("Generating data for tenant: " + tenantId);
        
        // Set the current tenant
        TenantContext.setCurrentTenant(tenantId);
        
        try {
            // Create currencies
            Map<String, Currency> currencies = createCurrencies(tenantId);
            
            // Create exchange rates
            createExchangeRates(currencies, tenantId);
            
            // Create users
            Map<String, User> users = createUsers(tenantId);
            
            // Create categories
            List<Category> categories = createCategories(tenantId);
            
            // Create expenses
            createExpenses(users, categories, currencies, tenantId);
            
            // Create incomes
            createIncomes(users, currencies, tenantId);
            
        } finally {
            // Clear the tenant context
            TenantContext.clear();
        }
    }
    
    private Map<String, Currency> createCurrencies(String tenantId) {
        Map<String, Currency> currencyMap = new HashMap<>();
        
        if ("tenant01".equals(tenantId)) {
            Currency usd = new Currency();
            usd.setCode("USD");
            usd.setName("US Dollar");
            usd.setSymbol("$");
            usd.setIsDefault(true);
            usd.setTenantId(tenantId);
            currencyMap.put("USD", currencyRepository.save(usd));
            
            Currency eur = new Currency();
            eur.setCode("EUR");
            eur.setName("Euro");
            eur.setSymbol("€");
            eur.setIsDefault(false);
            eur.setTenantId(tenantId);
            currencyMap.put("EUR", currencyRepository.save(eur));
            
            Currency gbp = new Currency();
            gbp.setCode("GBP");
            gbp.setName("British Pound");
            gbp.setSymbol("£");
            gbp.setIsDefault(false);
            gbp.setTenantId(tenantId);
            currencyMap.put("GBP", currencyRepository.save(gbp));
            
        } else if ("tenant02".equals(tenantId)) {
            Currency brl = new Currency();
            brl.setCode("BRL");
            brl.setName("Brazilian Real");
            brl.setSymbol("R$");
            brl.setIsDefault(true);
            brl.setTenantId(tenantId);
            currencyMap.put("BRL", currencyRepository.save(brl));
            
            Currency usd = new Currency();
            usd.setCode("USD");
            usd.setName("US Dollar");
            usd.setSymbol("$");
            usd.setIsDefault(false);
            usd.setTenantId(tenantId);
            currencyMap.put("USD", currencyRepository.save(usd));
            
            Currency eur = new Currency();
            eur.setCode("EUR");
            eur.setName("Euro");
            eur.setSymbol("€");
            eur.setIsDefault(false);
            eur.setTenantId(tenantId);
            currencyMap.put("EUR", currencyRepository.save(eur));
            
        } else if ("tenant03".equals(tenantId)) {
            Currency jpy = new Currency();
            jpy.setCode("JPY");
            jpy.setName("Japanese Yen");
            jpy.setSymbol("¥");
            jpy.setIsDefault(true);
            jpy.setTenantId(tenantId);
            currencyMap.put("JPY", currencyRepository.save(jpy));
            
            Currency usd = new Currency();
            usd.setCode("USD");
            usd.setName("US Dollar");
            usd.setSymbol("$");
            usd.setIsDefault(false);
            usd.setTenantId(tenantId);
            currencyMap.put("USD", currencyRepository.save(usd));
            
            Currency eur = new Currency();
            eur.setCode("EUR");
            eur.setName("Euro");
            eur.setSymbol("€");
            eur.setIsDefault(false);
            eur.setTenantId(tenantId);
            currencyMap.put("EUR", currencyRepository.save(eur));
        }
        
        return currencyMap;
    }
    
    private void createExchangeRates(Map<String, Currency> currencies, String tenantId) {
        if ("tenant01".equals(tenantId)) {
            createExchangeRate(currencies.get("USD"), currencies.get("EUR"), 0.85, tenantId);
            createExchangeRate(currencies.get("USD"), currencies.get("GBP"), 0.75, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("USD"), 1.18, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("GBP"), 0.88, tenantId);
            createExchangeRate(currencies.get("GBP"), currencies.get("USD"), 1.33, tenantId);
            createExchangeRate(currencies.get("GBP"), currencies.get("EUR"), 1.14, tenantId);
            
        } else if ("tenant02".equals(tenantId)) {
            createExchangeRate(currencies.get("BRL"), currencies.get("USD"), 0.20, tenantId);
            createExchangeRate(currencies.get("BRL"), currencies.get("EUR"), 0.17, tenantId);
            createExchangeRate(currencies.get("USD"), currencies.get("BRL"), 5.00, tenantId);
            createExchangeRate(currencies.get("USD"), currencies.get("EUR"), 0.85, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("BRL"), 5.88, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("USD"), 1.18, tenantId);
            
        } else if ("tenant03".equals(tenantId)) {
            createExchangeRate(currencies.get("JPY"), currencies.get("USD"), 0.0091, tenantId);
            createExchangeRate(currencies.get("JPY"), currencies.get("EUR"), 0.0077, tenantId);
            createExchangeRate(currencies.get("USD"), currencies.get("JPY"), 110.0, tenantId);
            createExchangeRate(currencies.get("USD"), currencies.get("EUR"), 0.85, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("JPY"), 129.4, tenantId);
            createExchangeRate(currencies.get("EUR"), currencies.get("USD"), 1.18, tenantId);
        }
    }
    
    private void createExchangeRate(Currency fromCurrency, Currency toCurrency, double rate, String tenantId) {
        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setFromCurrency(fromCurrency);
        exchangeRate.setToCurrency(toCurrency);
        exchangeRate.setRate(BigDecimal.valueOf(rate));
        exchangeRate.setDate(LocalDate.now());
        exchangeRate.setTenantId(tenantId);
        exchangeRateRepository.save(exchangeRate);
    }
    
    private Map<String, User> createUsers(String tenantId) {
        Map<String, User> userMap = new HashMap<>();
        
        if ("tenant01".equals(tenantId)) {
            User john = createUser("John Doe", "john@tenant01.com", "password", tenantId);
            john.setRoles(new HashSet<>(Arrays.asList("ROLE_USER", "ROLE_ADMIN")));
            userMap.put("admin", userRepository.save(john));
            
            User jane = createUser("Jane Smith", "jane@tenant01.com", "password", tenantId);
            jane.setRoles(new HashSet<>(Collections.singletonList("ROLE_USER")));
            userMap.put("user", userRepository.save(jane));
            
        } else if ("tenant02".equals(tenantId)) {
            User carlos = createUser("Carlos Silva", "carlos@tenant02.com", "password", tenantId);
            carlos.setRoles(new HashSet<>(Arrays.asList("ROLE_USER", "ROLE_ADMIN")));
            userMap.put("admin", userRepository.save(carlos));
            
            User maria = createUser("Maria Santos", "maria@tenant02.com", "password", tenantId);
            maria.setRoles(new HashSet<>(Collections.singletonList("ROLE_USER")));
            userMap.put("user", userRepository.save(maria));
            
        } else if ("tenant03".equals(tenantId)) {
            User takashi = createUser("Takashi Yamamoto", "takashi@tenant03.com", "password", tenantId);
            takashi.setRoles(new HashSet<>(Arrays.asList("ROLE_USER", "ROLE_ADMIN")));
            userMap.put("admin", userRepository.save(takashi));
            
            User yuki = createUser("Yuki Tanaka", "yuki@tenant03.com", "password", tenantId);
            yuki.setRoles(new HashSet<>(Collections.singletonList("ROLE_USER")));
            userMap.put("user", userRepository.save(yuki));
        }
        
        return userMap;
    }
    
    private User createUser(String name, String email, String password, String tenantId) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setTenantId(tenantId);
        return user;
    }
    
    private List<Category> createCategories(String tenantId) {
        List<Category> categories = new ArrayList<>();
        
        if ("tenant01".equals(tenantId)) {
            categories.add(createCategory("Housing", "Rent, mortgage, repairs, etc.", tenantId));
            categories.add(createCategory("Transportation", "Car payments, gas, public transit, etc.", tenantId));
            categories.add(createCategory("Food", "Groceries, restaurants, etc.", tenantId));
            categories.add(createCategory("Utilities", "Electricity, water, internet, etc.", tenantId));
            categories.add(createCategory("Entertainment", "Movies, concerts, subscriptions, etc.", tenantId));
            categories.add(createCategory("Healthcare", "Insurance, medications, doctor visits, etc.", tenantId));
            categories.add(createCategory("Personal", "Clothing, haircuts, gym, etc.", tenantId));
            categories.add(createCategory("Education", "Tuition, books, courses, etc.", tenantId));
            categories.add(createCategory("Travel", "Flights, hotels, activities, etc.", tenantId));
            categories.add(createCategory("Miscellaneous", "Other expenses", tenantId));
            
        } else if ("tenant02".equals(tenantId)) {
            categories.add(createCategory("Moradia", "Aluguel, hipoteca, reparos, etc.", tenantId));
            categories.add(createCategory("Transporte", "Pagamentos de carro, gasolina, transporte público, etc.", tenantId));
            categories.add(createCategory("Alimentação", "Supermercado, restaurantes, etc.", tenantId));
            categories.add(createCategory("Serviços", "Eletricidade, água, internet, etc.", tenantId));
            categories.add(createCategory("Entretenimento", "Filmes, shows, assinaturas, etc.", tenantId));
            categories.add(createCategory("Saúde", "Seguro, medicamentos, consultas médicas, etc.", tenantId));
            categories.add(createCategory("Pessoal", "Roupas, cortes de cabelo, academia, etc.", tenantId));
            categories.add(createCategory("Educação", "Mensalidades, livros, cursos, etc.", tenantId));
            categories.add(createCategory("Viagem", "Voos, hotéis, atividades, etc.", tenantId));
            categories.add(createCategory("Diversos", "Outras despesas", tenantId));
            
        } else if ("tenant03".equals(tenantId)) {
            categories.add(createCategory("住宅", "家賃、住宅ローン、修理など", tenantId));
            categories.add(createCategory("交通", "車の支払い、ガソリン、公共交通機関など", tenantId));
            categories.add(createCategory("食品", "食料品、レストランなど", tenantId));
            categories.add(createCategory("公共料金", "電気、水道、インターネットなど", tenantId));
            categories.add(createCategory("娯楽", "映画、コンサート、サブスクリプションなど", tenantId));
            categories.add(createCategory("医療", "保険、薬、医師の診察など", tenantId));
            categories.add(createCategory("個人", "衣類、散髪、ジムなど", tenantId));
            categories.add(createCategory("教育", "授業料、書籍、コースなど", tenantId));
            categories.add(createCategory("旅行", "飛行機、ホテル、アクティビティなど", tenantId));
            categories.add(createCategory("その他", "その他の費用", tenantId));
        }
        
        return categories;
    }
    
    private Category createCategory(String name, String description, String tenantId) {
        Category category = new Category();
        category.setName(name);
        category.setDescription(description);
        category.setTenantId(tenantId);
        return categoryRepository.save(category);
    }
    
    private void createExpenses(Map<String, User> users, List<Category> categories, Map<String, Currency> currencies, String tenantId) {
        User admin = users.get("admin");
        User regularUser = users.get("user");
        
        // Default currency for each tenant
        Currency defaultCurrency = null;
        Currency foreignCurrency1 = null;
        Currency foreignCurrency2 = null;
        
        if ("tenant01".equals(tenantId)) {
            defaultCurrency = currencies.get("USD");
            foreignCurrency1 = currencies.get("EUR");
            foreignCurrency2 = currencies.get("GBP");
        } else if ("tenant02".equals(tenantId)) {
            defaultCurrency = currencies.get("BRL");
            foreignCurrency1 = currencies.get("USD");
            foreignCurrency2 = currencies.get("EUR");
        } else if ("tenant03".equals(tenantId)) {
            defaultCurrency = currencies.get("JPY");
            foreignCurrency1 = currencies.get("USD");
            foreignCurrency2 = currencies.get("EUR");
        }
        
        // Create expenses for admin user
        createExpense("Monthly Rent", getAmountForCurrency(1200.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(1), categories.get(0), admin, defaultCurrency, "Monthly housing expense", tenantId);
        
        createExpense("Grocery Shopping", getAmountForCurrency(85.75, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(2), categories.get(2), admin, defaultCurrency, "Weekly groceries", tenantId);
        
        createExpense("Transportation", getAmountForCurrency(45.50, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(3), categories.get(1), admin, defaultCurrency, "Gas/fuel", tenantId);
        
        createExpense("Internet Bill", getAmountForCurrency(65.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(4), categories.get(3), admin, defaultCurrency, "Monthly internet", tenantId);
        
        createExpense("Entertainment", getAmountForCurrency(25.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(5), categories.get(4), admin, defaultCurrency, "Movie tickets", tenantId);
        
        // Foreign currency expenses for admin
        createExpense("Foreign Purchase 1", getAmountForCurrency(200.00, foreignCurrency1.getCode()), 
                LocalDate.now().minusDays(10), categories.get(8), admin, foreignCurrency1, "Travel expense", tenantId);
        
        createExpense("Foreign Purchase 2", getAmountForCurrency(75.00, foreignCurrency2.getCode()), 
                LocalDate.now().minusDays(11), categories.get(8), admin, foreignCurrency2, "Travel expense", tenantId);
        
        // Create expenses for regular user
        createExpense("Rent Payment", getAmountForCurrency(950.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(1), categories.get(0), regularUser, defaultCurrency, "Monthly rent", tenantId);
        
        createExpense("Food Shopping", getAmountForCurrency(65.30, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(2), categories.get(2), regularUser, defaultCurrency, "Groceries", tenantId);
        
        createExpense("Commute", getAmountForCurrency(32.45, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(3), categories.get(1), regularUser, defaultCurrency, "Public transport", tenantId);
        
        createExpense("Electricity", getAmountForCurrency(78.20, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(4), categories.get(3), regularUser, defaultCurrency, "Monthly bill", tenantId);
        
        createExpense("Streaming Service", getAmountForCurrency(15.99, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(5), categories.get(4), regularUser, defaultCurrency, "Monthly subscription", tenantId);
        
        // Foreign currency expenses for regular user
        createExpense("Foreign Purchase 3", getAmountForCurrency(150.00, foreignCurrency1.getCode()), 
                LocalDate.now().minusDays(12), categories.get(8), regularUser, foreignCurrency1, "Travel expense", tenantId);
        
        createExpense("Foreign Purchase 4", getAmountForCurrency(30.00, foreignCurrency2.getCode()), 
                LocalDate.now().minusDays(13), categories.get(8), regularUser, foreignCurrency2, "Travel expense", tenantId);
    }
    
    private void createExpense(String description, BigDecimal amount, LocalDate date, Category category, 
                              User user, Currency currency, String notes, String tenantId) {
        Expense expense = new Expense();
        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setDate(date);
        expense.setCategory(category);
        expense.setUser(user);
        expense.setCurrency(currency);
        expense.setNotes(notes);
        expense.setTenantId(tenantId);
        expenseRepository.save(expense);
    }
    
    private void createIncomes(Map<String, User> users, Map<String, Currency> currencies, String tenantId) {
        User admin = users.get("admin");
        User regularUser = users.get("user");
        
        // Default currency for each tenant
        Currency defaultCurrency = null;
        Currency foreignCurrency1 = null;
        Currency foreignCurrency2 = null;
        
        if ("tenant01".equals(tenantId)) {
            defaultCurrency = currencies.get("USD");
            foreignCurrency1 = currencies.get("EUR");
            foreignCurrency2 = currencies.get("GBP");
        } else if ("tenant02".equals(tenantId)) {
            defaultCurrency = currencies.get("BRL");
            foreignCurrency1 = currencies.get("USD");
            foreignCurrency2 = currencies.get("EUR");
        } else if ("tenant03".equals(tenantId)) {
            defaultCurrency = currencies.get("JPY");
            foreignCurrency1 = currencies.get("USD");
            foreignCurrency2 = currencies.get("EUR");
        }
        
        // Create incomes for admin user
        createIncome("Salary", getAmountForCurrency(3500.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(1), admin, defaultCurrency, "Company", "Monthly salary", tenantId);
        
        createIncome("Freelance Work", getAmountForCurrency(500.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(10), admin, defaultCurrency, "Client", "Project payment", tenantId);
        
        createIncome("Dividend", getAmountForCurrency(120.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(15), admin, defaultCurrency, "Investment", "Stock dividend", tenantId);
        
        // Foreign currency incomes for admin
        createIncome("Foreign Income 1", getAmountForCurrency(500.00, foreignCurrency1.getCode()), 
                LocalDate.now().minusDays(20), admin, foreignCurrency1, "Foreign Client", "Consulting", tenantId);
        
        // Create incomes for regular user
        createIncome("Salary", getAmountForCurrency(4200.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(1), regularUser, defaultCurrency, "Employer", "Monthly salary", tenantId);
        
        createIncome("Side Project", getAmountForCurrency(350.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(12), regularUser, defaultCurrency, "Client", "Design work", tenantId);
        
        createIncome("Interest", getAmountForCurrency(85.00, defaultCurrency.getCode()), 
                LocalDate.now().minusDays(20), regularUser, defaultCurrency, "Bank", "Savings interest", tenantId);
        
        // Foreign currency incomes for regular user
        createIncome("Foreign Income 2", getAmountForCurrency(200.00, foreignCurrency2.getCode()), 
                LocalDate.now().minusDays(25), regularUser, foreignCurrency2, "Foreign Source", "Royalties", tenantId);
    }
    
    private void createIncome(String description, BigDecimal amount, LocalDate date, 
                             User user, Currency currency, String source, String notes, String tenantId) {
        Income income = new Income();
        income.setDescription(description);
        income.setAmount(amount);
        income.setDate(date);
        income.setUser(user);
        income.setCurrency(currency);
        income.setSource(source);
        income.setNotes(notes);
        income.setTenantId(tenantId);
        incomeRepository.save(income);
    }
    
    private BigDecimal getAmountForCurrency(double amount, String currencyCode) {
        // Adjust amount based on currency
        if ("JPY".equals(currencyCode)) {
            // Convert to JPY (roughly 110 JPY = 1 USD)
            return BigDecimal.valueOf(amount * 110);
        } else if ("BRL".equals(currencyCode)) {
            // Convert to BRL (roughly 5 BRL = 1 USD)
            return BigDecimal.valueOf(amount * 5);
        }
        // USD, EUR, GBP use similar scales
        return BigDecimal.valueOf(amount);
    }
}