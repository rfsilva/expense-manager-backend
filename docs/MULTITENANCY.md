# Implementação de Multitenancy via Shared Schema

Este documento detalha a implementação do padrão de multitenancy via shared schema no sistema Expense Manager, explicando os conceitos, a abordagem técnica e as melhores práticas aplicadas.

## O que é Multitenancy?

Multitenancy (multi-inquilinato) é um padrão de arquitetura de software onde uma única instância de uma aplicação atende a múltiplos clientes (tenants). Cada cliente é um "inquilino" que opera como se tivesse uma instância dedicada da aplicação, mas na realidade compartilha recursos com outros inquilinos.

## Abordagens de Multitenancy

Existem três principais abordagens para implementar multitenancy:

1. **Database-per-tenant**: Cada tenant possui seu próprio banco de dados físico
2. **Schema-per-tenant**: Cada tenant possui seu próprio schema dentro de um banco de dados compartilhado
3. **Shared schema**: Todos os tenants compartilham o mesmo schema, com um discriminador para identificar a qual tenant cada registro pertence

O Expense Manager implementa a abordagem de **shared schema**, que oferece o melhor equilíbrio entre eficiência de recursos e isolamento de dados para a maioria das aplicações SaaS.

## Vantagens do Shared Schema

1. **Eficiência de recursos**: Utiliza menos recursos de hardware e banco de dados
2. **Manutenção simplificada**: Atualizações de esquema são aplicadas uma única vez
3. **Escalabilidade horizontal**: Facilidade para adicionar novos tenants sem mudanças estruturais
4. **Menor custo operacional**: Redução de custos de infraestrutura e administração
5. **Consolidação de dados**: Facilita análises agregadas entre tenants (quando necessário)

## Implementação no Backend

### 1. Discriminador de Tenant

Todas as entidades que precisam ser isoladas por tenant herdam de uma classe base que contém o campo discriminador:

```java
@MappedSuperclass
@Getter
@Setter
public abstract class BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @PrePersist
    @PreUpdate
    public void prePersist() {
        if (tenantId == null) {
            tenantId = TenantContext.getCurrentTenant();
        }
    }
}
```

### 2. Contexto de Tenant

Um contexto baseado em ThreadLocal é utilizado para armazenar o ID do tenant atual:

```java
public class TenantContext {
    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    public static void setCurrentTenant(String tenant) {
        CURRENT_TENANT.set(tenant);
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}
```

### 3. Filtro de Tenant

Um filtro HTTP extrai o ID do tenant do cabeçalho da requisição e configura o contexto:

```java
@Component
@Order(1)
public class TenantFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        String tenantId = request.getHeader(TENANT_HEADER);
        
        if (tenantId != null && !tenantId.isEmpty()) {
            TenantContext.setCurrentTenant(tenantId);
        } else {
            // Para paths que não requerem tenant ID (como autenticação)
            if (!isAuthenticationPath(request.getRequestURI())) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("Tenant ID is required");
                return;
            }
        }
        
        try {
            filterChain.doFilter(request, response);
        } finally {
            // Limpa o contexto do tenant após o processamento da requisição
            TenantContext.clear();
        }
    }
    
    private boolean isAuthenticationPath(String path) {
        return path.contains("/auth/") || path.contains("/register");
    }
}
```

### 4. Repositórios Tenant-Aware

Repositórios personalizados que filtram automaticamente por tenant:

```java
@NoRepositoryBean
public interface TenantAwareRepository<T, ID extends Serializable> extends JpaRepository<T, ID> {
    
    class TenantAwareRepositoryImpl<T, ID extends Serializable> extends SimpleJpaRepository<T, ID> implements TenantAwareRepository<T, ID> {
        
        private final EntityManager entityManager;
        private final JpaEntityInformation<T, ?> entityInformation;
        
        public TenantAwareRepositoryImpl(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager) {
            super(entityInformation, entityManager);
            this.entityManager = entityManager;
            this.entityInformation = entityInformation;
        }
        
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
        
        @Override
        public <S extends T> S save(S entity) {
            if (entity instanceof BaseEntity) {
                ((BaseEntity) entity).setTenantId(TenantContext.getCurrentTenant());
            }
            return super.save(entity);
        }
    }
}
```

### 5. Configuração dos Repositórios

```java
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.expensemanager.repository",
    repositoryBaseClass = TenantAwareRepository.TenantAwareRepositoryImpl.class
)
public class RepositoryConfig {
}
```

### 6. Integração com Segurança

O ID do tenant é incluído no token JWT:

```java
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
```

E extraído durante a autenticação:

```java
public String getTenantIdFromJWT(String token) {
    Claims claims = Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    
    return claims.get("tenantId", String.class);
}
```

## Implementação no Frontend

### 1. Armazenamento do Tenant

O ID do tenant é armazenado no localStorage após o login:

```typescript
private handleAuthResponse(response: AuthResponse, tenantId: string): void {
  localStorage.setItem('token', response.token);
  localStorage.setItem('user', JSON.stringify(response.user));
  localStorage.setItem('tenantId', tenantId);
  this.currentUserSubject.next(response.user);
  this.isAuthenticatedSubject.next(true);
  this.tenantIdSubject.next(tenantId);
}
```

### 2. Serviço de Autenticação

O serviço mantém observables para o estado de autenticação e tenant:

```typescript
@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = `${environment.apiUrl}/auth`;
  private currentUserSubject = new BehaviorSubject<User | null>(null);
  private isAuthenticatedSubject = new BehaviorSubject<boolean>(false);
  private tenantIdSubject = new BehaviorSubject<string | null>(null);

  currentUser$ = this.currentUserSubject.asObservable();
  isAuthenticated$ = this.isAuthenticatedSubject.asObservable();
  tenantId$ = this.tenantIdSubject.asObservable();

  // ... outros métodos

  getTenantId(): string | null {
    return this.tenantIdSubject.value;
  }
}
```

### 3. Interceptor de Tenant

Um interceptor HTTP adiciona o ID do tenant a todas as requisições:

```typescript
export const tenantInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const tenantId = authService.getTenantId();
  
  // Skip adding tenant header for auth endpoints
  if (tenantId && !req.url.includes('/auth/')) {
    const tenantReq = req.clone({
      headers: req.headers.set('X-Tenant-ID', tenantId)
    });
    return next(tenantReq);
  }
  
  return next(req);
};
```

### 4. Exibição do Tenant na UI

O ID do tenant é exibido na interface para identificação:

```html
<div class="tenant-header">
  Tenant: {{ tenantId }}
</div>
```

## Melhores Práticas Implementadas

### 1. Isolamento Completo de Dados

- Filtro automático por tenant em todas as consultas
- Validação de propriedade para garantir que usuários só acessem seus próprios dados
- Prevenção de acesso cruzado entre tenants

### 2. Limpeza do Contexto

- O contexto do tenant é sempre limpo após o processamento da requisição
- Evita vazamento de contexto entre requisições

### 3. Validação em Múltiplas Camadas

- Frontend: Interceptor para adicionar o ID do tenant
- Backend: Filtro para validar e configurar o contexto
- Repositórios: Filtro automático por tenant
- Entidades: Preenchimento automático do campo tenantId

### 4. Tratamento de Exceções

- Respostas de erro claras quando o ID do tenant não é fornecido
- Validação de tenant em todas as operações críticas

### 5. Integração com Autenticação

- O ID do tenant é parte do processo de autenticação
- O token JWT inclui o ID do tenant
- O contexto de segurança e tenant são configurados juntos

## Considerações de Desempenho

1. **Índices**: Criar índices para o campo `tenant_id` em todas as tabelas
2. **Consultas**: Garantir que todas as consultas incluam o filtro por tenant
3. **Particionamento**: Considerar particionamento de tabelas por tenant para grandes volumes de dados

## Limitações do Shared Schema

1. **Isolamento menos rígido**: Comparado a database-per-tenant, o isolamento é lógico, não físico
2. **Risco de vazamento de dados**: Erros na implementação podem levar a vazamento entre tenants
3. **Limitações de personalização**: Todos os tenants compartilham o mesmo esquema

## Conclusão

A implementação de multitenancy via shared schema no Expense Manager oferece um equilíbrio eficiente entre isolamento de dados e eficiência de recursos. As melhores práticas aplicadas garantem que os dados de cada tenant permaneçam isolados, enquanto a aplicação mantém boa performance e facilidade de manutenção.

Esta abordagem é ideal para aplicações SaaS que precisam atender múltiplos clientes com eficiência de recursos e facilidade de manutenção, sendo uma escolha acertada para o sistema de gestão de despesas implementado.