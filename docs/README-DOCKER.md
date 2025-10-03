# Expense Manager Backend - Docker Setup

Este documento explica como executar o backend do Expense Manager usando Docker.

## Pré-requisitos

- Docker
- Docker Compose

## Opções de Execução

Você pode escolher entre:
1. Executar o backend completo (MySQL + Spring Boot) em Docker
2. Executar apenas o banco de dados MySQL em Docker (para desenvolvimento local)
3. Executar em modo de desenvolvimento (banco de dados em Docker + Spring Boot local)

## Configuração

Todas as configurações podem ser personalizadas através do arquivo `.env`. Um arquivo `.env.example` é fornecido como modelo.

Para criar seu arquivo `.env`:
```
cp .env.example .env
```

Principais configurações:
- `DB_HOST`: Host do banco de dados (padrão: mysql)
- `DB_PORT`: Porta do banco de dados (padrão: 3306)
- `DB_NAME`: Nome do banco de dados (padrão: expensedb)
- `DB_USERNAME`: Usuário do banco de dados (padrão: expenseuser)
- `DB_PASSWORD`: Senha do banco de dados (padrão: expensepass)
- `JWT_SECRET`: Chave secreta para tokens JWT
- `SERVER_PORT`: Porta do servidor (padrão: 8080)

## 1. Executando o Backend Completo em Docker

### Usando os scripts de conveniência

#### No Windows:
```
run-backend.bat
```

#### No Linux/Mac:
```
chmod +x run-backend.sh
./run-backend.sh
```

### Manualmente

1. Navegue até a pasta do backend:
```
cd expense-manager/backend
```

2. Execute o Docker Compose:
```
docker-compose up -d
```

3. Para ver os logs:
```
docker-compose logs -f
```

4. Para parar os containers:
```
docker-compose down
```

## 2. Executando Apenas o Banco de Dados em Docker

Útil para desenvolvimento local quando você quer executar o backend diretamente na sua máquina, mas o banco de dados no Docker.

### Usando os scripts de conveniência

#### No Windows:
```
run-db-only.bat
```

#### No Linux/Mac:
```
chmod +x run-db-only.sh
./run-db-only.sh
```

### Manualmente

```
docker-compose -f docker-compose.db.yml up -d
```

## 3. Executando em Modo de Desenvolvimento

Este modo inicia o banco de dados em Docker e executa o Spring Boot localmente em modo de desenvolvimento.

### Usando os scripts de conveniência

#### No Windows:
```
run-dev.bat
```

#### No Linux/Mac:
```
chmod +x run-dev.sh
./run-dev.sh
```

## Serviços

### Backend Completo em Docker
1. **MySQL** - Banco de dados
   - Porta: 3306 (ou a definida em DB_PORT)
   - Credenciais: conforme definido em DB_USERNAME/DB_PASSWORD
   - Database: conforme definido em DB_NAME

2. **Backend** - Aplicação Spring Boot
   - Porta: 8080 (ou a definida em SERVER_PORT)
   - API disponível em: http://localhost:8080/api

### Apenas Banco de Dados em Docker
1. **MySQL** - Banco de dados
   - Porta: 3306 (ou a definida em DB_PORT)
   - Credenciais: conforme definido em DB_USERNAME/DB_PASSWORD
   - Database: conforme definido em DB_NAME

## Volumes

- **mysql-data**: Armazena os dados do MySQL para persistência entre reinicializações

## Redes

- **expense-manager-network**: Rede para comunicação entre os serviços (apenas no modo completo)

## Scripts Utilitários

### Limpeza de recursos Docker
Para limpar todos os recursos Docker relacionados ao projeto (containers, volumes, redes, imagens):

#### No Windows:
```
clean-docker.bat
```

#### No Linux/Mac:
```
chmod +x clean-docker.sh
./clean-docker.sh
```

### Executar comandos Maven no Docker
Para executar comandos Maven sem precisar instalar o Maven localmente:

#### No Windows:
```
docker-mvn.bat [comando Maven]
```
Exemplo: `docker-mvn.bat clean install`

#### No Linux/Mac:
```
chmod +x docker-mvn.sh
./docker-mvn.sh [comando Maven]
```
Exemplo: `./docker-mvn.sh clean install`

## Solução de Problemas

### O backend não inicia
- Verifique se o MySQL está em execução e saudável:
```
docker-compose ps
```

### Erro de conexão com o banco de dados
- Verifique os logs do MySQL:
```
docker-compose logs mysql
```

### Reiniciar apenas o backend
```
docker-compose restart backend
```

### Verificar logs do backend
```
docker-compose logs -f backend
```

### Executando o backend localmente com o banco de dados no Docker
1. Inicie apenas o banco de dados:
```
docker-compose -f docker-compose.db.yml up -d
```

2. Configure sua aplicação Spring Boot para usar:
   - URL: jdbc:mysql://localhost:3306/expensedb (ou conforme definido no .env)
   - Usuário: expenseuser (ou conforme definido no .env)
   - Senha: expensepass (ou conforme definido no .env)