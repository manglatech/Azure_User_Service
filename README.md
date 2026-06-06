# Azure User Service — Spring Boot Demo

A minimal Java 21 + Spring Boot 3 user service with a hardcoded demo user list, packaged for Docker and deployed to **Azure Kubernetes Service (AKS)**.

## What's included

| Component | Purpose |
|-----------|---------|
| Spring Boot REST API | `GET /api/users` — returns hardcoded demo users |
| Spring Actuator | Liveness/readiness probes for Kubernetes |
| Dockerfile | Multi-stage build (Maven + JRE) |
| `k8s/` manifests | Namespace, ConfigMap, Deployment (2 replicas), ClusterIP Service |
| Scripts | Local deploy, ACR push |

## Prerequisites

- Java 21, Maven 3.9+
- Docker
- [kubectl](https://kubernetes.io/docs/tasks/tools/)
- For Azure: [Azure CLI](https://learn.microsoft.com/cli/azure/install-azure-cli) (`az login`)

## Run locally (no Kubernetes)

```bash
mvn spring-boot:run
curl http://localhost:8081/api/users
curl http://localhost:8081/actuator/health
```

## Run tests

```bash
mvn test
```

## Deploy to local Kubernetes

```bash
chmod +x scripts/*.sh
./scripts/deploy-local.sh
kubectl get pods -n user-demo
```

The service is **ClusterIP only** (internal). Port-forward to test locally:

```bash
kubectl port-forward svc/azure-user-service -n user-demo 8081:80
curl http://localhost:8081/api/users
```

## Deploy to Azure (AKS)

Uses the **same AKS cluster and ACR** as `Azure_Kubernetes_Service`:

| Setting | Value |
|---------|-------|
| Resource group | `aks-demo-rg` |
| AKS cluster | `aks-demo-cluster` |
| ACR | `aksdemodemo776b77.azurecr.io` |
| Namespace | `user-demo` |

### 1. Build and push image to Azure Container Registry

```bash
chmod +x scripts/*.sh
./scripts/push-to-acr.sh aksdemodemo776b77 1.0.0
```

Images are built for `linux/amd64` (required for AKS nodes on Apple Silicon Macs).

### 2. Deploy to the shared AKS cluster

```bash
./scripts/deploy-azure.sh
kubectl get pods -n user-demo
```

ACR and image tag are configured in `k8s/overlays/azure/kustomization.yaml`.

### 3. Verify (internal only — ClusterIP)

```bash
kubectl port-forward svc/azure-user-service -n user-demo 8081:80
curl http://localhost:8081/api/users
```

## API endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/users` | Hardcoded list of 5 demo users |
| GET | `/actuator/health` | Health (used by probes) |

## Demo users response

```json
{
  "count": 5,
  "users": [
    { "id": 1, "name": "Alice Johnson", "email": "alice.johnson@example.com" },
    ...
  ]
}
```

## Integration with AKS Spring Demo

The `Azure_Kubernetes_Service` demo app calls this service internally via `GET /api/demo/users`.
In Kubernetes, set `USER_SERVICE_URL` to:

```
http://azure-user-service.user-demo.svc.cluster.local
```

## Project structure

```
├── pom.xml
├── Dockerfile
├── src/main/java/com/demo/users/
├── k8s/
│   ├── base/
│   └── overlays/
│       ├── local/
│       └── azure/
└── scripts/
    ├── deploy-local.sh
    └── push-to-acr.sh
```
