package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * Entidade que representa uma categoria de despesa no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, as categorias são fundamentais para
 * a organização e análise das despesas. Elas permitem que os usuários classifiquem
 * seus gastos em grupos lógicos, facilitando o acompanhamento e a análise do
 * orçamento.</p>
 * 
 * <p>Exemplos comuns de categorias incluem: Alimentação, Transporte, Moradia, Lazer,
 * Saúde, Educação, entre outros. O sistema vem pré-configurado com um conjunto de
 * categorias padrão, mas os usuários podem criar suas próprias categorias personalizadas.</p>
 * 
 * <p>As categorias são utilizadas em relatórios financeiros para análise de gastos
 * por categoria, permitindo que os usuários identifiquem áreas onde estão gastando
 * mais e possam tomar decisões informadas sobre seu orçamento.</p>
 * 
 * <p>Cada categoria pertence a um tenant específico, garantindo que os usuários
 * só vejam e utilizem categorias pertencentes ao seu próprio tenant.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Category extends BaseEntity {

    /**
     * Identificador único da categoria.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome da categoria.
     * Exemplos: Alimentação, Transporte, Moradia, etc.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Descrição opcional da categoria, fornecendo mais detalhes sobre seu propósito.
     */
    @Column
    private String description;
}