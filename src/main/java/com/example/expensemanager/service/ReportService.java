package com.example.expensemanager.service;

import com.example.expensemanager.dto.BalanceDto;
import com.example.expensemanager.repository.ExpenseRepository;
import com.example.expensemanager.repository.IncomeRepository;
import com.example.expensemanager.security.UserPrincipal;
import com.example.expensemanager.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Serviço responsável pela geração de relatórios financeiros no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, os relatórios financeiros são ferramentas
 * essenciais para que os usuários possam analisar sua situação financeira, entender
 * seus padrões de gastos e receitas, e tomar decisões informadas sobre seu orçamento.</p>
 * 
 * <p>Este serviço fornece funcionalidades para calcular o saldo financeiro (diferença
 * entre receitas e despesas) em diferentes períodos de tempo, bem como gerar relatórios
 * mais detalhados que podem incluir:</p>
 * <ul>
 *   <li>Distribuição de despesas por categoria</li>
 *   <li>Evolução de receitas e despesas ao longo do tempo</li>
 *   <li>Comparação entre períodos</li>
 *   <li>Análise de tendências</li>
 * </ul>
 * 
 * <p>Os relatórios respeitam o isolamento de dados por tenant, garantindo que cada
 * usuário só veja informações relacionadas ao seu próprio tenant.</p>
 * 
 * <p>Os valores podem ser convertidos para a moeda preferida do usuário, utilizando
 * as taxas de câmbio disponíveis no sistema.</p>
 */
@Service
public class ReportService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private IncomeRepository incomeRepository;

    /**
     * Calcula o saldo financeiro total do usuário atual.
     * 
     * <p>O saldo é calculado como a diferença entre o total de receitas e o total
     * de despesas do usuário, considerando todas as transações registradas.</p>
     * 
     * @return DTO contendo o total de receitas, o total de despesas e o saldo
     */
    public BalanceDto getBalance() {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        
        Double totalIncome = incomeRepository.getTotalIncomeByUser(userId, tenantId);
        Double totalExpense = expenseRepository.getTotalExpensesByUser(userId, tenantId);
        
        totalIncome = totalIncome != null ? totalIncome : 0.0;
        totalExpense = totalExpense != null ? totalExpense : 0.0;
        
        BigDecimal income = BigDecimal.valueOf(totalIncome);
        BigDecimal expense = BigDecimal.valueOf(totalExpense);
        BigDecimal balance = income.subtract(expense);
        
        return new BalanceDto(income, expense, balance);
    }

    /**
     * Calcula o saldo financeiro do usuário atual em um período específico.
     * 
     * <p>O saldo é calculado como a diferença entre o total de receitas e o total
     * de despesas do usuário no período especificado.</p>
     * 
     * @param startDate data inicial do período
     * @param endDate data final do período
     * @return DTO contendo o total de receitas, o total de despesas e o saldo no período
     */
    public BalanceDto getBalanceByDateRange(LocalDate startDate, LocalDate endDate) {
        Long userId = getCurrentUserId();
        String tenantId = TenantContext.getCurrentTenant();
        
        Double totalIncome = incomeRepository.getTotalIncomeByUserAndDateRange(userId, startDate, endDate, tenantId);
        Double totalExpense = expenseRepository.getTotalExpensesByUserAndDateRange(userId, startDate, endDate, tenantId);
        
        totalIncome = totalIncome != null ? totalIncome : 0.0;
        totalExpense = totalExpense != null ? totalExpense : 0.0;
        
        BigDecimal income = BigDecimal.valueOf(totalIncome);
        BigDecimal expense = BigDecimal.valueOf(totalExpense);
        BigDecimal balance = income.subtract(expense);
        
        return new BalanceDto(income, expense, balance);
    }

    /**
     * Gera um relatório financeiro detalhado para o período especificado.
     * 
     * <p>O relatório pode incluir diferentes tipos de análises, dependendo do
     * parâmetro groupBy:</p>
     * <ul>
     *   <li>category: agrupa despesas por categoria</li>
     *   <li>daily: agrupa transações por dia</li>
     *   <li>monthly: agrupa transações por mês</li>
     * </ul>
     * 
     * @param startDate data inicial do período
     * @param endDate data final do período
     * @param groupBy critério de agrupamento (category, daily, monthly)
     * @return mapa contendo os dados do relatório
     */
    public Map<String, Object> generateReport(LocalDate startDate, LocalDate endDate, String groupBy) {
        Map<String, Object> report = new HashMap<>();
        
        // Adiciona informações de saldo
        BalanceDto balance = getBalanceByDateRange(startDate, endDate);
        report.put("balance", balance);
        
        // Adiciona despesas por categoria
        // Em uma aplicação real, implementaríamos consultas mais complexas com base no parâmetro groupBy
        // Por simplicidade, estamos apenas adicionando as informações de saldo
        
        return report;
    }

    /**
     * Obtém o ID do usuário atualmente autenticado.
     * 
     * @return ID do usuário atual
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return userPrincipal.getId();
    }
}