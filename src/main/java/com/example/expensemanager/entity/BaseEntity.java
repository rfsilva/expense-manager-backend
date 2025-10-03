package com.example.expensemanager.entity;

import com.example.expensemanager.tenant.TenantContext;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;

/**
 * Classe base para todas as entidades que implementa o suporte a multi-tenancy.
 * 
 * <p>No contexto de negócio do Expense Manager, o sistema é projetado para suportar
 * múltiplos tenants (inquilinos), onde cada tenant representa uma organização ou
 * grupo de usuários com seu próprio conjunto isolado de dados.</p>
 * 
 * <p>Esta classe base implementa o padrão de discriminação por coluna para multi-tenancy,
 * onde cada registro no banco de dados inclui um identificador de tenant. Isso permite
 * que múltiplos tenants compartilhem as mesmas tabelas no banco de dados, enquanto
 * mantêm seus dados completamente isolados uns dos outros.</p>
 * 
 * <p>O identificador do tenant é automaticamente preenchido antes da persistência
 * ou atualização da entidade, utilizando o valor atual do {@link TenantContext}.
 * Isso garante que todas as entidades sejam associadas ao tenant correto sem
 * necessidade de intervenção manual.</p>
 * 
 * <p>Este mecanismo é fundamental para a segurança e isolamento de dados na aplicação,
 * garantindo que os usuários só possam acessar dados pertencentes ao seu próprio tenant.</p>
 */
@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    /**
     * Identificador do tenant ao qual esta entidade pertence.
     * Este campo é obrigatório e não pode ser nulo.
     */
    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    /**
     * Método executado automaticamente antes da persistência ou atualização da entidade.
     * 
     * <p>Se o identificador do tenant não estiver definido, ele é preenchido
     * automaticamente com o valor atual do {@link TenantContext}.</p>
     * 
     * <p>Este método garante que todas as entidades sejam associadas ao tenant correto,
     * mesmo que o desenvolvedor esqueça de definir explicitamente o tenantId.</p>
     */
    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (tenantId == null) {
            tenantId = TenantContext.getCurrentTenant();
        }
    }
}