# Museu Treze de Maio — Módulo de Notícias

## Sobre o projeto

O projeto consiste no desenvolvimento de um módulo de notícias para o Museu Treze de Maio, instituição dedicada à preservação e valorização da cultura afro-brasileira em Santa Maria, Rio Grande do Sul.

O sistema permite que a equipe do museu gerencie e publique notícias relacionadas a exposições, eventos, oficinas, atividades culturais e acontecimentos da comunidade, disponibilizando essas informações aos usuários por meio de um feed de notícias.

O projeto foi desenvolvido no contexto da disciplina de Laboratório de Desenvolvimento de Software, do curso de Ciência da Computação da Universidade Franciscana (UFN).

## Objetivos

- Centralizar a divulgação de notícias do museu.
- Facilitar o gerenciamento de conteúdos e categorias.
- Disponibilizar informações aos usuários cadastrados.
- Implementar diferentes níveis de acesso.
- Aplicar os conceitos de Programação Orientada a Objetos.
- Utilizar uma arquitetura organizada e de fácil manutenção.

## Funcionalidades

### Gerenciamento de usuários

- Cadastro de usuários.
- Edição de usuários.
- Login e logout.
- Ativação e desativação de contas.
- Controle de permissões.
- Edição do próprio perfil.
- Alteração de senha.
- Armazenamento seguro de senhas utilizando hash.

### Gerenciamento de categorias

- Cadastro de categorias.
- Listagem de categorias.
- Edição de categorias.
- Exclusão de categorias sem notícias vinculadas.

### Gerenciamento de notícias

- Cadastro e edição de notícias.
- Inserção de imagem de capa.
- Associação de categorias e autores.
- Publicação de notícias.
- Arquivamento de notícias.
- Controle de rascunhos.
- Marcação de notícias em destaque.

### Feed de notícias

- Listagem de notícias publicadas.
- Ordenação por data de publicação.
- Exibição prioritária de notícias em destaque.
- Pesquisa por palavra-chave.
- Filtro por categoria.
- Visualização completa das notícias.

## Perfis de acesso

| Funcionalidade | Administrador | Editor | Leitor |
|---|---|---|---|
| Visualizar feed | Sim | Sim | Sim |
| Pesquisar notícias | Sim | Sim | Sim |
| Editar próprio perfil | Sim | Sim | Sim |
| Gerenciar notícias | Sim | Sim | Não |
| Publicar notícias | Sim | Sim | Não |
| Gerenciar categorias | Sim | Não | Não |
| Gerenciar usuários | Sim | Não | Não |

## Tecnologias utilizadas

- Java 21
- JavaFX
- FXML
- CSS
- Maven
- MySQL
- JDBC
- PreparedStatement
- Padrão DAO
- IntelliJ IDEA
- MySQL Workbench
- Git
- GitHub

## Arquitetura do sistema

O projeto utiliza uma arquitetura organizada em camadas, separando
a interface gráfica, os objetos de domínio e o acesso ao banco de dados.

| Camada | Responsabilidade |
|---|---|
| Model | Representação das entidades do sistema |
| DAO | Operações de acesso ao banco de dados |
| DB | Gerenciamento da conexão JDBC |
| Controller | Controle das interfaces e funcionalidades |
| View | Interfaces gráficas desenvolvidas em FXML |
| Util | Segurança das senhas e controle de sessão |

### Fluxo da aplicação

Interface JavaFX → Controller → DAO → JDBC → MySQL

## Estrutura do projeto

    museu-treze-de-maio/
    ├── MuseuTrezeDeMaio/
    │   ├── src/
    │   │   └── main/
    │   │       ├── java/
    │   │       │   └── br/ufn/museu/
    │   │       │       ├── controller/
    │   │       │       ├── dao/
    │   │       │       ├── db/
    │   │       │       ├── model/
    │   │       │       ├── util/
    │   │       │       └── HelloApplication.java
    │   │       └── resources/
    │   │           └── br/ufn/museu/
    │   │               ├── css/
    │   │               └── view/
    │   ├── config/
    │   ├── database/
    │   │   ├── criacao.sql
    │   │   └── dados_iniciais.sql
    │   ├── pom.xml
    │   └── .gitignore
    └── README.md

## Banco de dados

O sistema utiliza o banco de dados relacional MySQL,
denominado `museu_db`.

O banco é composto por três tabelas principais:

- `usuario`: armazenamento dos usuários e seus perfis de acesso.
- `categoria`: armazenamento das categorias das notícias.
- `noticia`: armazenamento dos conteúdos publicados pelo museu.

### Relacionamentos

- Usuario → Noticia: relacionamento de um para muitos (1:N).
- Categoria → Noticia: relacionamento de um para muitos (1:N).

## Segurança

Foram utilizados mecanismos de segurança para proteger os dados
dos usuários e restringir o acesso às funcionalidades do sistema:

- Armazenamento de senhas utilizando PBKDF2 com salt.
- Verificação de credenciais durante o login.
- Controle de acesso por perfil.
- Bloqueio de autenticação de usuários inativos.
- Utilização de PreparedStatement nas consultas SQL.
- Armazenamento das credenciais do banco em arquivo de configuração externo.
- Utilização do .gitignore para evitar a publicação de credenciais reais.

## Pré-requisitos

Para executar o projeto, é necessário possuir:

- JDK 21.
- MySQL Server.
- IntelliJ IDEA.
- Git.
- MySQL Workbench ou outro cliente MySQL.

As dependências do JavaFX e do MySQL Connector/J são
gerenciadas automaticamente pelo Maven.

## Instalação e execução

### 1. Clonar o repositório

    git clone https://github.com/wilsondebus/museu-treze-de-maio.git

### 2. Abrir o projeto

Abra a pasta `MuseuTrezeDeMaio`, que contém o arquivo
`pom.xml`, no IntelliJ IDEA.

Configure o JDK 21 e aguarde o Maven carregar as dependências.

### 3. Configurar o banco de dados

Abra o MySQL Workbench e execute os scripts disponíveis
na pasta `database`, na seguinte ordem:

1. `criacao.sql`
2. `dados_iniciais.sql`

### 4. Configurar as credenciais

Na raiz do projeto Maven, crie o arquivo
`config/database.properties` com o seguinte conteúdo:

    url=jdbc:mysql://localhost:3306/museu_db
    user=SEU_USUARIO
    password=SUA_SENHA

Substitua os valores pelas credenciais do seu MySQL.

O arquivo de configuração com credenciais reais não deve
ser publicado no GitHub.

### 5. Criar o administrador inicial

Caso ainda não exista um administrador cadastrado,
execute a classe `CriarAdministrador.java`, localizada
no package `util`.

Informe o nome, e-mail e senha solicitados no console.

A senha será armazenada de forma protegida no banco de dados.

### 6. Executar a aplicação

Execute a classe `HelloApplication.java` pelo IntelliJ IDEA.

Utilize as credenciais cadastradas para acessar o sistema.

Caso ocorra um erro ao carregar as configurações do banco,
verifique se o Working Directory da configuração de execução
corresponde à pasta que contém o pom.xml e o diretório config.

## Versionamento

O desenvolvimento colaborativo foi realizado utilizando
Git e GitHub, com branches destinadas à implementação
e integração das funcionalidades.

- `main`: versão principal do projeto.
- `develop`: integração das funcionalidades.
- Branches individuais: desenvolvimento dos integrantes.

Foram utilizados commits, pushes, pulls, pull requests
e merges durante o processo de desenvolvimento.

## Testes

O sistema foi submetido a testes funcionais nos ambientes
de desenvolvimento dos dois integrantes, contemplando:

- Conexão com o banco de dados.
- Autenticação de usuários.
- Cadastro e edição de registros.
- Controle de permissões.
- Publicação e arquivamento de notícias.
- Pesquisa e filtros.
- Visualização de notícias.
- Alteração de perfil e senha.

## Documentação acadêmica

A documentação do projeto contempla:

- Especificação de Requisitos de Software (ERS).
- Requisitos funcionais e não funcionais.
- Casos de uso.
- Diagrama Entidade-Relacionamento (DER).
- Modelo lógico do banco de dados.
- Protótipos das interfaces.
- Relatório final.

## Desenvolvedores

### Wilson Dias Debus

Responsável pelo desenvolvimento das funcionalidades de
gerenciamento de usuários, autenticação, controle de
permissões, categorias e edição de perfil.

GitHub: https://github.com/wilsondebus

### Henrique Flores Hiemer

Responsável pelo desenvolvimento das funcionalidades de
gerenciamento de notícias, publicação, feed, pesquisa,
filtros e visualização completa das notícias.

GitHub: https://github.com/henriquefloresh

### Victor Lima Schirmer Silveira

Responsável pela elaboração dos relatórios e da documentação acadêmica, na modelagem e estruturação do banco de dados e no desenvolvimento das interfaces gráficas do sistema.

GitHub: [vlss20](https://github.com/vlss20)

## Instituição de ensino

- Universidade Franciscana — UFN
- Curso: Ciência da Computação
- Disciplina: Laboratório de Desenvolvimento de Software

---

Projeto desenvolvido para fins acadêmicos.
