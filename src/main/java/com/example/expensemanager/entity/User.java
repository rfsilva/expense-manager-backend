package com.example.expensemanager.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidade que representa um usuário no sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, um usuário é uma pessoa que utiliza
 * o sistema para gerenciar suas finanças pessoais. Cada usuário pertence a um tenant
 * específico e possui credenciais de acesso (email e senha) e um conjunto de papéis
 * que determinam suas permissões no sistema.</p>
 * 
 * <p>Os usuários podem criar e gerenciar despesas, receitas, categorias e relatórios
 * dentro do contexto do seu tenant. O isolamento de dados por tenant garante que
 * um usuário só possa ver e manipular dados pertencentes ao seu próprio tenant.</p>
 * 
 * <p>A senha do usuário é armazenada de forma segura utilizando o algoritmo BCrypt,
 * que aplica um hash unidirecional com salt para proteger as credenciais mesmo em
 * caso de vazamento do banco de dados.</p>
 * 
 * <p>Esta entidade estende {@link BaseEntity}, herdando o campo tenantId e o comportamento
 * de preenchimento automático desse campo durante a persistência.</p>
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class User extends BaseEntity {

    /**
     * Identificador único do usuário.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome completo do usuário.
     */
    @Column(nullable = false)
    private String name;

    /**
     * Email do usuário, utilizado como nome de usuário para autenticação.
     * Deve ser único no sistema.
     */
    @Column(nullable = false, unique = true)
    private String email;

    /**
     * Senha do usuário, armazenada como hash BCrypt.
     */
    @Column(nullable = false)
    private String password;

    /**
     * Conjunto de papéis (roles) do usuário, que determinam suas permissões no sistema.
     * Exemplos de papéis: ROLE_USER, ROLE_ADMIN.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<String> roles = new HashSet<>();
}