package com.example.expensemanager.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Componente responsável pela geração, validação e extração de informações de tokens JWT.
 * 
 * <p>No contexto de negócio do Expense Manager, os tokens JWT (JSON Web Token) são
 * utilizados para implementar autenticação stateless, permitindo que os usuários
 * acessem recursos protegidos sem a necessidade de armazenar sessões no servidor.</p>
 * 
 * <p>O token JWT contém informações essenciais como:</p>
 * <ul>
 *   <li>Identificação do usuário (email)</li>
 *   <li>Identificação do tenant</li>
 *   <li>Papéis/permissões do usuário</li>
 *   <li>Data de expiração</li>
 * </ul>
 * 
 * <p>Estas informações são assinadas digitalmente usando o algoritmo HS512 para
 * garantir sua integridade e autenticidade. O token é enviado pelo cliente em
 * cada requisição subsequente no cabeçalho Authorization, permitindo acesso
 * aos recursos protegidos.</p>
 * 
 * <p>A inclusão do identificador do tenant no token é fundamental para o modelo
 * multi-tenant da aplicação, garantindo que o usuário só possa acessar dados
 * do seu próprio tenant.</p>
 */
@Component
public class JwtTokenProvider {

    // Chave estática para garantir consistência entre geração e validação de tokens
    private static final Key SIGNING_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS512);

    @Value("${jwt.expiration}")
    private int jwtExpirationInMs;

    /**
     * Obtém a chave de assinatura para tokens JWT.
     * 
     * @return a chave de assinatura
     */
    private Key getSigningKey() {
        return SIGNING_KEY;
    }

    /**
     * Gera um token JWT para um usuário autenticado.
     * 
     * <p>O token contém o email do usuário, seus papéis/permissões, o identificador
     * do tenant, a data de emissão e a data de expiração.</p>
     * 
     * @param authentication objeto de autenticação do Spring Security
     * @param tenantId identificador do tenant do usuário
     * @return token JWT assinado
     */
    public String generateToken(Authentication authentication, String tenantId) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationInMs);

        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
        claims.put("tenantId", tenantId);

        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userPrincipal.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    /**
     * Extrai o nome de usuário (email) de um token JWT.
     * 
     * @param token token JWT a ser analisado
     * @return o email do usuário contido no token
     */
    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    /**
     * Extrai o identificador do tenant de um token JWT.
     * 
     * <p>Esta informação é essencial para configurar o contexto do tenant
     * durante o processamento de requisições autenticadas.</p>
     * 
     * @param token token JWT a ser analisado
     * @return o identificador do tenant contido no token
     */
    public String getTenantIdFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get("tenantId", String.class);
    }

    /**
     * Valida um token JWT.
     * 
     * <p>Verifica se o token é válido, não expirou e foi assinado com a chave correta.</p>
     * 
     * @param authToken token JWT a ser validado
     * @return true se o token for válido, false caso contrário
     */
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(authToken);
            return true;
        } catch (Exception ex) {
            return false;
        }
    }
}