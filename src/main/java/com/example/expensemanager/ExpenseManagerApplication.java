package com.example.expensemanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação principal do Expense Manager.
 * 
 * <p>O Expense Manager é um sistema de gerenciamento financeiro pessoal multi-tenant
 * que permite aos usuários controlar suas despesas e receitas, categorizar transações,
 * gerar relatórios e acompanhar seu orçamento em diferentes moedas.</p>
 * 
 * <p>A aplicação suporta múltiplos inquilinos (tenants), permitindo que diferentes
 * organizações ou grupos de usuários utilizem a mesma instância do sistema com
 * isolamento completo de dados.</p>
 * 
 * <p>Principais funcionalidades de negócio:</p>
 * <ul>
 *   <li>Gerenciamento de despesas e receitas</li>
 *   <li>Categorização de transações</li>
 *   <li>Relatórios financeiros</li>
 *   <li>Suporte a múltiplas moedas</li>
 *   <li>Isolamento de dados por tenant</li>
 *   <li>Internacionalização (i18n)</li>
 * </ul>
 */
@SpringBootApplication
public class ExpenseManagerApplication {

    /**
     * Método principal que inicia a aplicação Spring Boot.
     * 
     * @param args argumentos de linha de comando
     */
    public static void main(String[] args) {
        SpringApplication.run(ExpenseManagerApplication.class, args);
    }
}