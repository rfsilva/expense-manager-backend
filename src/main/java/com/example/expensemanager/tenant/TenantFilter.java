package com.example.expensemanager.tenant;

import com.example.expensemanager.service.MessageService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro responsável por extrair o identificador do tenant do cabeçalho da requisição
 * e configurá-lo no contexto da thread atual.
 * 
 * <p>No modelo de negócio do Expense Manager, cada tenant representa uma organização
 * ou grupo de usuários com seu próprio conjunto isolado de dados. Este filtro é
 * essencial para implementar o isolamento de dados em uma arquitetura multi-tenant.</p>
 * 
 * <p>O filtro extrai o identificador do tenant do cabeçalho HTTP "X-Tenant-ID" e o
 * configura no {@link TenantContext} para que esteja disponível durante todo o
 * processamento da requisição. Ao final, o contexto é limpo para evitar vazamento
 * de memória.</p>
 * 
 * <p>Para endpoints de autenticação, o cabeçalho de tenant é opcional, pois o usuário
 * pode estar se autenticando pela primeira vez. Para todos os outros endpoints, o
 * cabeçalho é obrigatório.</p>
 */
@Component
@Order(1) // Alta prioridade para garantir que seja executado antes de outros filtros
public class TenantFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    
    @Autowired
    private MessageService messageService;
    
    /**
     * Processa a requisição HTTP, extraindo o identificador do tenant do cabeçalho
     * e configurando-o no contexto da thread.
     * 
     * @param request a requisição HTTP
     * @param response a resposta HTTP
     * @param filterChain a cadeia de filtros para continuar o processamento
     * @throws ServletException se ocorrer um erro no processamento do servlet
     * @throws IOException se ocorrer um erro de I/O
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        String tenantId = request.getHeader(TENANT_HEADER);
        
        if (tenantId != null && !tenantId.isEmpty()) {
            // Configura o tenant no contexto da thread atual
            TenantContext.setCurrentTenant(tenantId);
        } else {
            // Para caminhos que não exigem tenant ID (como autenticação)
            if (!isAuthenticationPath(request.getRequestURI())) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(messageService.getMessage("auth.tenant.required"));
                return;
            }
        }
        
        try {
            // Continua o processamento da requisição
            filterChain.doFilter(request, response);
        } finally {
            // Limpa o contexto do tenant após o processamento da requisição
            TenantContext.clear();
        }
    }
    
    /**
     * Verifica se o caminho da requisição é relacionado à autenticação.
     * Endpoints de autenticação não exigem o cabeçalho de tenant.
     * 
     * @param path o caminho da requisição
     * @return true se for um caminho de autenticação, false caso contrário
     */
    private boolean isAuthenticationPath(String path) {
        return path.contains("/auth/") || path.contains("/register");
    }
}