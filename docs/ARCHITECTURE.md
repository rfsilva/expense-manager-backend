# Arquitetura do Expense Manager

Este documento detalha a arquitetura técnica do sistema Expense Manager, focando especialmente na implementação do multitenancy via shared schema.

## Visão Geral da Arquitetura

O Expense Manager segue uma arquitetura cliente-servidor com separação clara entre frontend e backend:

```
┌─────────────────┐      ┌─────────────────┐      ┌─────────────────┐
│                 │      │                 │      │                 │
│    Frontend     │◄────►│     Backend     │◄────►│    Database     │
│   (Angular 18)  │      │ (Spring Boot 3) │      │      (H2)       │
│                 │      │                 │      │                 │
└─────────────────┘      └─────────────────┘      └─────────────────┘
```

## Multitenancy via Shared Schema

O sistema implementa o padrão de multitenancy via shared schema, onde todos os tenants compartilham o mesmo banco de dados e esquema, mas os dados são isolados por um discriminador de tenant.

### Diagrama de Funcionamento

```
┌─────────────────────────────────────────────────────────────────┐
│                         Banco de Dados                          │
│                                                                 │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐             │
│  │   Tenant A  │  │   Tenant B  │  │   Tenant C  │             │
│  │             │  │             │  │             │             │
│  │  Users      │  │  Users      │  │  Users      │             │
│  │  Categories │  │  Categories │  │  Categories │             │
│  │  Expenses   │  │  Expenses   │  │  Expenses   │             │
│  │  Incomes    │  │  Incomes    │  │  Incomes    │             │
│  └─────────────┘  └─────────────┘  └─────────────┘             │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Vantagens da Abordagem Shared Schema

1. **Eficiência de recursos**: Um único banco de dados atende a todos os tenants
2. **Manutenção simplificada**: Atualizações de esquema são aplicadas uma única vez
3. **Escalabilidade horizontal**: Facilidade para adicionar novos tenants sem mudanças estruturais
4. **Utilização eficiente**: Melhor aproveitamento de recursos de hardware

## Arquitetura do Backend

### Diagrama de Componentes

```
┌─────────────────────────────────────────────────────────────────┐
│                         Spring Boot Application                 │
│                                                                 │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │             │  │             │  │                         │  │
│  │ Controllers │──┤  Services   │──┤      Repositories       │  │
│  │             │  │             │  │                         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
│         │               │                      │                │
│         │               │                      │                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │             │  │             │  │                         │  │
│  │    DTOs     │  │  Entities   │  │    TenantContext        │  │
│  │             │  │             │  │                         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
│                         │                      │                │
│                         │                      │                │
│                  ┌─────────────┐  ┌─────────────────────────┐  │
│                  │             │  │                         │  │
│                  │ BaseEntity  │──┤     TenantFilter        │  │
│  ┌─────────────┐ │(tenant_id)  │  │                         │  │
│  │             │ └─────────────┘  └─────────────────────────┘  │
│  │  Security   │                                               │
│  │             │                                               │
│  └─────────────┘                                               │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Componentes Chave para Multitenancy

1. **TenantContext**
   - Utiliza ThreadLocal para armazenar o ID do tenant atual
   - Disponibiliza métodos para obter e definir o tenant atual
   - Escopo por thread para isolamento em ambiente multi-thread

2. **TenantFilter**
   - Filtro HTTP que intercepta todas as requisições
   - Extrai o ID do tenant do cabeçalho HTTP (X-Tenant-ID)
   - Configura o TenantContext com o tenant atual
   - Limpa o contexto após o processamento da requisição

3. **BaseEntity**
   - Classe base para todas as entidades
   - Contém o campo tenantId
   - Implementa hooks @PrePersist e @PreUpdate para garantir que o tenantId seja definido

4. **TenantAwareRepository**
   - Estende JpaRepository
   - Sobrescreve métodos para adicionar filtro por tenant
   - Garante que todas as consultas sejam filtradas pelo tenant atual

5. **JwtTokenProvider**
   - Inclui o ID do tenant no token JWT
   - Extrai o ID do tenant do token durante a autenticação

## Arquitetura do Frontend

### Diagrama de Componentes

```
┌─────────────────────────────────────────────────────────────────┐
│                         Angular Application                     │
│                                                                 │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │             │  │             │  │                         │  │
│  │ Components  │──┤  Services   │──┤      HTTP Client        │  │
│  │             │  │             │  │                         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
│         │               │                      │                │
│         │               │                      │                │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────────┐  │
│  │             │  │             │  │                         │  │
│  │   Models    │  │   Guards    │  │     Interceptors        │  │
│  │             │  │             │  │                         │  │
│  └─────────────┘  └─────────────┘  └─────────────────────────┘  │
│                                             │                   │
│                                             │                   │
│                                    ┌─────────────────────────┐  │
│                                    │                         │  │
│                                    │   TenantInterceptor     │  │
│                                    │                         │  │
│                                    └─────────────────────────┘  │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

### Componentes Chave para Multitenancy

1. **AuthService**
   - Gerencia a autenticação do usuário
   - Armazena e fornece o ID do tenant atual
   - Mantém observables para o estado de autenticação e tenant

2. **TenantInterceptor**
   - Intercepta todas as requisições HTTP
   - Adiciona o cabeçalho X-Tenant-ID com o ID do tenant atual
   - Ignora endpoints de autenticação

3. **AuthGuard**
   - Protege rotas que requerem autenticação
   - Verifica se o usuário está autenticado e tem um tenant válido

4. **LocalStorage**
   - Armazena o token JWT, informações do usuário e ID do tenant
   - Permite persistência entre sessões

## Fluxo de Dados com Multitenancy

### Autenticação e Configuração de Tenant

```
┌─────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│         │     │             │     │             │     │             │
│ Usuário │────►│  Frontend   │────►│   Backend   │────►│  Database   │
│         │     │             │     │             │     │             │
└─────────┘     └─────────────┘     └─────────────┘     └─────────────┘
      │                │                   │                   │
      │   Login com    │                   │                   │
      │   tenant_id    │                   │                   │
      └───────────────►│                   │                   │
                       │    POST /login    │                   │
                       │    tenant_id      │                   │
                       │─────────────────►│                   │
                       │                   │  Valida usuário  │
                       │                   │─────────────────►│
                       │                   │                   │
                       │                   │◄─────────────────│
                       │                   │                   │
                       │                   │  Gera JWT com     │
                       │                   │  tenant_id        │
                       │   JWT + user      │                   │
                       │◄─────────────────│                   │
                       │                   │                   │
                       │  Armazena JWT     │                   │
                       │  e tenant_id      │                   │
                       │                   │                   │
```

### Requisição com Tenant

```
┌─────────┐     ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│         │     │             │     │             │     │             │
│ Usuário │────►│  Frontend   │────►│   Backend   │────►│  Database   │
│         │     │             │     │             │     │             │
└─────────┘     └─────────────┘     └─────────────┘     └─────────────┘
      │                │                   │                   │
      │   Solicita     │                   │                   │
      │   dados        │                   │                   │
      └───────────────►│                   │                   │
                       │  GET /expenses    │                   │
                       │  + JWT            │                   │
                       │  + X-Tenant-ID    │                   │
                       │─────────────────►│                   │
                       │                   │  TenantFilter    │
                       │                   │  extrai tenant   │
                       │                   │  e configura     │
                       │                   │  TenantContext   │
                       │                   │                   │
                       │                   │  Consulta com    │
                       │                   │  filtro tenant   │
                       │                   │─────────────────►│
                       │                   │                   │
                       │                   │◄─────────────────│
                       │   Dados filtrados │                   │
                       │   por tenant      │                   │
                       │◄─────────────────│                   │
                       │                   │  TenantFilter    │
                       │                   │  limpa           │
                       │                   │  TenantContext   │
                       │                   │                   │
```

## Modelo de Dados

### Diagrama de Entidades

```
┌───────────────┐       ┌───────────────┐       ┌───────────────┐
│   BaseEntity  │       │     User      │       │   Category    │
├───────────────┤       ├───────────────┤       ├───────────────┤
│ tenant_id     │◄──────┤ id            │       │ id            │
└───────────────┘       │ name          │       │ name          │
        ▲               │ email         │       │ description   │
        │               │ password      │       └───────────────┘
        │               │ roles         │               ▲
        │               └───────────────┘               │
        │                       ▲                       │
        │                       │                       │
┌───────────────┐               │               ┌───────────────┐
│    Expense    │───────────────┘               │    Income     │
├───────────────┤               │               ├───────────────┤
│ id            │               └───────────────┤ id            │
│ description   │                               │ description   │
│ amount        │                               │ amount        │
│ date          │                               │ date          │
│ notes         │                               │ source        │
│ category_id   │────────────────────────────►  │ notes         │
│ user_id       │                               │ user_id       │
└───────────────┘                               └───────────────┘
```

### Discriminador de Tenant

Todas as entidades herdam de `BaseEntity` que contém o campo `tenant_id`. Este campo é utilizado como discriminador para filtrar os dados por tenant.

## Considerações de Segurança

### Isolamento de Dados

1. **Filtro Automático**: Todas as consultas são automaticamente filtradas pelo tenant atual
2. **Validação de Propriedade**: Verificação adicional para garantir que usuários só acessem seus próprios dados
3. **Prevenção de Acesso Cruzado**: Validações em múltiplas camadas para evitar acesso entre tenants

### Autenticação e Autorização

1. **JWT com Tenant**: O token JWT inclui o ID do tenant, garantindo que o contexto seja mantido
2. **Validação em Camadas**: Validação no frontend (interceptors) e backend (filters)
3. **Escopo por Thread**: O TenantContext é mantido em ThreadLocal para isolamento em ambiente multi-thread

## Conclusão

A arquitetura implementada para o Expense Manager oferece uma solução robusta para multitenancy via shared schema, garantindo:

1. **Isolamento de dados**: Cada tenant só tem acesso aos seus próprios dados
2. **Eficiência de recursos**: Um único banco de dados atende a múltiplos tenants
3. **Manutenção simplificada**: Atualizações de esquema são aplicadas uma única vez
4. **Segurança em camadas**: Múltiplos níveis de validação para garantir o isolamento

Esta abordagem é ideal para aplicações SaaS que precisam atender múltiplos clientes com eficiência de recursos e facilidade de manutenção.