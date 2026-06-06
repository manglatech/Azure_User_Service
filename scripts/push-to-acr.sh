#!/usr/bin/env bash
set -euo pipefail

ACR_NAME="${1:-aksdemodemo656256}"
TAG="${2:-1.0.0}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
IMAGE="${ACR_NAME}.azurecr.io/azure-user-service:${TAG}"

echo "Logging in to ACR: ${ACR_NAME}"
az acr login --name "${ACR_NAME}"

echo "Building image (linux/amd64 for AKS nodes): ${IMAGE}"
docker build --platform linux/amd64 -t "${IMAGE}" "${ROOT}"
docker push "${IMAGE}"

echo "Pushed ${IMAGE}"
echo "Image tag in k8s/overlays/azure/kustomization.yaml should be: ${TAG}"
