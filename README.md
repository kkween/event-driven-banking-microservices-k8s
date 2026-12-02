# Cloud-Native Event-Driven Banking Platform

A production-style distributed core banking microservices system built with **Java 21**, **Spring Boot 3**, **Apache Kafka (KRaft)**, **PostgreSQL**, **Redis**, **Keycloak**, **Resilience4j**, and **Kubernetes (Minikube / AWS EKS)**.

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

## Key Architectural Patterns & Engineering Highlights
* **Saga Orchestration Pattern:** `transfer-service` coordinates multi-step fund transfers asynchronously (`PENDING` → `DEBITED` → `COMPLETED`) across services without distributed 2PC locks.
* **Transactional Outbox Pattern:** Domain state updates and outbound Kafka events are persisted atomically within a single PostgreSQL ACID transaction, with a scheduled poller guaranteeing at-least-once event delivery.
* **Idempotency & Concurrency Control:** Enforces `Idempotency-Key` headers on transfer requests and `@Version` optimistic locking + unique `ProcessedTransaction` constraints on account balances to prevent double-charges.
* **Immutable Double-Entry Ledger:** `ledger-service` consumes completed transfer events and records balanced `DEBIT` (`-amount`) and `CREDIT` (`+amount`) audit entries.
* **Fault Tolerance (Resilience4j):** Protects synchronous account validation calls with Circuit Breakers and Retry policies.
* **Kubernetes-Native Deployment & CI/CD:** Containerized microservices deployed to isolated Kubernetes namespaces (`banking-prod`, `monitoring`) with automated JUnit 5 testing and Amazon ECR image builds via GitHub Actions.

## Microservices Modules

| Module | Responsibility |
| :--- | :--- |
| `api-gateway` | Non-blocking edge router (Spring Cloud Gateway) routing `/api/v1/**` traffic |
| `transfer-service` | Saga state machine, idempotency enforcement, outbox publisher, Resilience4j client |
| `account-service` | Account lifecycle, balance mutations, optimistic locking, idempotent command consumer |
| `ledger-service` | Event-driven double-entry accounting audit log |
| `common-events` | Shared immutable Java `record` event and command contracts |

## Quick Start (Local Kubernetes / Minikube)
```bash
# 1. Start Minikube and point Docker CLI to Minikube
minikube start --driver=docker --cpus=2 --memory=3072
eval \$(minikube docker-env)

# 2. Build JARs and container images
mvn clean package -DskipTests
for svc in api-gateway transfer-service account-service ledger-service; do
  docker build -t "svc:latest" "./{svc}"
done

# 3. Deploy infrastructure and microservices to Kubernetes
kubectl apply -f k8s/base/namespace.yaml -f k8s/base/secret.yaml -f k8s/base/configmap.yaml -f k8s/base/infra-postgres-redis-kafka.yaml -f k8s/base/microservices.yaml
```
