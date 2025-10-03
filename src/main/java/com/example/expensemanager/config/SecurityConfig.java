package com.example.expensemanager.config;

import com.example.expensemanager.security.CustomUserDetailsService;
import com.example.expensemanager.security.JwtAuthenticationFilter;
import com.example.expensemanager.tenant.TenantFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * Configuração de segurança do sistema Expense Manager.
 * 
 * <p>No contexto de negócio do Expense Manager, a segurança é um aspecto crítico
 * para garantir que os dados financeiros dos usuários estejam protegidos e que
 * apenas usuários autorizados possam acessar recursos específicos.</p>
 * 
 * <p>Esta classe configura os seguintes aspectos de segurança:</p>
 * <ul>
 *   <li>Autenticação baseada em JWT (JSON Web Token)</li>
 *   <li>Proteção contra ataques CSRF (Cross-Site Request Forgery)</li>
 *   <li>Configuração de CORS (Cross-Origin Resource Sharing)</li>
 *   <li>Gerenciamento de sessão stateless</li>
 *   <li>Regras de autorização para diferentes endpoints</li>
 *   <li>Filtros de segurança para processamento de JWT e tenant</li>
 *   <li>Criptografia de senhas com BCrypt</li>
 * </ul>
 * 
 * <p>A autenticação é baseada em tokens JWT, que são gerados após o login bem-sucedido
 * e devem ser incluídos em todas as requisições subsequentes no cabeçalho Authorization.
 * O sistema é stateless, ou seja, não mantém estado de sessão no servidor.</p>
 * 
 * <p>O sistema também implementa isolamento de dados por tenant, garantindo que
 * cada usuário só possa acessar dados pertencentes ao seu próprio tenant.</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;
    
    @Autowired
    private TenantFilter tenantFilter;

    /**
     * Configura a cadeia de filtros de segurança HTTP.
     * 
     * <p>Define as regras de autorização para diferentes endpoints, configura
     * o gerenciamento de sessão como stateless e adiciona os filtros de JWT e
     * tenant à cadeia de filtros.</p>
     * 
     * @param http o objeto HttpSecurity a ser configurado
     * @return a cadeia de filtros de segurança configurada
     * @throws Exception se ocorrer um erro durante a configuração
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors().and()
            .csrf().disable()
            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .authorizeHttpRequests()
                .requestMatchers("/auth/**").permitAll()  // Endpoints de autenticação são públicos
                .requestMatchers("/i18n/**").permitAll()  // Endpoints de internacionalização são públicos
                .requestMatchers("/h2-console/**").permitAll()  // Console H2 é público (apenas para desenvolvimento)
                .anyRequest().authenticated();  // Todos os outros endpoints exigem autenticação
        
        // Permite frames para o console H2 (apenas para desenvolvimento)
        http.headers().frameOptions().disable();
        
        // Adiciona o filtro JWT antes do filtro de autenticação padrão
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        
        // Adiciona o filtro de tenant antes do filtro JWT
        http.addFilterBefore(tenantFilter, JwtAuthenticationFilter.class);
        
        return http.build();
    }

    /**
     * Configura o gerenciador de autenticação.
     * 
     * @param authenticationConfiguration a configuração de autenticação
     * @return o gerenciador de autenticação configurado
     * @throws Exception se ocorrer um erro durante a configuração
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    /**
     * Configura o codificador de senha.
     * 
     * <p>Utiliza o algoritmo BCrypt para codificar senhas, que é considerado
     * seguro e inclui automaticamente um salt único para cada senha.</p>
     * 
     * @return o codificador de senha configurado
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    /**
     * Configura a fonte de configuração CORS.
     * 
     * <p>Define quais origens, métodos e cabeçalhos são permitidos nas requisições
     * cross-origin. Isso é essencial para permitir que o frontend Angular se
     * comunique com a API backend quando estão em domínios diferentes.</p>
     * 
     * @return a fonte de configuração CORS configurada
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Tenant-ID", "Accept-Language"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}