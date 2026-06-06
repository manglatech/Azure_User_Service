#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
RESOURCE_GROUP="${RESOURCE_GROUP:-aks-demo-rg}"
AKS_NAME="${AKS_NAME:-aks-demo-cluster}"
ACR_NAME="${ACR_NAME:-aksdemodemo656256}"
TAG="${TAG:-1.0.0}"

echo "Connecting to AKS cluster: ${AKS_NAME} (${RESOURCE_GROUP})"
az aks get-credentials --resource-group "${RESOURCE_GROUP}" --name "${AKS_NAME}" --overwrite-existing

echo "Verifying ACR attachment..."
az aks check-acr --resource-group "${RESOURCE_GROUP}" --name "${AKS_NAME}" --acr "${ACR_NAME}.azurecr.io"

echo "Applying Kubernetes manifests (azure overlay)..."
kubectl apply -k "${ROOT}/k8s/overlays/azure"

echo "Waiting for deployment..."
kubectl rollout status deployment/azure-user-service -n user-demo --timeout=180s

echo ""
echo "User service deployed on the shared AKS cluster."
echo "  kubectl get pods,svc -n user-demo"
echo ""
echo "Internal URL (used by AKS demo app):"
echo "  http://azure-user-service.user-demo.svc.cluster.local"
echo ""
echo "Port-forward to test locally:"
echo "  kubectl port-forward svc/azure-user-service -n user-demo 8081:80"
