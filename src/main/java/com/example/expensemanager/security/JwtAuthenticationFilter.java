package com.example.expensemanager.security;

import com.example.expensemanager.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Locale;

/**
 * Filtro responsável por processar tokens JWT em cada requisição e autenticar o usuário.
 * 
 * <p>No contexto de negócio do Expense Manager, este filtro é essencial para implementar
 * a autenticação stateless baseada em JWT. Ele intercepta cada requisição HTTP,
 * extrai o token JWT do cabeçalho Authorization, valida o token e configura o
 * contexto de segurança do Spring Security com as informações do usuário.</p>
 * 
 * <p>Além disso, o filtro também extrai o identificador do tenant do token JWT e
 * o configura no {@link TenantContext}, garantindo que todas as operações subsequentes
 * sejam executadas no contexto do tenant correto.</p>
 * 
 * <p>O filtro também suporta internacionalização, configurando o locale com base
 * no cabeçalho Accept-Language da requisição.</p>
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    /**
     * Processa a requisição HTTP, extraindo e validando o token JWT.
     * 
     * <p>Se o token for válido, configura o contexto de segurança do Spring Security
     * e o contexto do tenant para a requisição atual.</p>
     * 
     * @param request a requisição HTTP
     * @param response a resposta HTTP
     * @param filterChain a cadeia de filtros para continuar o processamento
     * @throws ServletException se ocorrer um erro no processamento do servlet
     * @throws IOException se ocorrer um erro de I/O
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // Configura o locale com base no cabeçalho Accept-Language
            String language = request.getHeader("Accept-Language");
            if (StringUtils.hasText(language)) {
                Locale locale;
                switch (language.toLowerCase().substring(0, 2)) {
                    case "en":
                        locale = new Locale("en", "US");
                        break;
                    case "es":
                        locale = new Locale("es", "ES");
                        break;
                    case "it":
                        locale = new Locale("it", "IT");
                        break;
                    default:
                        locale = new Locale("pt", "BR");
                        break;
                }
                LocaleContextHolder.setLocale(locale);
            }
            
            // Extrai o token JWT do cabeçalho Authorization
            String jwt = getJwtFromRequest(request);

            if (StringUtils.hasText(jwt) && tokenProvider.validateToken(jwt)) {
                // Extrai informações do token
                String username = tokenProvider.getUsernameFromJWT(jwt);
                String tenantId = tokenProvider.getTenantIdFromJWT(jwt);
                
                // Configura o contexto do tenant
                TenantContext.setCurrentTenant(tenantId);
                
                // Carrega os detalhes do usuário e configura a autenticação
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Não foi possível configurar a autenticação do usuário no contexto de segurança", ex);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extrai o token JWT do cabeçalho Authorization da requisição.
     * 
     * <p>O token deve estar no formato "Bearer {token}".</p>
     * 
     * @param request a requisição HTTP
     * @return o token JWT extraído ou null se não encontrado
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}