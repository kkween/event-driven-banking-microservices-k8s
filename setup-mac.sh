#!/bin/bash
set -euo pipefail

if [ ! -f k8s/banking.env ] ||
   ! grep -Eq '^POSTGRES_USER=.+$' k8s/banking.env ||
   ! grep -Eq '^POSTGRES_PASSWORD=.+$' k8s/banking.env; then
    echo "Create k8s/banking.env from k8s/banking.env.example and fill in both credentials first."
    exit 1
fi

echo "=== 1. Checking Homebrew, Minikube, and kubectl on Mac ==="
if ! command -v brew &> /dev/null; then
    echo "Homebrew not found. Please install Homebrew first from https://brew.sh"
    exit 1
fi

if ! command -v minikube &> /dev/null; then
    echo "Installing minikube..."
    brew install minikube
fi

if ! command -v kubectl &> /dev/null; then
    echo "Installing kubectl..."
    brew install kubectl
fi

echo "=== 2. Starting Minikube Cluster ==="
minikube start --cpus=4 --memory=6144 --driver=docker

echo "=== 3. Applying Kubernetes Base Infrastructure ==="
kubectl apply -f k8s/base/namespace.yaml
kubectl create secret generic banking-secrets -n banking-prod \
    --from-env-file=k8s/banking.env --dry-run=client -o yaml | kubectl apply -f -
kubectl apply -f k8s/base/configmap.yaml
kubectl apply -f k8s/base/infra-postgres-redis-kafka.yaml

echo "=== Done! Run 'kubectl get pods -n banking-prod' to check pod status ==="
