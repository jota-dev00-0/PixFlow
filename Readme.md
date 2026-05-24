# PixFlow

Sistema de transferência financeira entre contas inspirado no funcionamento do Pix.  
Este repositório cobre as **Fases 1, 2 e 3** do roadmap: CRUD de contas, transferências financeiras, histórico de transações e processamento assíncrono utilizando Kafka.

## Stack

| Camada | Tecnologia |
|---|---|
| Backend | Java 21 + Spring Boot 4 |
| Persistência | PostgreSQL 16 |
| Mensageria | Apache Kafka |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Mapeamento | MapStruct |
| Boilerplate | Lombok |
| Containerização | Docker Compose |

---

## Arquitetura

O fluxo de transferências utiliza processamento assíncrono baseado em eventos:

1. A API recebe uma solicitação de transferência.
2. Uma transação é criada com status inicial `PENDING`.
3. Um evento é publicado em um tópico Kafka.
4. Um consumer Kafka processa a transação:
    - valida saldo
    - debita a conta de origem
    - credita a conta de destino
    - atualiza o status da transação para `SUCCESS` ou `FAILED`

Essa abordagem desacopla o processamento financeiro da camada HTTP e aproxima o projeto de arquiteturas orientadas a eventos utilizadas em sistemas financeiros reais.

---

## Pré-requisitos

- Java 21+
- Docker e Docker Compose

---

## Como rodar

### 1. Suba os containers

```bash
docker compose up -d
```

Isso iniciará:

- PostgreSQL
- Apache Kafka
- Zookeeper

---

### 2. Execute a aplicação

```bash
./mvnw spring-boot:run
```

O Flyway aplicará automaticamente as migrations e criará as tabelas necessárias.

A API estará disponível em:

```text
http://localhost:8080
```

---

## Endpoints

### Contas

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/accounts` | Cria uma nova conta |
| `GET` | `/accounts` | Lista todas as contas |
| `GET` | `/accounts/{id}` | Retorna uma conta pelo ID |

---

### Transferências

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/transfers` | Solicita uma transferência |
| `GET` | `/transactions` | Lista todas as transações |
| `GET` | `/transactions/{transactionId}` | Busca transação por UUID |

---

## Exemplos de uso

### Criar conta — `POST /accounts`

```json
{
  "ownerName": "João Rangel",
  "balance": 1000.00
}
```

---

### Solicitar transferência — `POST /transfers`

```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 250.00
}
```

---

### Exemplo de resposta de transação

```json
{
  "transactionId": "2f4b601c-5a92-4b0a-a092-eba91670c0f9",
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 250.00,
  "status": "SUCCESS",
  "createdAt": "2026-05-23T14:43:25"
}
```

---

## Regras de negócio

- Saldo negativo não é permitido.
- Transferências acima do saldo disponível recebem status `FAILED`.
- Toda transferência gera um registro em `transactions`.
- Cada transação possui um `transactionId` UUID único.
- O processamento financeiro ocorre de forma assíncrona via Kafka.
- Transferências iniciam com status `PENDING` até serem processadas pelo consumer.

---

## Estrutura do projeto

```text
src/
└── main/
    ├── java/com/jota/pix_flow/
    │   ├── controller/
    │   ├── service/
    │   ├── repository/
    │   ├── entity/
    │   ├── dto/
    │   ├── mapper/
    │   ├── kafka/
    │   │   ├── producer/
    │   │   ├── consumer/
    │   │   └── config/
    │   └── exception/
    └── resources/
        ├── application.properties
        └── db/migration/
```

---

## Fluxo de processamento

```text
Client Request
      │
      ▼
REST API (/transfers)
      │
      ▼
Transaction created (PENDING)
      │
      ▼
Kafka Producer
      │
      ▼
Kafka Topic
      │
      ▼
Kafka Consumer
      │
      ├── Valida saldo
      ├── Debita conta origem
      ├── Credita conta destino
      └── Atualiza status
      │
      ▼
Database updated
```

---

## Roadmap

- [x] Fase 1 — CRUD de contas + transferência simples
- [x] Fase 2 — Histórico de transações
- [x] Fase 3 — Integração com Kafka (Producer e Consumer)
- [ ] Fase 4 — Locks distribuídos com Redis
- [ ] Fase 5 — Idempotência usando Redis

---

## Objetivo do projeto

O PixFlow foi desenvolvido com foco em estudo de:

- arquitetura orientada a eventos
- mensageria com Kafka
- processamento assíncrono
- transações financeiras
- consistência de dados
- boas práticas com Spring Boot
- integração entre serviços
