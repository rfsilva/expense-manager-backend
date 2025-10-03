# Configuração do Docker para o Expense Manager

Este documento explica como executar o Expense Manager usando Docker e Docker Compose, que configura automaticamente o MySQL, o backend Spring Boot e o frontend Angular.

## Pré-requisitos

- Docker instalado (versão 19.03.0+)
- Docker Compose instalado (versão 1.27.0+)

## Estrutura do Docker Compose

O arquivo `docker-compose.yml` define três serviços:

1. **mysql**: Banco de dados MySQL 8.0
2. **backend**: Aplicação Spring Boot
3. **frontend**: Aplicação Angular servida pelo Nginx

## Executando a Aplicação

### Usando os Scripts

#### No Linux/macOS:

```bash
# Tornar o script executável
chmod +x run-docker.sh

# Executar o script
./run-docker.sh
```

#### No Windows:

```cmd
run-docker.bat
```

### Manualmente:

```bash
# Construir e iniciar os containers
docker-compose up -d --build

# Para parar os containers
docker-compose down

# Para visualizar os logs
docker-compose logs -f
```

## Acessando a Aplicação

- **Frontend**: http://localhost:4200
- **Backend API**: http://localhost:8080/api
- **MySQL**: localhost:3306
  - Database: expensedb
  - Username: expenseuser
  - Password: expensepass

## Volumes Persistentes

O Docker Compose configura um volume persistente para o MySQL, o que significa que seus dados serão preservados mesmo se você parar e reiniciar os containers.

Para remover completamente o volume e começar do zero:

```bash
docker-compose down -v
```

## Migrações de Banco de Dados

O Flyway está configurado para executar automaticamente as migrações de banco de dados quando o backend é iniciado. As migrações estão localizadas em:

```
backend/src/main/resources/db/migration/
```

## Solução de Problemas

### O Backend não Consegue se Conectar ao MySQL

O backend está configurado para esperar que o MySQL esteja pronto antes de iniciar, usando o script `wait-for-it.sh`. Se ainda assim houver problemas:

1. Verifique os logs do container MySQL:
   ```bash
   docker-compose logs mysql
   ```

2. Verifique os logs do container backend:
   ```bash
   docker-compose logs backend
   ```

3. Reinicie apenas o serviço backend:
   ```bash
   docker-compose restart backend
   ```

### Problemas com o Frontend

Se o frontend não estiver acessível ou não estiver se comunicando corretamente com o backend:

1. Verifique os logs do container frontend:
   ```bash
   docker-compose logs frontend
   ```

2. Verifique se a configuração do proxy no Nginx está correta:
   ```bash
   docker exec -it expense-manager-frontend cat /etc/nginx/conf.d/default.conf
   ```

3. Reinicie o container frontend:
   ```bash
   docker-compose restart frontend
   ```

## Customização

### Alterando as Credenciais do Banco de Dados

Se você precisar alterar as credenciais do banco de dados, atualize os seguintes arquivos:

1. `docker-compose.yml`: Atualize as variáveis de ambiente para o serviço MySQL
2. `docker-compose.yml`: Atualize as variáveis de ambiente para o serviço backend
3. `backend/src/main/resources/application.properties`: Atualize as configurações de conexão com o banco de dados

### Alterando as Portas

Para alterar as portas expostas:

1. `docker-compose.yml`: Atualize o mapeamento de portas para os serviços
2. `frontend/nginx.conf`: Atualize a configuração do proxy se a porta do backend for alterada