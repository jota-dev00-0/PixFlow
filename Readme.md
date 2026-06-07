# PixFlow

Sistema de transferência financeira entre contas inspirado no funcionamento do Pix.

Este repositório cobre as **Fases 1, 2, 3, 4 e 5** do roadmap:

* CRUD de contas
* Transferências financeiras
* Histórico de transações
* Processamento assíncrono com Kafka
* Locks distribuídos com Redis
* Idempotência para prevenção de processamento duplicado

## Stack

| Camada                          | Tecnologia                  |
| ------------------------------- | --------------------------- |
| Backend                         | Java 21 + Spring Boot 4     |
| Persistência                    | PostgreSQL 16               |
| Mensageria                      | Apache Kafka                |
| Cache / Coordenação Distribuída | Redis                       |
| ORM                             | Spring Data JPA / Hibernate |
| Migrations                      | Flyway                      |
| Mapeamento                      | MapStruct                   |
| Boilerplate                     | Lombok                      |
| Containerização                 | Docker Compose              |

---

## Arquitetura

O PixFlow utiliza uma arquitetura orientada a eventos para garantir desacoplamento, consistência e segurança em cenários concorrentes.

Fluxo geral:

1. A API recebe uma solicitação de transferência.
2. Uma transação é criada com status `PENDING`.
3. Um evento é publicado em um tópico Kafka.
4. O Consumer recebe o evento.
5. O Redis verifica idempotência.
6. O Redis adquire locks distribuídos das contas envolvidas.
7. O processamento financeiro é executado.
8. A transação é atualizada para `SUCCESS` ou `FAILED`.
9. O resultado é armazenado para futuras verificações de idempotência.
10. Os locks são liberados.

---

## Pré-requisitos

* Java 21+
* Docker e Docker Compose

---

## Como rodar

### 1. Suba os containers

```bash
docker compose up -d
```

Isso iniciará:

* PostgreSQL
* Apache Kafka
* Zookeeper
* Redis

---

### 2. Execute a aplicação

```bash
./mvnw spring-boot:run
```

O Flyway aplicará automaticamente as migrations necessárias.

API disponível em:

```text
http://localhost:8080
```

---

## Endpoints

### Contas

| Método | Rota           |
| ------ | -------------- |
| POST   | /accounts      |
| GET    | /accounts      |
| GET    | /accounts/{id} |

### Transferências

| Método | Rota                          |
| ------ | ----------------------------- |
| POST   | /transfers                    |
| GET    | /transactions                 |
| GET    | /transactions/{transactionId} |

---

## Regras de negócio

* Saldo negativo não é permitido.
* Transferências acima do saldo disponível recebem status `FAILED`.
* Toda transferência gera uma transação persistida.
* Cada transação possui um UUID único.
* O processamento ocorre de forma assíncrona via Kafka.
* Locks distribuídos impedem processamento concorrente sobre as mesmas contas.
* Idempotência garante que uma mesma transação não seja processada mais de uma vez.
* Falhas durante o processamento liberam automaticamente os locks.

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
    │   ├── redis/
    │   │   ├── config/
    │   │   ├── lock/
    │   │   ├── idempotency/
    │   │   └── exception/
    │   └── exception/
    └── resources/
        ├── application.properties
        └── db/migration/
```

---

## Fluxo completo de processamento

```text
Client Request
      │
      ▼
REST API (/transfers)
      │
      ▼
Transaction Created (PENDING)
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
      ▼
Check Idempotency (Redis)
      │
      ├── Already Processed?
      │         │
      │         └── Ignore Message
      │
      ▼
Acquire Distributed Locks
      │
      ├── Lock Account Origin
      └── Lock Account Destination
      │
      ▼
Validate Balance
      │
      ├── SUCCESS
      │      ├── Debit Origin
      │      ├── Credit Destination
      │      └── Update Transaction
      │
      └── FAILED
             └── Update Transaction
      │
      ▼
Save Idempotency Result
      │
      ▼
Release Locks
      │
      ▼
Processing Finished
```

---

## Roadmap

* [x] Fase 1 — CRUD de contas + transferência simples
* [x] Fase 2 — Histórico de transações
* [x] Fase 3 — Integração com Kafka (Producer e Consumer)
* [x] Fase 4 — Locks distribuídos com Redis
* [x] Fase 5 — Idempotência usando Redis

---

## Objetivo do projeto

O PixFlow foi desenvolvido para estudo de conceitos utilizados em sistemas financeiros modernos:

* Spring Boot
* Apache Kafka
* Redis
* Event-Driven Architecture
* Processamento assíncrono
* Locks distribuídos
* Idempotência
* Consistência de dados
* Transações financeiras
* Integração entre serviços
* Concorrência em sistemas distribuídos
