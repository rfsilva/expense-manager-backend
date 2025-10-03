# Expense Manager Backend

Este é o backend do sistema Expense Manager, desenvolvido com Spring Boot.

## Executando o Backend com Docker

### Pré-requisitos

- Docker
- Docker Compose

### Passos para Execução

1. No Windows:
```
run-backend.bat
```

2. No Linux/Mac:
```
chmod +x run-backend.sh
./run-backend.sh
```

Isso irá:
- Iniciar o banco de dados MySQL
- Compilar e iniciar o backend Spring Boot
- Expor a API na porta 8080

## Configuração

As configurações da aplicação estão em:
- `src/main/resources/application.yml`

## API Endpoints

A API está disponível em `http://localhost:8080/api` e inclui os seguintes endpoints principais:

### Autenticação
- `POST /api/auth/register`: Registrar um novo usuário
- `POST /api/auth/login`: Fazer login e obter token JWT

### Categorias
- `GET /api/categories`: Listar todas as categorias
- `GET /api/categories/{id}`: Obter uma categoria específica
- `POST /api/categories`: Criar uma nova categoria
- `PUT /api/categories/{id}`: Atualizar uma categoria existente
- `DELETE /api/categories/{id}`: Excluir uma categoria

### Despesas
- `GET /api/expenses`: Listar todas as despesas
- `GET /api/expenses/{id}`: Obter uma despesa específica
- `POST /api/expenses`: Criar uma nova despesa
- `PUT /api/expenses/{id}`: Atualizar uma despesa existente
- `DELETE /api/expenses/{id}`: Excluir uma despesa

### Receitas
- `GET /api/incomes`: Listar todas as receitas
- `GET /api/incomes/{id}`: Obter uma receita específica
- `POST /api/incomes`: Criar uma nova receita
- `PUT /api/incomes/{id}`: Atualizar uma receita existente
- `DELETE /api/incomes/{id}`: Excluir uma receita

### Relatórios
- `GET /api/reports/balance`: Obter o balanço atual
- `GET /api/reports/balance/date-range`: Obter o balanço por período
- `POST /api/reports/generate`: Gerar relatório personalizado

### Moedas
- `GET /api/currencies`: Listar todas as moedas
- `GET /api/currencies/{id}`: Obter uma moeda específica
- `POST /api/currencies`: Criar uma nova moeda
- `PUT /api/currencies/{id}`: Atualizar uma moeda existente
- `DELETE /api/currencies/{id}`: Excluir uma moeda

### Taxas de Câmbio
- `GET /api/exchange-rates`: Listar todas as taxas de câmbio
- `GET /api/exchange-rates/{id}`: Obter uma taxa de câmbio específica
- `POST /api/exchange-rates`: Criar uma nova taxa de câmbio
- `PUT /api/exchange-rates/{id}`: Atualizar uma taxa de câmbio existente
- `DELETE /api/exchange-rates/{id}`: Excluir uma taxa de câmbio
- `POST /api/exchange-rates/import`: Importar taxas de câmbio atualizadas