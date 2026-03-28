#!/usr/bin/env bash
set -euo pipefail

NAMESPACE="ticketline"
ENV_FILE="${1:-.env}"

if ! command -v kubectl >/dev/null 2>&1; then
  echo "kubectl not found. Run this on the VM where k3s is installed." >&2
  exit 1
fi

if [ ! -f "$ENV_FILE" ]; then
  echo "Env file not found: $ENV_FILE" >&2
  exit 1
fi

kubectl apply -f k8s/00-namespace.yaml

if ! kubectl get secret ticketline-secrets -n "$NAMESPACE" >/dev/null 2>&1; then
  kubectl create secret generic ticketline-secrets --from-env-file "$ENV_FILE" -n "$NAMESPACE"
else
  kubectl delete secret ticketline-secrets -n "$NAMESPACE"
  kubectl create secret generic ticketline-secrets --from-env-file "$ENV_FILE" -n "$NAMESPACE"
fi

kubectl apply -f k8s/05-cluster-issuer.yaml
kubectl apply -f k8s/10-backend-deployment.yaml
kubectl apply -f k8s/11-backend-service.yaml
kubectl apply -f k8s/20-frontend-deployment.yaml
kubectl apply -f k8s/21-frontend-service.yaml
kubectl apply -f k8s/30-ingress.yaml

kubectl rollout status deploy/ticketline-backend -n "$NAMESPACE"
kubectl rollout status deploy/ticketline-frontend -n "$NAMESPACE"

kubectl get pods -n "$NAMESPACE"
kubectl get ingress -n "$NAMESPACE"
