# Trabalho Final — Backend de uma Tele Pizza

Trabalho final de **Fundamentos de Desenvolvimento de Software (FDS)** — 2026/2.

| | |
|---|---|
| **Instituição** | Pontifícia Universidade Católica do Rio Grande do Sul (PUCRS) — Escola Politécnica |
| **Curso** | Ciência da Computação |
| **Disciplina** | Fundamentos de Desenvolvimento de Software |
| **Turma** | 320 |
| **Professor** | Alexandre Agustini |
| **Semestre** | 2026/2 |

## Equipe

| Nome | GitHub | Papel |
|---|---|---|
| Eduardo Boeira | [@Boeira22](https://github.com/Boeira22) | Líder do projeto — UC1 a UC6, UC9, UC12 + autenticação, JPA, testes do Submeter Pedido |
| Lucas Fischer | [@lucasfischerazevedo](https://github.com/lucasfischerazevedo) | Desenvolvedor — UC7, UC8, UC10, UC11, testes de descontos e impostos |

## Sobre o projeto

Backend do sistema de gestão de pedidos de uma pizzaria online, em **Java 21 + Spring Boot**, seguindo a
**arquitetura limpa** apresentada em aula. O ponto de partida é o código do estudo de caso
(`ex5-pizzaria-clean-baseT1`), disponibilizado no Moodle. Toda a persistência é feita com **JPA** (banco H2).

Estrutura de pacotes (`src/main/java/com/bcopstein/ex4_lancheriaddd_v1/`):

- `Dominio/` — entidades, interfaces de repositório e serviços de domínio (pedidos, estoque, cardápio,
  cozinha, entrega, pagamento, impostos, descontos, clientes e autenticação)
- `Aplicacao/` — casos de uso, requests e responses
- `Adaptadores/` — controllers/presenters e o interceptor de autenticação (apresentação);
  repositórios JPA e de sessões (dados)
- `Configuracao/` — beans gerais (relógio, BCrypt) e registro do interceptor de autenticação

## Como rodar

```bash
./mvnw spring-boot:run      # Windows: mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`. O console do banco H2 fica em `http://localhost:8080/h2`
(JDBC URL `jdbc:h2:mem:pizzadb`, usuário `sa`, sem senha).

Testes:

```bash
./mvnw test
```

### Configuração por variáveis de ambiente

| Variável | Padrão | Uso |
|---|---|---|
| `LEI_IMPOSTO` | `Lei-2017` | Lei de imposto usada (`Lei-2017` = 10% único, `Lei-1903` = gradual) |
| `ADMIN_USUARIO` | `admin` | Usuário do administrador |
| `ADMIN_SENHA_HASH` | hash BCrypt de `admin123` | Senha do administrador (somente o hash) |

## Autenticação (UC12)

1. Entrar: `POST /auth/login` com `{"usuario": "...", "senha": "..."}` → devolve `{"token", "usuario", "perfil"}`.
2. Enviar o token nas demais chamadas: header `Authorization: Bearer <token>`.
3. Sair: `POST /auth/logout` (o token deixa de valer).

Regras: `/adm/**` só para **ADMIN**; `/cardapio/**` e `/pedidos/**` só para **CLIENTE**; `/auth/**` e
`POST /clientes` são públicos. Sem token (ou token inválido) → `401`; perfil errado → `403`.
Os pedidos (UC6 e UC10) são sempre do cliente logado — o CPF vem da sessão.

Usuários de exemplo (`data.sql`): `huguinho` / `123`, `luizinho` / `123` (clientes) e `admin` / `admin123`.
As senhas ficam no banco apenas como hash BCrypt.

## Casos de uso

| UC | Descrição | Acesso | Endpoint | Status |
|---|---|---|---|---|
| UC1 | Listar cardápios disponíveis | Adm | `GET /adm/cardapios` | ✅ |
| UC2 | Definir o cardápio corrente | Adm | `PUT /adm/cardapios/{id}/corrente` | ✅ |
| UC3 | Listar as políticas de desconto disponíveis | Adm | `GET /adm/descontos` | ✅ |
| UC4 | Definir a política de desconto corrente | Adm | `PUT /adm/descontos/{codigo}/corrente` | ✅ |
| UC5 | Carregar cardápio | Cliente | `GET /cardapio/corrente` | ✅ |
| UC6 | Submeter pedido para aprovação | Cliente | `POST /pedidos` | ✅ |
| UC7 | Solicitar status de pedido | Cliente | `GET /pedidos/{id}/status` | ✅ |
| UC8 | Cancelar pedido | Cliente | `PUT /pedidos/{id}/cancelar` | ✅ |
| UC9 | Pagar pedido | Cliente | `POST /pedidos/{id}/pagamento` | ✅ |
| UC10 | Listar pedidos entregues entre duas datas | Cliente | `GET /pedidos/entregues?inicio=AAAA-MM-DD&fim=AAAA-MM-DD` | ✅ |
| UC11 | Cadastrar um usuário | Anônimo | `POST /clientes` | ✅ |
| UC12 | Entrar no sistema | Anônimo | `POST /auth/login` | ✅ |

Exemplo de pedido (UC6):

```json
POST /pedidos
Authorization: Bearer <token>

{ "itens": [ { "produtoId": 1, "quantidade": 2 }, { "produtoId": 3, "quantidade": 1 } ] }
```

Resposta `200` (aprovado) com `valor`, `desconto`, `impostos` e `valorCobrado`, ou `409` (negado) com a lista
`itensIndisponiveis`.

### Impostos e descontos

- **Impostos** (escolhidos pela variável `LEI_IMPOSTO`): `Lei-2017` (imposto único de 10%) e `Lei-1903` (gradual).
- **Descontos** (escolhidos pelo endpoint do UC4): `PromocaoVerao` (10% em dez/jan/fev), `ClienteFiel`
  (7% para quem fez mais de 3 pedidos nos últimos 20 dias) e `PedidoGrande` (5% a partir de 10 unidades).

## Testes

Os casos de teste estão especificados em comentário no início de cada driver de teste.

| Alvo (exigido no enunciado) | Unitário | Integração |
|---|---|---|
| Estratégias de desconto | `PromocaoVeraoTest`, `ClienteFielTest`, `PedidoGrandeTest` | `DescontosIntegracaoTest` |
| Serviço de descontos | `DescontoServiceTest` | `DescontosIntegracaoTest` |
| Serviço de impostos | `ImpostoServiceTest`, `ImpostoUnicoTest`, `ImpostoGradualTest` | `ImpostoServiceIntegracaoTest`, `ImpostoServiceLeiConfiguradaIntegracaoTest` |
| Caso de uso Submeter Pedido | `SubmeterPedidoUCTest` | `SubmeterPedidoIntegracaoTest` |

Também há testes de cadastro (`ClienteServiceTest`, `CadastroClienteIntegracaoTest`), de autenticação
(`AutenticacaoIntegracaoTest`) e de status/cancelamento/entregues (`PedidoServiceAcompanhamentoTest`).

## Cronograma

| Data | Entrega | Status |
|---|---|---|
| 26/10/2026 | Definição do trabalho — estudo de caso rodando | ✅ |
| 09/11/2026 | UC1, UC2, UC3, UC4, UC5 | ✅ |
| 11/11/2026 | UC6, UC7, UC8, UC9 | ✅ |
| 16/11/2026 | Banco de dados usando JPA | ✅ |
| 18/11/2026 | UC10, UC11, UC12 + autenticação + drivers de teste | ✅ |
| 30/11/2026 | Apresentação (obrigatória) | |
