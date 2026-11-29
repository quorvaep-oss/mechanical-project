# API Oficina Mecânica de Pesados

Backend de um sistema para oficina mecânica geral de **veículos pesados** (caminhões 3/4 até bitrem e rodotrem).
Cuida de clientes, frota (cavalos mecânicos, implementos e caminhões rígidos), composições, ordens de serviço,
orçamentos com aprovação parcial, execução pelos mecânicos, estoque de peças e pagamentos.

Projeto de estudo de **API REST, JPA, Spring Security (JWT) e consumo de APIs externas**.

## Tecnologias

| | |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 4 (Web MVC, Data JPA, Validation, Security, Cache) |
| Segurança | OAuth2 Resource Server com JWT (HS256), autorização por perfil com `@PreAuthorize` |
| Banco | PostgreSQL 17 + Flyway (migrations versionadas) |
| Documentação | springdoc-openapi (Swagger UI) |
| APIs externas | ViaCEP, BrasilAPI (CNPJ), Tabela FIPE (caminhões) |
| Testes | JUnit 5, AssertJ, Mockito, MockMvc, Testcontainers |
| Dev | Docker Compose, Lombok, DevTools |

## Como rodar

Pré-requisitos: **JDK 21** e **Docker Desktop** aberto.

```bash
./mvnw spring-boot:run        # Linux/macOS/Git Bash
.\mvnw.cmd spring-boot:run    # Windows (PowerShell/CMD)
```

O Spring sobe o PostgreSQL do `compose.yaml` sozinho (Docker Compose Support), o Flyway cria as tabelas e,
na primeira vez, é criado o administrador:

| E-mail | Senha |
|---|---|
| `admin@oficina.local` | `admin12345` |

- Swagger: <http://localhost:8080/swagger-ui.html>
- Faça `POST /auth/login`, copie o `token` e clique em **Authorize** no Swagger.

## Variáveis de ambiente

Os valores padrão servem para desenvolvimento (profile `dev`). Em produção, defina todas. Veja `.env.example`.

| Variável | Descrição | Padrão (dev) |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev`, `test` ou `prod` | `dev` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | Banco | `localhost` / `5432` / `mecanica` |
| `DB_USER` / `DB_PASSWORD` | Credenciais do banco | `mecanica` / `mecanica` |
| `JWT_SECRET` | Chave HMAC do JWT (mín. 32 caracteres) | chave de dev |
| `JWT_EXPIRACAO_MINUTOS` | Validade do token | `480` |
| `ADMIN_NOME` / `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Admin criado na 1ª inicialização | ver tabela acima |

## Perfis de acesso

| Recurso | ADMIN | CHEFE_OFICINA | RECEPCAO | MECANICO |
|---|:-:|:-:|:-:|:-:|
| Usuários | ✅ | listar | ❌ | ❌ |
| Clientes, veículos, composições | ✅ | ✅ | ✅ | leitura |
| Catálogo, peças, estoque | ✅ | ✅ | leitura | leitura |
| Abrir OS, orçamentos, aprovação | ✅ | ✅ | ✅ | ❌ |
| Atribuir mecânico, concluir e cancelar OS | ✅ | ✅ | ❌ | ❌ |
| Iniciar/concluir serviço, aplicar peça | ✅ | ✅ | ❌ | só os seus |
| Pagamentos e entrega | ✅ | ✅ | ✅ | ❌ |
| Relatórios | ✅ | ✅ | ❌ | ❌ |

## Fluxo da ordem de serviço

```
ABERTA → EM_DIAGNOSTICO → AGUARDANDO_APROVACAO → APROVADA → EM_EXECUCAO ⇄ AGUARDANDO_PECA
                               │  ▲                              │
                 (reprovado) ◄─┘  └── orçamento complementar ◄───┘
EM_EXECUCAO → CONCLUIDA → FATURADA (pagamento quitado) → ENTREGUE
CANCELADA: de qualquer status antes de FATURADA (peças aplicadas voltam ao estoque)
```

1. `POST /ordens-servico`: check-in de uma ou mais unidades, ou de uma composição inteira (km, combustível, avarias).
2. `PATCH /ordens-servico/{id}/diagnostico`: registra o diagnóstico.
3. `POST /ordens-servico/{id}/orcamentos` + itens de serviço/peça por **unidade (placa)** + `/enviar`.
4. `POST .../orcamentos/{id}/resposta`: aprovação total (`aprovarTodos`) ou parcial (ids dos itens).
5. `PATCH .../itens-servico/{id}/mecanico`, depois o mecânico usa `/iniciar` e `/concluir`. Ele vê sua fila em `GET /mecanicos/me/itens`.
6. `POST .../itens-peca/{id}/aplicar`: baixa automática no estoque (com lock da peça).
7. `POST /ordens-servico/{id}/concluir`, depois `POST .../pagamentos` (aceita várias formas). Ao quitar, a OS vai para **FATURADA**.
8. `POST /ordens-servico/{id}/entregar`.

Também há: histórico por placa (`GET /veiculos/{id}/historico`), filtros de OS (`status`, `clienteId`, `placa`,
`abertaDe`, `abertaAte`) e relatórios em `/relatorios/*`.

## Estrutura (pacotes por módulo)

```
com.api.mecanica
├── config/          OpenAPI, cache, auditoria JPA
├── security/        JWT, login, permissões, usuário logado
├── shared/          exceções (ProblemDetail), validadores (CPF/CNPJ, placa), PageResponse
├── usuario/         funcionários e perfis
├── cliente/         clientes PF/PJ
├── veiculo/         veículos + composicao/
├── catalogo/        serviços da oficina
├── estoque/         peças e movimentações
├── ordemservico/    OS + orcamento/, execucao/, pagamento/, historico/
├── relatorio/       consultas do dashboard
└── integracao/      ViaCEP, BrasilAPI, FIPE
```

Regras seguidas no código:
- O controller só recebe e devolve DTOs. As regras de negócio ficam no service e nas entidades.
- Um módulo usa o **service** de outro, nunca o repository.
- O saldo de estoque só muda pelo `EstoqueService`, e toda alteração gera uma movimentação.
- O schema do banco só muda por **migration nova** (`src/main/resources/db/migration`).

## Testes

```bash
./mvnw test
```

- **Unitários** (sem Spring): máquina de estados da OS, orçamento/aprovação, estoque, pagamentos, composição, CPF/CNPJ.
- **Integração** (`FluxoOrdemServicoIntegracaoTest`): fluxo completo com PostgreSQL real via Testcontainers.
  Exige o Docker rodando.

## Fora do escopo do MVP

Emissão de nota fiscal, apontamento de horas, fotos do checklist, manutenção preventiva por plano,
atendimento a frotistas (faturado/portal do cliente) e frontend.
