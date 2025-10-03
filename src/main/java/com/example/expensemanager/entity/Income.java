package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade que representa uma receita no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, uma receita é um valor financeiro
 * recebido pelo usuário. As receitas, junto com as despesas, formam a base do
 * sistema de gerenciamento financeiro, permitindo que os usuários acompanhem
 * seu fluxo de caixa completo.</p>
 * 
 * <p>Cada receita possui um valor, uma data, uma descrição e uma fonte opcional,
 * permitindo que os usuários registrem e acompanhem suas entradas de dinheiro.
 * As receitas estão associadas ao usuário que as criou e ao tenant ao qual o
 * usuário pertence.</p>
 * 
 * <p>O sistema suporta múltiplas moedas, permitindo que os usuários registrem receitas
 * em diferentes moedas e obtenham relatórios consolidados na moeda de sua preferência.</p>
 * 
 * <p>As receitas são utilizadas em relatórios financeiros para análise de fluxo de caixa,
 * cálculo de saldo, planejamento orçamentário e acompanhamento da saúde financeira
 * do usuário.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "incomes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Income extends BaseEntity {

    /**
     * Identificador único da receita.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Descrição da receita, indicando sua natureza ou propósito.
     */
    @Column(nullable = false)
    private String description;

    /**
     * Valor da receita.
     */
    @Column(nullable = false)
    private BigDecimal amount;

    /**
     * Data em que a receita foi recebida.
     */
    @Column(nullable = false)
    private LocalDate date;

    /**
     * Usuário que registrou a receita.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id")
    private User user;
    
    /**
     * Moeda na qual a receita foi registrada.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "currency_id")
    private Currency currency;

    /**
     * Fonte da receita (ex: salário, freelance, investimentos).
     */
    @Column
    private String source;

    /**
     * Observações adicionais sobre a receita.
     */
    @Column
    private String notes;
}