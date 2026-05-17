# PixFlow

Sistema de transferência financeira entre contas inspirado no funcionamento do Pix. Este repositório cobre as **Fases 1 e 2** do roadmap: CRUD de contas, transferências simples e histórico de transações.

## Stack

| Camada | Tecnologia |
|---|---|
| Backend | Java 21 + Spring Boot 4 |
| Persistência | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Migrations | Flyway |
| Mapeamento | MapStruct |
| Boilerplate | Lombok |
| Containerização | Docker Compose |

## Pré-requisitos

- Java 21+
- Docker e Docker Compose

## Como rodar

**1. Suba o banco de dados:**
```bash
docker compose up -d
```

**2. Execute a aplicação:**
```bash
./mvnw spring-boot:run
```

O Flyway aplicará automaticamente as migrations e criará as tabelas `accounts` e `transactions`.

A API estará disponível em `http://localhost:8080`.

## Endpoints

### Contas

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/accounts` | Cria uma nova conta |
| `GET` | `/accounts` | Lista todas as contas |
| `GET` | `/accounts/{id}` | Retorna uma conta pelo ID |

### Transferências

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/transfers` | Realiza uma transferência entre contas |
| `GET` | `/transactions` | Lista o histórico de transações |

## Exemplos de uso

**Criar conta — `POST /accounts`:**
```json
{
  "ownerName": "João Rangel",
  "balance": 1000.00
}
```

**Realizar transferência — `POST /transfers`:**
```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 250.00
}
```

## Regras de negócio

- Saldo negativo não é permitido — transferências acima do saldo disponível são registradas com status `FAILED`.
- Toda transferência gera um registro em `transactions` com status `SUCCESS` ou `FAILED`.
- Cada transação possui um `transactionId` UUID único gerado automaticamente.

## Estrutura do projeto

```
src/
└── main/
    ├── java/com/jota/pix_flow/
    │   ├── controller/
    │   ├── service/
    │   ├── repository/
    │   ├── entity/
    │   ├── dto/
    │   └── mapper/
    └── resources/
        ├── application.properties
        └── db/migration/
            └── V1__create_accounts_and_transactions.sql
```

## Roadmap

- [x] Fase 1 — CRUD de contas + transferência simples
- [x] Fase 2 — Histórico de transações
- [ ] Fase 3 — Integração com Kafka (Producer e Consumer)
- [ ] Fase 4 — Locks distribuídos com Redis
- [ ] Fase 5 — Idempotência usando Redis