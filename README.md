# Cloud-Native Event-Driven Banking Platform

A distributed core banking microservices system built with **Java 21**, **Spring Boot 3**, **Apache Kafka (KRaft)**, **PostgreSQL**, **Redis**, **Resilience4j**, and **Kubernetes (Minikube / AWS EKS)**.

## Architecture Overview

```mermaid
flowchart LR
    Client([Client / Postman]) --> GW[API Gateway<br/>Spring Cloud Gateway]
    GW --> TS[Transfer Service<br/>Saga Orchestrator]
    GW --> AS[Account Service<br/>Optimistic Locking]
    GW --> LS[Ledger Service<br/>Double-Entry Bookkeeping]

    TS <-->|Resilience4j Circuit Breaker| AS
    TS -->|Outbox Events| K[(Apache Kafka)]
    AS -->|Outbox Events| K
    K --> AS
    K --> TS
    K --> LS

    TS --- DB[(PostgreSQL)]
    AS --- DB
    LS --- DB
    GW --- R[(Redis)]
```

## Key Architectural Patterns
* **Saga Orchestration Pattern:** Coordinates multi-step fund transfers asynchronously (`PENDING` → `DEBITED` → `COMPLETED`) across microservices.
* **Transactional Outbox Pattern:** Saves domain state and outbound Kafka events atomically in one PostgreSQL ACID transaction with a scheduled poller.
* **Idempotency & Concurrency Control:** Enforces `Idempotency-Key` headers, `@Version` optimistic locking, and unique `ProcessedTransaction` guards to prevent double-charges.
* **Immutable Double-Entry Ledger:** Records balanced `DEBIT` (`-amount`) and `CREDIT` (`+amount`) audit rows for every completed transfer.
* **Fault Tolerance (Resilience4j):** Protects synchronous account validation calls with Circuit Breakers and Retry policies.
