================================================================================
CLOUD-NATIVE EVENT-DRIVEN BANKING PLATFORM - MASTER GUIDE
================================================================================

1. REAL-WORLD USE CASE & PROBLEM SOLVED
--------------------------------------------------------------------------------
Traditional monolithic banking apps struggle with scaling payment spikes,
preventing double-charges during network retries, and maintaining strict
accounting audit trails across distributed databases.

This platform solves those challenges by splitting core banking into 4
independent microservices communicating asynchronously over Apache Kafka:
- api-gateway (Port 8080): Single entry point routing external REST traffic.
- transfer-service (Port 8082): Saga Orchestrator managing transfer lifecycles
  (PENDING -> DEBITED -> COMPLETED), enforcing Idempotency-Key headers, and
  publishing events reliably via the Transactional Outbox pattern.
- account-service (Port 8081): Manages customer accounts and balances using
  JPA @Version optimistic locking and unique ProcessedTransaction guards.
- ledger-service (Port 8083): Consumes completed transfer events and writes
  immutable Double-Entry bookkeeping records (DEBIT -amount & CREDIT +amount).
- common-events: Shared library containing immutable Java 21 record contracts.

2. COMPLETE TECH STACK
--------------------------------------------------------------------------------
- Language & Framework: Java 21 (LTS), Spring Boot 3, Spring Cloud Gateway
- Messaging / Event Bus: Apache Kafka (KRaft mode - no Zookeeper required)
- Databases & Caching: PostgreSQL 16 (ACID persistence), Redis 7 (rate/session)
- Resilience & Security: Resilience4j (Circuit Breaker/Retry), OAuth2/JWT (Keycloak)
- Testing: JUnit 5, Mockito (mvn clean verify)
- Containers & Orchestration: Docker (Multi-stage Alpine JRE), Kubernetes (Minikube)
- CI/CD & Cloud: GitHub Actions, AWS IAM, AWS Amazon ECR (Always-Free Tier)

3. END-TO-END ARCHITECTURE DIAGRAM (ASCII)
--------------------------------------------------------------------------------
[Client / Postman]
       |
       |  HTTP REST + Idempotency-Key Header (OAuth2/JWT Ready)
       v
[API Gateway :8080]

   |          |           |
   |          |           +----------------------------+
   v          v                                        v
[Transfer Service :8082] <--(Resilience4j CB)--> [Account Service :8081]
 (Saga + Outbox + Postgres)                       (Optimistic Lock + Postgres)

       |                                               |
       +----------------> [Apache Kafka] <-------------+
                                |
                                v
                     [Ledger Service :8083]
                    (Double-Entry Postgres)

[Developer git push] -> [GitHub Actions CI/CD] -> [JUnit 5 Tests]
                              |
                              +--(AWS IAM Auth)--> [Amazon ECR Registry]

4. HOW DOCKER, KUBERNETES, GITHUB CI/CD & AWS WORK TOGETHER
--------------------------------------------------------------------------------
- Maven (pom.xml): Compiles Java 21 source code & runs JUnit 5 tests into app.jar.
- Docker (Dockerfile): Packs app.jar + Java 21 Alpine Linux into a portable Image.
- GitHub Actions (.github/workflows/ci-cd.yml): Automated assembly line. Every
  push to main runs "mvn clean verify", builds Docker images, and ships them.
- AWS IAM (github-actions-ecr): Security badge giving GitHub Actions permission
  to upload images to ECR without exposing your AWS Root account.
- Amazon ECR: Private cloud image warehouse (like private Docker Hub) storing
  your :latest images under AWS Always-Free (500 MB/month limit).
- Kubernetes (k8s/base/*.yaml): Pulls Docker images, runs them inside self-
  healing Pods, manages Secrets/ConfigMaps, and connects services via DNS.

5. HOW TO START & STOP THE ENTIRE PLATFORM (MACBOOK / MINIKUBE)
--------------------------------------------------------------------------------
--- STARTING FROM SCRATCH ---
# 1. Start Minikube cluster (3GB RAM, 2 CPUs)
minikube start --driver=docker --cpus=2 --memory=3072

# 2. Point your terminal Docker CLI to Minikube internal Docker daemon
eval $(minikube docker-env)

# 3. Build Java JARs & Docker images (if code changed)
mvn clean package -DskipTests
for svc in api-gateway transfer-service account-service ledger-service; do
  docker build -t "${svc}:latest" "./${svc}"
done

# 4. Copy k8s/banking.env.example to k8s/banking.env and fill in credentials.
#    See README.md for optional Keycloak and Grafana secrets.
kubectl apply -f k8s/base/namespace.yaml
kubectl create secret generic banking-secrets -n banking-prod --from-env-file=k8s/banking.env --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/base/configmap.yaml -f k8s/base/infra-postgres-redis-kafka.yaml -f k8s/base/microservices.yaml

# 5. Open tunnel to API Gateway (KEEP THIS TERMINAL TAB OPEN while using Postman)
minikube service api-gateway -n banking-prod --url

--- STOPPING & SAVING LAPTOP RAM ---
# Pause cluster (keeps all pods, databases & configs saved for next time)
minikube stop

# Completely delete cluster (only if you want a 100% clean wipe)
minikube delete

6. ESSENTIAL KUBERNETES (kubectl) & DOCKER COMMANDS
--------------------------------------------------------------------------------
--- KUBERNETES COMMANDS ---
kubectl get pods -n banking-prod                  # List all running Pods & status
kubectl get services -n banking-prod              # List internal & external Services
kubectl logs -f deployment/transfer-service -n banking-prod  # Stream live logs
kubectl describe pod <POD_NAME> -n banking-prod   # Debug pod startup/crash issues
kubectl rollout restart deployment -n banking-prod # Restart all microservices
minikube dashboard                                # Open visual K8s web UI

--- DOCKER COMMANDS ---
docker images                                     # List built Docker images
docker ps                                         # List running containers
docker build -t transfer-service:latest ./transfer-service  # Build single image
docker system prune -f                            # Clean unused dangling images

7. API ENDPOINTS & STEP-BY-STEP POSTMAN TESTING GUIDE
--------------------------------------------------------------------------------
Replace <PORT> with the port printed by: minikube service api-gateway -n banking-prod --url

STEP 1: Create Alice Account ($1,000.00)
- Method: POST
- URL:    http://127.0.0.1:<PORT>/api/v1/accounts
- Body (raw -> JSON):
  {"ownerName": "Alice Johnson", "accountType": "CHECKING", "initialBalance": 1000.00}
- Action: Copy the returned "id" (ALICE_UUID).

STEP 2: Create Bob Account ($0.00)
- Method: POST
- URL:    http://127.0.0.1:<PORT>/api/v1/accounts
- Body (raw -> JSON):
  {"ownerName": "Bob Smith", "accountType": "SAVINGS", "initialBalance": 0.00}
- Action: Copy the returned "id" (BOB_UUID).

STEP 3: Initiate $250.00 Transfer (Saga + Outbox + Kafka + Idempotency)
- Method:  POST
- URL:     http://127.0.0.1:<PORT>/api/v1/transfers
- Headers: Idempotency-Key: tx-test-001
- Body (raw -> JSON):
  {"fromAccountId": "<ALICE_UUID>", "toAccountId": "<BOB_UUID>", "amount": 250.00}
- Expected: 202 Accepted. Copy the returned "id" (TRANSFER_UUID).
- Bonus Test: Click Send again with the exact same Idempotency-Key -> returns
  the same transfer without charging Alice twice!

STEP 4: Verify Results Across All Services
- Check Transfer Status (COMPLETED): GET http://127.0.0.1:<PORT>/api/v1/transfers/<TRANSFER_UUID>
- Check Alice Balance ($750.00):     GET http://127.0.0.1:<PORT>/api/v1/accounts/<ALICE_UUID>
- Check Bob Balance ($250.00):       GET http://127.0.0.1:<PORT>/api/v1/accounts/<BOB_UUID>
- Check Double-Entry Ledger:         GET http://127.0.0.1:<PORT>/api/v1/ledger/<TRANSFER_UUID>
  (Shows two rows: DEBIT -250.00 for Alice and CREDIT +250.00 for Bob)
================================================================================
