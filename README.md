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
| Eduardo Boeira | [@Boeira22](https://github.com/Boeira22) | Líder do projeto |
| Lucas Fischer | [@lucasfischerazevedo](https://github.com/lucasfischerazevedo) | |
| _a definir_ | | |

## Sobre o projeto

Backend do sistema de gestão de pedidos de uma pizzaria online, em **Java 21 + Spring Boot**, seguindo a
**arquitetura limpa** apresentada em aula. O ponto de partida é o código do estudo de caso
(`ex5-pizzaria-clean-baseT1`), disponibilizado no Moodle.

Estrutura de pacotes (`src/main/java/com/bcopstein/ex4_lancheriaddd_v1/`):

- `Dominio/` — entidades, interfaces de repositório e serviços de domínio
- `Aplicacao/` — casos de uso e objetos de resposta
- `Adaptadores/` — controllers/presenters (apresentação) e implementações de repositório (dados)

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

## Casos de uso

| UC | Descrição | Acesso | Entrega | Status |
|---|---|---|---|---|
| UC1 | Listar cardápios disponíveis | Adm | 09/11 | ⬜ |
| UC2 | Definir o cardápio corrente | Adm | 09/11 | ⬜ |
| UC3 | Listar as políticas de desconto disponíveis | Adm | 09/11 | ⬜ |
| UC4 | Definir a política de desconto corrente | Adm | 09/11 | ⬜ |
| UC5 | Carregar cardápio | Cliente | 09/11 | ⬜ |
| UC6 | Submeter pedido para aprovação | Cliente | 11/11 | ⬜ |
| UC7 | Solicitar status de pedido | Cliente | 11/11 | ⬜ |
| UC8 | Cancelar pedido | Cliente | 11/11 | ⬜ |
| UC9 | Pagar pedido | Cliente | 11/11 | ⬜ |
| UC10 | Listar pedidos entregues entre duas datas | Cliente | 18/11 | ⬜ |
| UC11 | Cadastrar um usuário | Anônimo | 18/11 | ⬜ |
| UC12 | Entrar no sistema | Anônimo | 18/11 | ⬜ |

## Cronograma

| Data | Entrega |
|---|---|
| 26/10/2026 | Definição do trabalho — estudo de caso rodando |
| 09/11/2026 | UC1, UC2, UC3, UC4, UC5 |
| 11/11/2026 | UC6, UC7, UC8, UC9 |
| 16/11/2026 | Banco de dados usando JPA |
| 18/11/2026 | UC10, UC11, UC12 + autenticação + drivers de teste |
| 30/11/2026 | Apresentação (obrigatória) |
