# Manual do Usuário - Expense Manager

## Introdução

Bem-vindo ao Expense Manager, um sistema completo para gestão de despesas e receitas pessoais ou empresariais. Este manual irá guiá-lo através das funcionalidades do sistema e como utilizá-las de forma eficiente.

## Índice

1. [Primeiros Passos](#primeiros-passos)
   - [Registro](#registro)
   - [Login](#login)
   - [Navegação](#navegação)

2. [Dashboard](#dashboard)
   - [Visão Geral](#visão-geral)
   - [Transações Recentes](#transações-recentes)

3. [Gestão de Categorias](#gestão-de-categorias)
   - [Adicionar Categoria](#adicionar-categoria)
   - [Editar Categoria](#editar-categoria)
   - [Excluir Categoria](#excluir-categoria)

4. [Gestão de Despesas](#gestão-de-despesas)
   - [Adicionar Despesa](#adicionar-despesa)
   - [Editar Despesa](#editar-despesa)
   - [Excluir Despesa](#excluir-despesa)
   - [Filtrar Despesas](#filtrar-despesas)

5. [Gestão de Receitas](#gestão-de-receitas)
   - [Adicionar Receita](#adicionar-receita)
   - [Editar Receita](#editar-receita)
   - [Excluir Receita](#excluir-receita)
   - [Filtrar Receitas](#filtrar-receitas)

6. [Relatórios](#relatórios)
   - [Gerar Relatório](#gerar-relatório)
   - [Interpretar Resultados](#interpretar-resultados)

7. [Multitenancy](#multitenancy)
   - [O que é Tenant ID?](#o-que-é-tenant-id)
   - [Como Usar Múltiplos Tenants](#como-usar-múltiplos-tenants)

## Primeiros Passos

### Registro

Para começar a usar o Expense Manager, você precisa criar uma conta:

1. Acesse a página inicial do sistema
2. Clique em "Register" se você não possui uma conta
3. Preencha o formulário de registro:
   - **Tenant ID**: Identificador único para seu espaço no sistema (ex: "empresa1", "pessoal")
   - **Name**: Seu nome completo
   - **Email**: Seu endereço de email
   - **Password**: Uma senha segura (mínimo 6 caracteres)
4. Clique em "Register" para criar sua conta
5. Você será automaticamente redirecionado para o Dashboard

**Importante**: Guarde seu Tenant ID, pois você precisará dele para fazer login posteriormente.

### Login

Para acessar sua conta existente:

1. Acesse a página inicial do sistema
2. Preencha o formulário de login:
   - **Tenant ID**: O identificador que você usou no registro
   - **Email**: Seu endereço de email
   - **Password**: Sua senha
3. Clique em "Login"
4. Você será redirecionado para o Dashboard

### Navegação

O sistema possui uma barra de navegação no topo com as seguintes opções:

- **Dashboard**: Visão geral das suas finanças
- **Expenses**: Gerenciamento de despesas
- **Incomes**: Gerenciamento de receitas
- **Categories**: Gerenciamento de categorias
- **Reports**: Geração de relatórios
- **Logout**: Sair do sistema

No canto superior direito, você verá seu nome e seu Tenant ID.

## Dashboard

### Visão Geral

O Dashboard apresenta um resumo da sua situação financeira:

- **Total Balance**: Saldo total (receitas - despesas)
- **Total Income**: Soma de todas as receitas
- **Total Expenses**: Soma de todas as despesas

Os valores são exibidos em cores diferentes para facilitar a visualização:
- Verde: Valores positivos
- Vermelho: Valores negativos

### Transações Recentes

O Dashboard também exibe as transações mais recentes:

- **Recent Expenses**: As 5 despesas mais recentes
- **Recent Incomes**: As 5 receitas mais recentes

Para cada transação, são exibidos:
- Descrição
- Data
- Categoria (para despesas) ou Fonte (para receitas)
- Valor

Para ver todas as transações, clique em "View All" em cada seção.

## Gestão de Categorias

As categorias ajudam a organizar suas despesas. Antes de começar a registrar despesas, é recomendável criar algumas categorias.

### Adicionar Categoria

1. Acesse a seção "Categories" no menu principal
2. No formulário à esquerda, preencha:
   - **Name**: Nome da categoria (ex: "Alimentação", "Transporte")
   - **Description**: Descrição opcional da categoria
3. Clique em "Add" para criar a categoria
4. A nova categoria aparecerá na lista à direita

### Editar Categoria

1. Na lista de categorias, clique no ícone de lápis (✏️) ao lado da categoria que deseja editar
2. O formulário será preenchido com os dados da categoria
3. Faça as alterações necessárias
4. Clique em "Update" para salvar as alterações
5. Para cancelar a edição, clique em "Cancel"

### Excluir Categoria

1. Na lista de categorias, clique no ícone de lixeira (🗑️) ao lado da categoria que deseja excluir
2. Confirme a exclusão quando solicitado
3. A categoria será removida da lista

**Nota**: Excluir uma categoria não exclui as despesas associadas a ela.

## Gestão de Despesas

### Adicionar Despesa

1. Acesse a seção "Expenses" no menu principal
2. Clique no botão "Add Expense"
3. Preencha o formulário:
   - **Description**: Descrição da despesa
   - **Amount**: Valor da despesa
   - **Date**: Data da despesa
   - **Category**: Selecione uma categoria da lista
   - **Notes**: Observações opcionais
4. Clique em "Save" para registrar a despesa
5. Você será redirecionado para a lista de despesas

### Editar Despesa

1. Na lista de despesas, clique no ícone de lápis (✏️) ao lado da despesa que deseja editar
2. O formulário será preenchido com os dados da despesa
3. Faça as alterações necessárias
4. Clique em "Update" para salvar as alterações
5. Para cancelar a edição, clique em "Cancel"

### Excluir Despesa

1. Na lista de despesas, clique no ícone de lixeira (🗑️) ao lado da despesa que deseja excluir
2. Confirme a exclusão quando solicitado
3. A despesa será removida da lista

### Filtrar Despesas

Para filtrar despesas por período:

1. Na seção "Expenses", localize o formulário de filtro
2. Preencha:
   - **Start Date**: Data inicial do período
   - **End Date**: Data final do período
3. Clique em "Apply" para filtrar
4. A lista de despesas será atualizada para mostrar apenas as despesas do período selecionado
5. O total de despesas será recalculado com base no filtro

## Gestão de Receitas

### Adicionar Receita

1. Acesse a seção "Incomes" no menu principal
2. Clique no botão "Add Income"
3. Preencha o formulário:
   - **Description**: Descrição da receita
   - **Amount**: Valor da receita
   - **Date**: Data da receita
   - **Source**: Fonte da receita (opcional)
   - **Notes**: Observações opcionais
4. Clique em "Save" para registrar a receita
5. Você será redirecionado para a lista de receitas

### Editar Receita

1. Na lista de receitas, clique no ícone de lápis (✏️) ao lado da receita que deseja editar
2. O formulário será preenchido com os dados da receita
3. Faça as alterações necessárias
4. Clique em "Update" para salvar as alterações
5. Para cancelar a edição, clique em "Cancel"

### Excluir Receita

1. Na lista de receitas, clique no ícone de lixeira (🗑️) ao lado da receita que deseja excluir
2. Confirme a exclusão quando solicitado
3. A receita será removida da lista

### Filtrar Receitas

Para filtrar receitas por período:

1. Na seção "Incomes", localize o formulário de filtro
2. Preencha:
   - **Start Date**: Data inicial do período
   - **End Date**: Data final do período
3. Clique em "Apply" para filtrar
4. A lista de receitas será atualizada para mostrar apenas as receitas do período selecionado
5. O total de receitas será recalculado com base no filtro

## Relatórios

### Gerar Relatório

1. Acesse a seção "Reports" no menu principal
2. Preencha o formulário:
   - **Start Date**: Data inicial do período
   - **End Date**: Data final do período
   - **Group By**: Como os dados devem ser agrupados (por categoria, diário ou mensal)
3. Clique em "Generate Report" para criar o relatório
4. Os resultados serão exibidos abaixo do formulário

### Interpretar Resultados

O relatório gerado apresenta:

- **Total Income**: Soma de todas as receitas no período
- **Total Expenses**: Soma de todas as despesas no período
- **Balance**: Saldo no período (receitas - despesas)

Dependendo da opção de agrupamento selecionada, o relatório pode incluir detalhes adicionais como:
- Despesas por categoria
- Despesas por dia
- Despesas por mês

## Multitenancy

### O que é Tenant ID?

O Expense Manager utiliza um sistema de multitenancy, onde cada usuário pertence a um "tenant" (inquilino). O Tenant ID é um identificador único que separa seus dados dos dados de outros usuários.

Benefícios do sistema de multitenancy:
- Permite que múltiplos usuários ou organizações usem o mesmo sistema
- Mantém os dados isolados e seguros
- Facilita o compartilhamento de dados entre usuários do mesmo tenant

### Como Usar Múltiplos Tenants

Você pode criar contas em diferentes tenants para separar diferentes tipos de finanças:

1. Para criar uma conta em um novo tenant:
   - Faça logout da sua conta atual
   - Acesse a página de registro
   - Use um Tenant ID diferente
   - Complete o registro normalmente

2. Para alternar entre tenants:
   - Faça logout da sua conta atual
   - Faça login usando o email, senha e o Tenant ID correspondente

**Exemplo de uso**:
- Tenant "pessoal" para finanças pessoais
- Tenant "empresa" para finanças empresariais
- Tenant "familia" para finanças familiares compartilhadas

**Importante**: Dados de diferentes tenants são completamente isolados. Você não poderá ver ou acessar dados de um tenant enquanto estiver logado em outro.

---

Esperamos que este manual ajude você a utilizar o Expense Manager de forma eficiente. Se tiver dúvidas ou sugestões, entre em contato com o suporte.