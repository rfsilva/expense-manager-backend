package com.example.expensemanager.controller;

import com.example.expensemanager.dto.ExpenseDto;
import com.example.expensemanager.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controlador responsável pelas operações relacionadas a despesas.
 * 
 * <p>No contexto de negócio do Expense Manager, as despesas são um dos principais
 * elementos do sistema, representando os gastos financeiros dos usuários. Este
 * controlador fornece endpoints para criar, ler, atualizar e excluir despesas,
 * bem como para consultar despesas por período e calcular totais.</p>
 * 
 * <p>As despesas são associadas a categorias, permitindo uma melhor organização
 * e análise dos gastos. Cada despesa pertence a um usuário específico e está
 * associada ao tenant desse usuário, garantindo o isolamento de dados.</p>
 * 
 * <p>O sistema suporta múltiplas moedas, permitindo que os usuários registrem
 * despesas em diferentes moedas e visualizem relatórios consolidados na moeda
 * de sua preferência.</p>
 * 
 * <p>Todos os endpoints deste controlador exigem autenticação e respeitam o
 * isolamento de dados por tenant.</p>
 */
@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    @Autowired
    private ExpenseService expenseService;

    /**
     * Retorna todas as despesas do usuário atual.
     * 
     * <p>Este endpoint permite que os usuários visualizem todas as suas despesas
     * registradas no sistema. As despesas são filtradas automaticamente pelo
     * usuário atual e seu tenant.</p>
     * 
     * @return lista de DTOs de despesas
     */
    @GetMapping
    public ResponseEntity<List<ExpenseDto>> getAllExpenses() {
        return ResponseEntity.ok(expenseService.getAllExpenses());
    }

    /**
     * Retorna as despesas do usuário atual em um período específico.
     * 
     * <p>Este endpoint permite que os usuários filtrem suas despesas por período,
     * facilitando a análise de gastos em intervalos de tempo específicos.</p>
     * 
     * @param startDate data inicial do período
     * @param endDate data final do período
     * @return lista de DTOs de despesas no período especificado
     */
    @GetMapping("/date-range")
    public ResponseEntity<List<ExpenseDto>> getExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.getExpensesByDateRange(startDate, endDate));
    }

    /**
     * Retorna uma despesa específica pelo seu ID.
     * 
     * <p>Este endpoint permite que os usuários visualizem os detalhes de uma
     * despesa específica. O sistema verifica se a despesa pertence ao usuário
     * atual e seu tenant antes de retorná-la.</p>
     * 
     * @param id identificador da despesa
     * @return DTO da despesa
     */
    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDto> getExpenseById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.getExpenseById(id));
    }

    /**
     * Cria uma nova despesa.
     * 
     * <p>Este endpoint permite que os usuários registrem uma nova despesa no sistema.
     * A despesa é automaticamente associada ao usuário atual e seu tenant.</p>
     * 
     * @param expenseDto DTO contendo os dados da nova despesa
     * @return DTO da despesa criada
     */
    @PostMapping
    public ResponseEntity<ExpenseDto> createExpense(@Valid @RequestBody ExpenseDto expenseDto) {
        return ResponseEntity.ok(expenseService.createExpense(expenseDto));
    }

    /**
     * Atualiza uma despesa existente.
     * 
     * <p>Este endpoint permite que os usuários atualizem os dados de uma despesa
     * existente. O sistema verifica se a despesa pertence ao usuário atual e seu
     * tenant antes de atualizá-la.</p>
     * 
     * @param id identificador da despesa a ser atualizada
     * @param expenseDto DTO contendo os novos dados da despesa
     * @return DTO da despesa atualizada
     */
    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDto> updateExpense(@PathVariable Long id, @Valid @RequestBody ExpenseDto expenseDto) {
        return ResponseEntity.ok(expenseService.updateExpense(id, expenseDto));
    }

    /**
     * Exclui uma despesa.
     * 
     * <p>Este endpoint permite que os usuários excluam uma despesa do sistema.
     * O sistema verifica se a despesa pertence ao usuário atual e seu tenant
     * antes de excluí-la.</p>
     * 
     * @param id identificador da despesa a ser excluída
     * @return resposta vazia com status 200 (OK)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.ok().build();
    }

    /**
     * Retorna o valor total de todas as despesas do usuário atual.
     * 
     * <p>Este endpoint permite que os usuários visualizem o valor total de todas
     * as suas despesas registradas no sistema.</p>
     * 
     * @return valor total das despesas
     */
    @GetMapping("/total")
    public ResponseEntity<Double> getTotalExpenses() {
        return ResponseEntity.ok(expenseService.getTotalExpenses());
    }

    /**
     * Retorna o valor total das despesas do usuário atual em um período específico.
     * 
     * <p>Este endpoint permite que os usuários visualizem o valor total de suas
     * despesas em um intervalo de tempo específico, facilitando a análise de
     * gastos por período.</p>
     * 
     * @param startDate data inicial do período
     * @param endDate data final do período
     * @return valor total das despesas no período especificado
     */
    @GetMapping("/total/date-range")
    public ResponseEntity<Double> getTotalExpensesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(expenseService.getTotalExpensesByDateRange(startDate, endDate));
    }
}