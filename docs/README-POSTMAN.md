# Expense Manager API - Postman Collection

Esta pasta contém uma collection do Postman para testar os principais endpoints da API do Expense Manager.

## Arquivos

- `expense-manager-api.postman_collection.json`: Collection com todos os endpoints da API
- `expense-manager-api.postman_environment.json`: Ambiente com variáveis para a API local

## Como Usar

1. Importe os arquivos no Postman:
   - Abra o Postman
   - Clique em "Import" no canto superior esquerdo
   - Selecione os arquivos `expense-manager-api.postman_collection.json` e `expense-manager-api.postman_environment.json`

2. Selecione o ambiente "Expense Manager API - Local" no seletor de ambientes no canto superior direito

3. Execute os endpoints na seguinte ordem:
   - Primeiro, use o endpoint "Registrar Usuário" para criar um novo usuário
   - Em seguida, use o endpoint "Login" para obter um token de autenticação (este será automaticamente salvo na variável de ambiente `authToken`)
   - Depois disso, você pode usar qualquer outro endpoint da collection

## Recursos da Collection

- **Autenticação automática**: O token JWT é automaticamente salvo após o login e usado em todas as requisições subsequentes
- **Exemplos de payload**: Cada requisição POST/PUT inclui exemplos de payload com os campos necessários
- **Descrições detalhadas**: Cada endpoint tem uma descrição explicando sua função
- **Organização lógica**: Os endpoints estão organizados em pastas por funcionalidade

## Grupos de Endpoints

1. **Autenticação**: Registro e login de usuários
2. **Categorias**: Gerenciamento de categorias de despesas
3. **Despesas**: Gerenciamento de despesas
4. **Receitas**: Gerenciamento de receitas
5. **Relatórios**: Geração de relatórios e balanços
6. **Moedas**: Gerenciamento de moedas
7. **Taxas de Câmbio**: Gerenciamento de taxas de câmbio entre moedas
8. **Internacionalização**: Obtenção de mensagens traduzidas

## Notas

- Certifique-se de que o backend esteja em execução antes de testar os endpoints
- O token JWT expira após 24 horas, então você precisará fazer login novamente após esse período
- Alguns endpoints requerem permissões de administrador (como criar/atualizar moedas)