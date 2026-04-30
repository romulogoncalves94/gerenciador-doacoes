# Gerenciador de Doacoes

Aplicacao web MVC construida com Spring Boot 4, Thymeleaf, Spring Data JPA e PostgreSQL.  
Permite registrar instituicoes, doadores, beneficiarios e doacoes, com painel de metricas e fluxo de entrega.

---

## Pre-requisitos

| Ferramenta | Versao minima |
|---|---|
| Java | 20 |
| Maven Wrapper | incluido (use `.\mvnw`) |
| PostgreSQL | 14 (somente perfil `prod`) |

> **Perfil `dev` usa H2 em memoria** — nenhuma instalacao de banco de dados e necessaria para rodar e desenvolver localmente.

---

## Perfis de ambiente

O projeto possui dois perfis Spring Boot configurados:

| Perfil | Arquivo | Banco | Quando usar |
|---|---|---|---|
| `dev` | `application-dev.properties` | H2 em memoria | desenvolvimento local e testes manuais |
| `prod` | `application-prod.properties` | PostgreSQL | implantacao em servidor |

O perfil ativo padrao e `dev`, definido em `application.properties`:

```properties
spring.profiles.active=dev
```

---

## Como iniciar o projeto

### Perfil dev (padrao) — sem PostgreSQL

```powershell
# Clonar/abrir o projeto, entrar na pasta raiz e executar:
.\mvnw spring-boot:run
```

A aplicacao sobe em `http://localhost:8080`.  
O banco H2 e criado automaticamente em memoria a cada inicializacao e descartado ao encerrar.

### Console do banco H2 (perfil dev)

Acesse `http://localhost:8080/h2-console` no navegador com as seguintes configuracoes:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:doacoes` |
| User Name | `sa` |
| Password | _(deixar em branco)_ |

### Perfil prod — PostgreSQL

1. Crie o banco de dados no PostgreSQL:

```sql
CREATE DATABASE gerenciador_doacoes;
```

2. Defina as variaveis de ambiente e inicie com o perfil `prod`:

```powershell
# PowerShell
$env:DB_USER = "seu_usuario"
$env:DB_PASS = "sua_senha"
.\mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

> As credenciais nunca devem ser escritas diretamente no arquivo `application-prod.properties`.  
> O perfil `prod` usa `ddl-auto=update` — o schema e criado/atualizado automaticamente na primeira execucao.

### Gerar JAR para implantacao

```powershell
# Gerar o JAR com perfil prod ativo
.\mvnw package -Dspring-boot.run.profiles=prod

# Executar o JAR
$env:DB_USER = "seu_usuario"
$env:DB_PASS = "sua_senha"
java -jar -Dspring.profiles.active=prod target\doacoes-0.0.1-SNAPSHOT.jar
```

---

## Executar os testes automatizados

Os testes usam H2 em memoria via `src/test/resources/application.properties` e nao dependem de PostgreSQL nem de variaveis de ambiente.

```powershell
.\mvnw test
```

---

## Outros comandos uteis

```powershell
# Somente compilar
.\mvnw compile

# Limpar artefatos de build
.\mvnw clean

# Compilar e empacotar sem rodar os testes
.\mvnw package -DskipTests
```

---

## Estrutura dos arquivos de configuracao

```
src/main/resources/
├── application.properties          # base: nome da aplicacao, perfil ativo, i18n
├── application-dev.properties      # H2 em memoria, console habilitado, show-sql=true
├── application-prod.properties     # PostgreSQL via variaveis de ambiente DB_USER / DB_PASS
└── messages.properties             # mensagens de validacao em portugues

src/test/resources/
└── application.properties          # H2 isolado para testes automatizados
```

---

## Navegacao pelo sistema

Apos iniciar a aplicacao em `http://localhost:8080`, as rotas disponiveis sao:

| Pagina | URL | Descricao |
|---|---|---|
| Login | `/login` | Tela inicial de acesso (apenas visual) |
| Dashboard | `/` | Painel com metricas e ultimas doacoes |
| Doacoes | `/doacoes` | Lista com filtros por status, categoria, instituicao e periodo |
| Nova doacao | `/doacoes/nova` | Formulario de registro |
| Editar doacao | `/doacoes/{id}/editar` | Disponivel somente enquanto status for PENDENTE |
| Entregar doacao | `/doacoes/{id}/entregar` | Selecionar beneficiario e confirmar entrega |
| Doadores | `/doadores` | Lista com busca por nome |
| Novo doador | `/doadores/novo` | Formulario de cadastro |
| Beneficiarios | `/beneficiarios` | Lista com busca por nome |
| Novo beneficiario | `/beneficiarios/novo` | Formulario de cadastro |
| Instituicoes | `/instituicoes` | Lista de instituicoes parceiras |
| Nova instituicao | `/instituicoes/nova` | Formulario de cadastro |
| Console H2 | `/h2-console` | Disponivel somente no perfil `dev` |

---

## Regras de negocio principais

- Toda doacao nasce com status **PENDENTE**
- Uma doacao so pode ser entregue se um beneficiario for selecionado
- Apos entregue, a doacao nao pode ser editada nem excluida
- Instituicoes, doadores e beneficiarios com doacoes vinculadas nao podem ser excluidos
- CNPJ de instituicao e unico; CPF de doador e beneficiario e unico quando informado

---

## Escopo fora desta versao

- Autenticacao e autorizacao reais
- API REST separada
- Exportacao de relatorios (PDF, CSV)
- Entrega parcial de doacoes
- Notificacoes por e-mail

