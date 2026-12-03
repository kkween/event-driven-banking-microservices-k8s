# Cloud & DevOps Study Guide: Docker, Kubernetes, GitHub Actions & AWS

## 1. How Every Piece Fits Together (Factory Analogy)
1. **Source Code + Maven (`pom.xml`):** Raw materials compiled and tested (`JUnit 5`) into a single executable `.jar` file (`app.jar`).
2. **Docker (`Dockerfile` -> Docker Image):** A sealed, standardized shipping box containing `app.jar` + Java 21 Alpine Linux so it runs identically on macOS, GitHub runners, or AWS.
3. **GitHub Actions (`.github/workflows/ci-cd.yml`):** The automated assembly line. Every push to `main` spins up an Ubuntu runner, runs `mvn clean verify`, builds all 4 Docker images, and ships them to AWS.
4. **AWS IAM (`github-actions-ecr`):** The security badge / keycard. IAM does NOT store images or run containers—it only authenticates GitHub Actions (`AmazonEC2ContainerRegistryPowerUser`) so AWS allows image uploads without exposing root credentials.
5. **Amazon ECR (Elastic Container Registry):** AWS's private warehouse (like a private Docker Hub). Your 4 Docker images sit stored on shelves here (`banking-*:latest`) under the Always-Free 500 MB/month tier.
6. **Kubernetes (`k8s/base/*.yaml` -> Pods & Services):** The factory floor manager. Kubernetes pulls those Docker images off the shelf, unboxes them into live running **Containers** wrapped inside **Pods**, auto-restarts them if they crash, and connects them via internal DNS **Services** (`postgres-service`, `kafka-service`, `account-service`).

## 2. Image vs. Container vs. Pod
* **Docker Image (Stored in Amazon ECR):** Read-only blueprint on disk (costs $0 compute; 500 MB/month free forever in AWS ECR).
* **Docker Container:** A live running instance of a Docker image.
* **Kubernetes Pod:** Kubernetes's smallest deployable wrapper around one or more containers, giving each microservice its own internal IP, health probes, and memory limits.

## 3. Resume & Interview Summary
> *"Architected and deployed an event-driven core banking microservices platform (Java 21, Spring Boot 3, Apache Kafka, PostgreSQL, Redis, Kubernetes) implementing Saga Orchestration, Transactional Outbox, Idempotency, Optimistic Locking, Resilience4j Circuit Breakers, and a Double-Entry Ledger—backed by an automated GitHub Actions CI/CD pipeline pushing container images to Amazon ECR."*
