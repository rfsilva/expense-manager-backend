package com.example.expensemanager.tenant;

/**
 * Classe utilitária para armazenar e gerenciar o identificador do tenant atual no contexto da thread.
 * 
 * <p>No contexto de negócio do Expense Manager, um tenant representa uma organização ou grupo
 * de usuários que compartilham o mesmo espaço de dados isolado. O sistema é multi-tenant,
 * permitindo que múltiplas organizações utilizem a mesma instância da aplicação com
 * isolamento completo de dados.</p>
 * 
 * <p>Esta classe utiliza ThreadLocal para garantir que o identificador do tenant
 * esteja disponível em toda a execução da requisição atual, sem interferir em outras
 * requisições concorrentes. Isso é essencial para o isolamento de dados em um ambiente
 * multi-tenant.</p>
 * 
 * <p>O identificador do tenant é extraído do cabeçalho HTTP "X-Tenant-ID" pelo
 * {@link TenantFilter} e armazenado neste contexto para uso durante o processamento
 * da requisição.</p>
 */
public class TenantContext {
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    /**
     * Obtém o identificador do tenant atual.
     * 
     * @return o identificador do tenant associado à thread atual ou null se não definido
     */
    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    /**
     * Define o identificador do tenant para a thread atual.
     * 
     * @param tenant o identificador do tenant a ser associado à thread atual
     */
    public static void setCurrentTenant(String tenant) {
        CURRENT_TENANT.set(tenant);
    }

    /**
     * Remove o identificador do tenant da thread atual.
     * Deve ser chamado ao final do processamento da requisição para evitar vazamento de memória.
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
}