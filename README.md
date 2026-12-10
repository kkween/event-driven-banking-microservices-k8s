# Cloud-Native Event-Driven Banking Platform

![CI/CD](https://://github.com) ![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white) ![Spring](https://img.shields.io/badge/Spring_Boot-3-6DB33F?logo=springboot&logoColor=white) ![Kafka](https://img.shields.io/badge/Apache_Kafka-KRaft-231F20?logo=apachekafka&logoColor=white) ![K8s](https://img.shields.io/badge/Kubernetes-Minikube-326CE5?logo=kubernetes&logoColor=white) ![AWS](https://img.shields.io/badge/AWS-ECR_CI%2FCD-FF9900?logo=amazonaws&logoColor=white)

A distributed core banking microservices system built with **Java 21**, **Spring Boot 3**, **Apache Kafka (KRaft)**, **PostgreSQL**, **Redis**, **Resilience4j**, **Kubernetes**, and **GitHub Actions + AWS (IAM & Amazon ECR)**.

## Architecture Overview

```mermaid
flowchart LR
    Client([Client / Postman]) -->|OAuth2 / JWT Token| KC[Keycloak Identity Provider]
    Client -->|Bearer JWT| GW[API Gateway<br/>Spring Cloud Gateway]
    GW --> TS[Transfer Service<br/>Saga Orchestrator]
    GW --> AS[Account Service<br/>Optimistic Locking]
    GW --> LS[Ledger Service<br/>Double-Entry Ledger]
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
    GHA[GitHub Actions CI/CD] -->|IAM Auth + Docker Push| ECR[(AWS Amazon ECR)]

    style GW fill:#326CE5,color:#fff,stroke:#1b4b9c
    style TS fill:#FF9900,color:#000,stroke:#b36b00
    style AS fill:#6DB33F,color:#fff,stroke:#3e6e1f
    style LS fill:#9B59B6,color:#fff,stroke:#5e3370
    style K fill:#231F20,color:#fff,stroke:#000
    style DB fill:#336791,color:#fff,stroke:#1d3b53
    style R fill:#DC382D,color:#fff,stroke:#8a1f18
    style ECR fill:#FF9900,color:#000,stroke:#b36b00
    style GHA fill:#2088FF,color:#fff,stroke:#0d4ea6
    style KC fill:#E11D48,color:#fff,stroke:#9f1239
```

## Microservices & Modules

| Module | Role & Responsibilities |
| :--- | :--- |
| `api-gateway` | Non-blocking edge router (Spring Cloud Gateway) routing `/api/v1/**` traffic |
| `transfer-service` | Saga state machine, idempotency enforcement, outbox publisher, Resilience4j client |
| `account-service` | Account lifecycle, balance mutations, optimistic locking, idempotent command consumer |
| `ledger-service` | Event-driven double-entry accounting audit log (`DEBIT` / `CREDIT`) |
| `common-events` | Shared immutable Java 21 `record` event and command contracts |

## Key Engineering & DevOps Highlights
* **Saga Orchestration & Transactional Outbox:** Coordinates transfers asynchronously (`PENDING` -> `DEBITED` -> `COMPLETED`) while saving domain state and Kafka events in one PostgreSQL ACID transaction.
* **OAuth2 / JWT Security (Keycloak):** Configured Spring Security OAuth2 Resource Server JWT validation at the API gateway and microservices layer.
* **Idempotency, Concurrency & Fault Tolerance:** Enforces `Idempotency-Key` headers, JPA `@Version` optimistic locking, unique processed-transaction guards, and Resilience4j circuit breakers.
* **Automated GitHub Actions + AWS CI/CD:** Runs JUnit 5 & Mockito tests (`mvn clean verify`), builds multi-stage Alpine Docker images, authenticates via least-privilege AWS IAM, and pushes `:latest` images to **Amazon ECR** under lifecycle policies.

## Local credentials and Kubernetes setup

This is a portfolio demo, not a production-ready banking deployment. No credentials
are supplied in the repository. Copy the example files and fill in each username
and a unique, strong password locally:

```bash
cp k8s/banking.env.example k8s/banking.env
cp k8s/keycloak.env.example k8s/keycloak.env
cp k8s/grafana.env.example k8s/grafana.env
chmod 600 k8s/banking.env k8s/keycloak.env k8s/grafana.env
```

The `.env` files are ignored by Git. Never commit them or reuse credentials from
the repository's earlier history. For the database and application services:

```bash
kubectl apply -f k8s/base/namespace.yaml
kubectl create secret generic banking-secrets -n banking-prod \
  --from-env-file=k8s/banking.env --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/base/configmap.yaml -f k8s/base/infra-postgres-redis-kafka.yaml
kubectl apply -f k8s/base/microservices.yaml
```

For the optional Keycloak and monitoring deployments:

```bash
kubectl create secret generic keycloak-secrets -n banking-prod \
  --from-env-file=k8s/keycloak.env --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/base/keycloak.yaml

kubectl create namespace monitoring --dry-run=client -o yaml | kubectl apply -f -
kubectl create secret generic grafana-secrets -n monitoring \
  --from-env-file=k8s/grafana.env --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/base/monitoring.yaml
```

For local Spring Boot processes outside Kubernetes, provide `POSTGRES_USER` and
`POSTGRES_PASSWORD` in the environment. See `PROJECT_MASTER_GUIDE.md` for the
build and Minikube walkthrough.

Updating a Kubernetes Secret does not necessarily change credentials already
stored by PostgreSQL, Keycloak, or Grafana; rotate those in the running service
as well. Kubernetes Secrets also require appropriate access controls and
encryption at rest for real deployments.
