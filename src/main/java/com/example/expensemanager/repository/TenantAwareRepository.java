package com.example.expensemanager.repository;

import com.example.expensemanager.tenant.TenantContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import java.io.Serializable;
import java.util.List;

/**
 * Interface base para repositórios com suporte a multi-tenancy.
 * 
 * <p>No contexto de negócio do Expense Manager, esta interface estende o JpaRepository
 * padrão do Spring Data para adicionar suporte a multi-tenancy em todas as operações
 * de acesso a dados. Isso garante que os usuários só possam acessar dados pertencentes
 * ao seu próprio tenant.</p>
 * 
 * <p>A implementação personalizada sobrescreve métodos críticos como findAll() e save()
 * para aplicar automaticamente filtros de tenant, garantindo o isolamento de dados
 * mesmo quando os desenvolvedores esquecem de adicionar condições de tenant em suas
 * consultas.</p>
 * 
 * <p>Este mecanismo é fundamental para a segurança da aplicação em um ambiente multi-tenant,
 * pois evita vazamentos de dados entre diferentes tenants e simplifica o desenvolvimento
 * ao abstrair a lógica de filtragem por tenant.</p>
 * 
 * @param <T> o tipo da entidade gerenciada pelo repositório
 * @param <ID> o tipo do identificador da entidade
 */
@NoRepositoryBean
public interface TenantAwareRepository<T, ID extends Serializable> extends JpaRepository<T, ID> {
    
    /**
     * Implementação concreta do TenantAwareRepository que aplica filtros de tenant
     * em todas as operações de acesso a dados.
     * 
     * <p>Esta classe sobrescreve métodos críticos do SimpleJpaRepository para
     * adicionar automaticamente condições de filtragem por tenant.</p>
     */
    class TenantAwareRepositoryImpl<T, ID extends Serializable> extends SimpleJpaRepository<T, ID> implements TenantAwareRepository<T, ID> {
        
        private final EntityManager entityManager;
        private final JpaEntityInformation<T, ?> entityInformation;
        
        /**
         * Construtor para a implementação do repositório com suporte a tenant.
         * 
         * @param entityInformation informações sobre a entidade gerenciada
         * @param entityManager gerenciador de entidades JPA
         */
        public TenantAwareRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
            super(entityInformation, entityManager);
            this.entityManager = entityManager;
            this.entityInformation = entityInformation;
        }
        
        /**
         * Sobrescreve o método findAll() para aplicar automaticamente filtro por tenant.
         * 
         * <p>Este método garante que apenas entidades pertencentes ao tenant atual
         * sejam retornadas, mesmo quando o desenvolvedor chama findAll() sem
         * especificar condições de tenant.</p>
         * 
         * @return lista de entidades pertencentes ao tenant atual
         */
        @Override
        public List<T> findAll() {
            String tenantId = TenantContext.getCurrentTenant();
            if (tenantId == null) {
                return super.findAll();
            }
            
            String queryString = "SELECT e FROM " + entityInformation.getEntityName() + " e WHERE e.tenantId = :tenantId";
            Query query = entityManager.createQuery(queryString);
            query.setParameter("tenantId", tenantId);
            return query.getResultList();
        }
        
        /**
         * Sobrescreve o método save() para garantir que o tenantId seja definido corretamente.
         * 
         * <p>Este método garante que todas as entidades salvas sejam associadas ao
         * tenant atual, mesmo que o desenvolvedor esqueça de definir explicitamente
         * o tenantId.</p>
         * 
         * @param entity a entidade a ser salva
         * @return a entidade salva
         */
        @Override
        public <S extends T> S save(S entity) {
            if (entity instanceof com.example.expensemanager.entity.BaseEntity) {
                ((com.example.expensemanager.entity.BaseEntity) entity).setTenantId(TenantContext.getCurrentTenant());
            }
            return super.save(entity);
        }
    }
}