package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entidade que representa uma taxa de câmbio entre duas moedas no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, as taxas de câmbio são fundamentais
 * para o suporte a múltiplas moedas, permitindo a conversão de valores entre diferentes
 * moedas para consolidação em relatórios financeiros.</p>
 * 
 * <p>Cada taxa de câmbio representa a relação entre uma moeda de origem e uma moeda
 * de destino em uma data específica. Por exemplo, quantos euros (EUR) equivalem a
 * um dólar americano (USD) em uma determinada data.</p>
 * 
 * <p>O sistema permite que os usuários registrem transações em diferentes moedas e
 * visualizem relatórios consolidados na moeda de sua preferência, utilizando as
 * taxas de câmbio para converter os valores.</p>
 * 
 * <p>As taxas de câmbio podem ser atualizadas manualmente pelos usuários ou importadas
 * automaticamente de serviços externos, garantindo que as conversões sejam realizadas
 * com base em valores atualizados.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "exchange_rates", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"source_currency_id", "target_currency_id", "rate_date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ExchangeRate extends BaseEntity {

    /**
     * Identificador único da taxa de câmbio.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Moeda de origem para a conversão.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "source_currency_id", nullable = false)
    private Currency sourceCurrency;

    /**
     * Moeda de destino para a conversão.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "target_currency_id", nullable = false)
    private Currency targetCurrency;

    /**
     * Taxa de conversão entre as moedas.
     * Representa quantas unidades da moeda de destino equivalem a uma unidade da moeda de origem.
     */
    @Column(nullable = false)
    private BigDecimal rate;

    /**
     * Data para a qual a taxa de câmbio é válida.
     * O sistema pode armazenar taxas históricas para permitir conversões precisas
     * com base na data da transação.
     */
    @Column(name = "rate_date", nullable = false)
    private LocalDate rateDate;
}