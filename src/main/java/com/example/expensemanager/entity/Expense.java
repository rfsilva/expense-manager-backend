package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade que representa uma despesa no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, uma despesa é um gasto financeiro
 * realizado pelo usuário. As despesas são o núcleo do sistema, permitindo que os
 * usuários registrem e acompanhem seus gastos ao longo do tempo.</p>
 * 
 * <p>Cada despesa possui um valor, uma data, uma descrição e está associada a uma
 * categoria específica, permitindo a organização e análise dos gastos. As despesas
 * também estão associadas ao usuário que as criou e ao tenant ao qual o usuário
 * pertence.</p>
 * 
 * <p>O sistema suporta múltiplas moedas, permitindo que os usuários registrem despesas
 * em diferentes moedas e obtenham relatórios consolidados na moeda de sua preferência.</p>
 * 
 * <p>As despesas são utilizadas em relatórios financeiros para análise de gastos,
 * planejamento orçamentário e acompanhamento da saúde financeira do usuário.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "expenses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Expense extends BaseEntity {

    /**
     * Identificador único da despesa.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Descrição da despesa, indicando o propósito ou natureza do gasto.
     */
    @Column(nullable = false)
    private String description;

    /**
     * Valor da despesa.
     */
    @Column(nullable = false)
    private BigDecimal amount;

    /**
     * Data em que a despesa foi realizada.
     */
    @Column(nullable = false)
    private LocalDate date;

    /**
     * Categoria à qual a despesa pertence.
     * As categorias ajudam a organizar e analisar os gastos.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    /**
     * Usuário que registrou a despesa.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
    
    /**
     * Moeda na qual a despesa foi registrada.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    /**
     * Observações adicionais sobre a despesa.
     */
    @Column
    private String notes;
}