# Security JWT API

Projeto 1 de portfólio focado em autenticação, autorização e boas práticas básicas de segurança usando Spring Boot, Spring Security, JWT, BCrypt, Bean Validation, H2 e OpenAPI/Swagger.

## Objetivo

Construir uma API REST stateless com cadastro de usuário, login com JWT, controle de acesso por roles e respostas de erro seguras e padronizadas.

## Stack

- Java 21
- Spring Boot 4
- Spring Security
- Spring Data JPA
- H2 Database
- JWT com JJWT
- BCrypt
- Bean Validation
- Springdoc OpenAPI
- Maven Wrapper

## Funcionalidades

- Cadastro de usuários com senha criptografada usando BCrypt.
- Login com geração de JWT.
- JWT com expiração configurável.
- Controle de acesso por role `USER` e `ADMIN`.
- DTOs para entrada e saída, sem expor a entidade diretamente.
- Resposta de cadastro sem retornar senha.
- Validação de entrada com mensagens claras.
- Tratamento global de erros de validação e requisição inválida.
- Tratamento seguro para `401 Unauthorized` e `403 Forbidden`.
- Logs de auditoria para cadastro, login, token inválido e acesso negado.
- Swagger/OpenAPI habilitado para documentação interativa.

## Como executar

```bash
./mvnw spring-boot:run
```

Se a porta `8080` estiver ocupada:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

H2 Console:

```text
http://localhost:8080/h2-console
```

Dados do H2:

```text
JDBC URL: jdbc:h2:mem:testdb
Username: sa
Password: 123
```

## Configuração JWT

A expiração padrão do token é de 1 hora:

```properties
jwt.expiration-in-millis=3600000
```

Para testar expiração rapidamente, execute a aplicação com token de 1 segundo:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8081 --jwt.expiration-in-millis=1000"
```

## Endpoints

| Método | Rota | Acesso | Descrição |
| --- | --- | --- | --- |
| `POST` | `/users` | Público | Cria usuário |
| `POST` | `/auth/login` | Público | Autentica e gera JWT |
| `GET` | `/api/user/profile` | `USER` ou `ADMIN` | Teste de área de usuário |
| `GET` | `/api/admin/dashboard` | `ADMIN` | Teste de área administrativa |

## Exemplos

### Criar usuário ADMIN

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"hugo","password":"123456","role":"ADMIN"}'
```

Resposta esperada:

```json
{
  "id": 1,
  "username": "hugo",
  "role": "ADMIN"
}
```

A senha não é retornada.

### Criar usuário USER

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"maria","password":"123456","role":"USER"}'
```

### Login

```bash
curl -i -X POST http://localhost:8080/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username":"hugo","password":"123456"}'
```

Resposta esperada:

```json
{
  "token": "eyJ...",
  "tokenType": "Bearer",
  "expiresInSeconds": 3600,
  "expiresAt": "2026-05-02T01:00:00Z"
}
```

### Acessar endpoint protegido

```bash
TOKEN="cole-o-token-aqui"

curl -i http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer $TOKEN"
```

## Testes manuais de segurança

### 1. Token ausente

```bash
curl -i http://localhost:8080/api/user/profile
```

Resultado esperado: `401 Unauthorized`.

```json
{
  "title": "Não autenticado",
  "detail": "Token ausente, inválido ou expirado",
  "status": 401
}
```

### 2. Token inválido

```bash
curl -i http://localhost:8080/api/user/profile \
  -H 'Authorization: Bearer token-invalido'
```

Resultado esperado: `401 Unauthorized`.

```json
{
  "title": "Token inválido",
  "detail": "Token ausente, inválido ou expirado",
  "status": 401
}
```

### 3. Token expirado

Execute com expiração curta:

```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--server.port=8081 --jwt.expiration-in-millis=1000"
```

Crie um usuário, faça login, aguarde mais de 1 segundo e use o token:

```bash
curl -i http://localhost:8081/api/user/profile \
  -H "Authorization: Bearer $TOKEN"
```

Resultado esperado: `401 Unauthorized`.

### 4. Acesso negado por role

Faça login com um usuário `USER` e tente acessar `/api/admin/dashboard`:

```bash
curl -i http://localhost:8080/api/admin/dashboard \
  -H "Authorization: Bearer $TOKEN_USER"
```

Resultado esperado: `403 Forbidden`.

```json
{
  "title": "Acesso negado",
  "detail": "Você não tem permissão para acessar este recurso",
  "status": 403
}
```

### 5. Validação de entrada

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"hu","password":"123","role":"ADMIN"}'
```

Resultado esperado: `400 Bad Request` com mapa `errors`.

### 6. Role inválida

```bash
curl -i -X POST http://localhost:8080/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"root","password":"123456","role":"ROOT"}'
```

Resultado esperado: `400 Bad Request`.

## Logs de auditoria

Eventos registrados no log da aplicação:

- `AUDIT user_created`: cadastro de usuário.
- `AUDIT login_success`: login válido.
- `AUDIT login_failed`: login inválido por usuário inexistente ou senha incorreta.
- `AUDIT invalid_token`: requisição com Bearer token inválido ou expirado.
- `AUDIT authentication_required`: tentativa de acesso sem autenticação válida.
- `AUDIT access_denied`: usuário autenticado sem permissão suficiente.

Os logs não registram senha nem token completo.

## Riscos mitigados

| Risco | Mitigação aplicada |
| --- | --- |
| Exposição de senha em resposta HTTP | `UserResponse` não possui campo `password` |
| Cliente controlando entidade interna | Controllers usam DTOs de request/response |
| Senha armazenada em texto puro | BCrypt antes de persistir |
| Roles inválidas ou digitadas incorretamente | Enum `UserRole` com valores `USER` e `ADMIN` |
| Entrada inválida chegando ao serviço | Bean Validation em DTOs com `@Valid` |
| Enum inválido gerando stack trace para cliente | Handler para `HttpMessageNotReadableException` |
| Erros de validação inconsistentes | `GlobalExceptionHandler` com `ProblemDetail` |
| Vazamento de detalhes internos em 401/403 | Handlers específicos do Spring Security |
| Uso de token expirado | JWT com claim `exp` validado pelo parser |
| Requisição com token adulterado | Assinatura HMAC validada em todo request protegido |
| Falta de rastreabilidade básica | Logs de auditoria para eventos sensíveis |

## Decisões de segurança

- API stateless: sem sessão HTTP no servidor.
- JWT enviado via header `Authorization: Bearer <token>`.
- `hasRole("ADMIN")` e `hasAnyRole("USER", "ADMIN")` controlam autorização por endpoint.
- Mensagens de login inválido não distinguem usuário inexistente de senha incorreta para reduzir enumeração de usuários.
- O projeto usa H2 em memória para estudo; não é configuração de produção.
- A chave JWT está no código por simplicidade didática; em produção deve vir de variável de ambiente ou secret manager.

## Estrutura principal

```text
src/main/java/com/hugo/security/jwt
├── config
├── controller
│   └── dto
├── exception
├── model
├── repository
├── security
│   └── handler
└── service
```

## Status do Projeto 1

Projeto fechado como peça de portfólio para demonstrar fundamentos de segurança em APIs Java:

- autenticação com JWT
- autorização por RBAC
- criptografia de senha
- validação de entrada
- tratamento seguro de erros
- logs de auditoria
- documentação de riscos mitigados
- testes manuais reproduzíveis via `curl`

## Próximos passos possíveis

- Mover segredo JWT para variável de ambiente.
- Criar testes automatizados com MockMvc para 401, 403, token inválido e validação.
- Adicionar refresh token.
- Adicionar migrations com Flyway ou Liquibase.
- Trocar H2 por PostgreSQL em perfil de desenvolvimento.
