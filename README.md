<div align="center">

# AgroCiclo

**Sistema web de gestão rural que reúne a produção, as tarefas, o estoque e as finanças de uma fazenda.**

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00)](#tecnologias)
[![Spring Boot 3.5.7](https://img.shields.io/badge/Spring%20Boot-3.5.7-6DB33F?logo=springboot&logoColor=white)](#tecnologias)
[![PostgreSQL](https://img.shields.io/badge/Banco-PostgreSQL-4169E1?logo=postgresql&logoColor=white)](#como-executar)
[![Licença MIT](https://img.shields.io/badge/Licen%C3%A7a-MIT-lightgrey)](#licença)

[Executar localmente](#como-executar) · [Exemplos de uso](#exemplos-de-uso) · [Testes](#testes-e-validação) · [Equipe](#equipe)

</div>

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Módulos e perfis de acesso](#módulos-e-perfis-de-acesso)
- [Como executar](#como-executar)
- [Exemplos de uso](#exemplos-de-uso)
- [Como funciona](#como-funciona)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Tecnologias](#tecnologias)
- [Testes e validação](#testes-e-validação)
- [Documentação, equipe e licença](#documentação)

## Sobre o projeto

Na rotina de uma fazenda, a mesma operação pode afetar várias áreas. Quando uma compra de insumos é recebida, por exemplo, o AgroCiclo registra a entrada no estoque e gera uma obrigação a pagar. A saída no fluxo de caixa só aparece quando o pagamento é registrado.

O projeto foi desenvolvido na disciplina de **Engenharia de Software (T01)** da **Universidade Federal de Sergipe (UFS)**. A aplicação permite que proprietários, gerentes e operadores acompanhem os registros da fazenda conforme as permissões de cada perfil.

## Módulos e perfis de acesso

| Módulo | Principais operações |
|---|---|
| Cadastros gerais | Propriedades, cargos, funcionários e trilha de auditoria |
| Agricultura | Talhões, safras, etapas de cultivo, manejo e colheita |
| Pecuária | Animais, lotes, pastagens, movimentações, pesagens e produção |
| Sanidade animal | Calendário sanitário, agendamentos e aplicações |
| Maquinário e frota | Máquinas, manutenção, abastecimento e horas de uso |
| Estoque e compras | Fornecedores, compras recebidas, itens, partidas e movimentações de estoque |
| Gestão de pessoas | Atribuição, execução e acompanhamento de tarefas de campo |
| Financeiro e custos | Receitas, despesas, liquidações, apuração de custos e fluxo de caixa |
| Dashboard e relatórios | Indicadores, relatórios e alertas preventivos |
| Acesso e segurança | Cadastro de contas, permissões e atualização do perfil |

| Perfil | O que faz |
|---|---|
| **Proprietário** | Cria a conta e cadastra propriedades. Gerencia usuários, acessos e operações nas fazendas sob sua administração. |
| **Gerente de Campo** | Planeja e acompanha operações de campo, gerencia cadastros autorizados e atribui tarefas na fazenda vinculada. |
| **Operador** | Consulta as próprias tarefas e registra operações permitidas, como execução de atividades, aplicações e pesagens. |

## Como executar

### Pré-requisitos

- **JDK 21**
- **PostgreSQL** em execução
- **Git** para clonar o repositório

O Maven Wrapper está incluído no projeto. A primeira execução precisa de acesso à internet para baixar o Maven e as dependências.

### 1. Abra a pasta da aplicação

No PowerShell, execute:

```powershell
git clone https://github.com/Gustaahhh/AgroCiclo.git
cd .\AgroCiclo
```

Se o repositório já estiver clonado, abra o terminal na raiz, onde fica o `pom.xml`.

### 2. Prepare o banco de dados

Crie um banco vazio chamado `agrociclo` no PostgreSQL, pelo pgAdmin ou pelo `psql`:

```sql
CREATE DATABASE agrociclo;
```

No PowerShell, configure a conexão para esta sessão do terminal:

```powershell
$env:DB_URL = 'jdbc:postgresql://localhost:5432/agrociclo'
$env:DB_USER = 'postgres'
$env:DB_PASSWORD = Read-Host 'Senha do PostgreSQL'
```

Ajuste a porta e o usuário se forem diferentes na sua instalação. O `docker-compose.yml` do projeto configura o PostgreSQL na porta **5433** do computador. Se estiver usando esse banco, troque a porta em `DB_URL`.

### 3. Inicie a aplicação

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS, exporte `DB_URL`, `DB_USER` e `DB_PASSWORD` no terminal e execute `./mvnw spring-boot:run`.

O Flyway aplica as migrations ao iniciar. Abra **[http://localhost:8081/](http://localhost:8081/)** para criar uma conta de proprietário. Quem já tem conta pode usar a **[tela de login](http://localhost:8081/fazendaweb/login.html)**.

## Exemplos de uso

### Configurar a primeira fazenda

1. Crie uma conta de proprietário na página inicial e entre no sistema.
2. Cadastre a propriedade. Ela fica vinculada à conta.
3. Cadastre os cargos e os funcionários necessários.
4. Em **Acesso e Segurança**, crie os logins de gerente e operador e vincule-os à propriedade autorizada.

### Registrar o recebimento de uma compra

1. Cadastre o fornecedor e o item de estoque.
2. Em **Estoque e Compras**, registre a compra recebida e informe os itens, quantidades e valores.
3. Confira a entrada no estoque e o lançamento a pagar no financeiro.
4. Quando o pagamento ocorrer, registre a liquidação para atualizar o saldo e o fluxo de caixa.

## Como funciona

```mermaid
flowchart TD
    UI["Interface web"] --> API["Controladores Spring Boot"]
    API --> SEC["Sessão e permissões"]
    API --> SVC["Serviços de negócio"]
    SVC --> JPA["Repositórios JPA"]
    JPA --> DB["PostgreSQL"]
    SVC --> Q["Fila de relatórios e alertas"]
    Q --> DB
    Q --> SMTP["Envio de alertas por e-mail"]
```

O Spring Boot serve a interface HTML, CSS e JavaScript e recebe as requisições da API. Os serviços verificam o perfil e a propriedade vinculada antes de executar as regras de negócio. As operações de escrita que exigem idempotência usam uma chave de reenvio para evitar registros duplicados. A fila de trabalhos persiste os pedidos de relatórios e os envios de alertas.

## Estrutura do repositório

```text
AgroCiclo/
├── README.md                       # Guia do projeto
├── pom.xml                         # Build e dependências
├── mvnw / mvnw.cmd                 # Maven Wrapper
├── docs/                           # Documentação e notas técnicas
├── scripts/verificar_front.py      # Conferência do frontend
└── src/
    ├── main/
    │   ├── java/com/ufs/gestaofazenda/
    │   │   ├── Config/
    │   │   ├── Controller/
    │   │   ├── DTO/
    │   │   ├── Entity/
    │   │   ├── Repository/
    │   │   └── Service/
    │   └── resources/
    │       ├── application.properties
    │       ├── db/migration/        # Migrations Flyway
    │       └── static/             # Páginas e recursos do frontend
    └── test/                       # Testes de integração e migração
```

## Tecnologias

| Tecnologia | Uso no AgroCiclo |
|---|---|
| **Java 21 e Spring Boot 3.5.7** | Backend, API web e entrega dos arquivos estáticos |
| **Spring Security** | Autenticação por sessão, autorização por perfil e proteção CSRF |
| **Spring Data JPA e PostgreSQL** | Persistência dos registros da aplicação |
| **Flyway** | Versionamento e execução das migrations do banco |
| **HTML, CSS e JavaScript** | Interface responsiva e integração com a API |
| **Maven e JUnit** | Build e testes automatizados |

## Testes e validação

Na revisão da versão de entrega, **25 testes passaram em Linux com PostgreSQL isolado**. A verificação do frontend percorreu **71 páginas HTML** e **17 scripts JavaScript**, com sintaxe válida e sem referências locais ausentes.

| Cenário coberto | O que é verificado |
|---|---|
| Acesso | Isolamento entre propriedades e restrição de operações por perfil |
| Estoque e finanças | A compra gera entrada e obrigação financeira. A liquidação atualiza o saldo. |
| Reenvio e histórico | Repetir uma operação protegida não gera duplicidade. A mudança de situação preserva o histórico. |
| Relatórios | JSON, CSV e PDF são produzidos com os mesmos dados |
| Banco de dados | As migrations preservam dados existentes e o Hibernate valida o esquema final |

Para rodar a suíte, crie um banco exclusivo de testes, por exemplo `agrociclo_teste`. Na raiz do repositório, execute:

```powershell
$env:AGROCICLO_TEST_DB_PASSWORD = Read-Host 'Senha do PostgreSQL de testes'
.\mvnw.cmd "-Dspring.datasource.url=jdbc:postgresql://localhost:5432/agrociclo_teste" "-Dspring.datasource.username=postgres" verify
```

Use `./mvnw` no Linux ou macOS. O teste com PostgreSQL embarcado é habilitado apenas no Linux.

Para conferir as referências locais do frontend com Python 3, rode `python scripts/verificar_front.py`. O script também verifica a sintaxe dos arquivos JavaScript quando o Node.js está disponível.

### Notas de execução

- Para enviar alertas por e-mail, configure o servidor SMTP por meio de `SPRING_MAIL_HOST`, `SPRING_MAIL_PORT` e das credenciais correspondentes. A consulta dos alertas na interface é um fluxo separado.
- A execução descrita aqui é local. HTTPS e backup diário são requisitos da implantação de produção.

## Documentação

A documentação acadêmica apresenta os requisitos, os casos de uso, os diagramas de classes, atividades e sequência, o mapeamento objeto-relacional e os protótipos das telas.

- [Fonte LaTeX incluída no repositório](docs/main.tex)
- [Migrations do banco](src/main/resources/db/migration/)

## Equipe

| Integrantes |
|---|
| Alison Antônio Carvalho Silva |
| Evilyn Aquino dos Santos |
| Gustavo da Conceição Silva |
| Lucas Thiery Oliveira dos Santos |
| Marcos Antonio Santos Souza |
| Nicolle Rillary Santana Silva |
| Paulo Vinicius de Jesus Cunha |
| Wilson Fernandes Carneiro Junior |

**Orientador:** Prof. Dr. Michel dos Santos Soares · Departamento de Computação, UFS.

## Licença

O código é distribuído sob a [licença MIT](LICENSE).
