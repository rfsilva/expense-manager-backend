package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa uma moeda no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, o suporte a múltiplas moedas é uma
 * funcionalidade importante que permite aos usuários registrar transações em diferentes
 * moedas e visualizar relatórios consolidados na moeda de sua preferência.</p>
 * 
 * <p>Cada moeda possui um código único (ex: USD, EUR, BRL), um nome (ex: Dólar Americano,
 * Euro, Real Brasileiro) e um símbolo (ex: $, €, R$). Uma das moedas é marcada como
 * padrão para o tenant, sendo utilizada como moeda base para conversões e relatórios.</p>
 * 
 * <p>O sistema utiliza taxas de câmbio (representadas pela entidade {@link ExchangeRate})
 * para converter valores entre diferentes moedas, permitindo que os usuários visualizem
 * seus gastos e receitas de forma consolidada, independentemente da moeda original.</p>
 * 
 * <p>Cada moeda pertence a um tenant específico, permitindo que diferentes tenants
 * configurem suas próprias moedas e definam qual é a moeda padrão para seus usuários.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "currencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Currency extends BaseEntity {

    /**
     * Identificador único da moeda.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código ISO 4217 da moeda (ex: USD, EUR, BRL).
     * Este código é único e segue o padrão internacional.
     */
    @Column(nullable = false, unique = true)
    private String code;

    /**
     * Nome completo da moeda (ex: Dólar Americano, Euro, Real Brasileiro).
     */
    @Column(nullable = false)
    private String name;

    /**
     * Símbolo da moeda (ex: $, €, R$).
     */
    @Column(nullable = false)
    private String symbol;

    /**
     * Indica se esta é a moeda padrão para o tenant.
     * A moeda padrão é utilizada como base para conversões e relatórios.
     * Cada tenant deve ter exatamente uma moeda padrão.
     */
    @Column(nullable = false)
    private Boolean isDefault = false;
}