#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TAG="${TAG:-$(date +%Y%m%d-%H%M%S)}"
IMAGE="azure-user-service:${TAG}"
IMAGE_TAR="${IMAGE_TAR:-/tmp/azure-user-service.tar}"
LOADER_POD="${LOADER_POD:-user-image-loader}"

if ! kubectl cluster-info &>/dev/null; then
  echo "ERROR: No Kubernetes cluster is reachable."
  echo ""
  echo "Enable Kubernetes in Docker Desktop (Settings → Kubernetes), or run:"
  echo "  minikube start"
  echo ""
  echo "Then verify: kubectl get nodes"
  exit 1
fi

NODE_NAME="$(kubectl get nodes -o jsonpath='{.items[0].metadata.name}')"

echo "Building image: ${IMAGE}"
docker build -t "${IMAGE}" "${ROOT}"

kubectl apply -f "${ROOT}/k8s/base/namespace.yaml"

echo "Loading image into cluster node: ${NODE_NAME}"
docker save "${IMAGE}" -o "${IMAGE_TAR}"

kubectl delete pod "${LOADER_POD}" -n user-demo --ignore-not-found --wait=true 2>/dev/null || true
kubectl apply -f - <<EOF
apiVersion: v1
kind: Pod
metadata:
  name: ${LOADER_POD}
  namespace: user-demo
spec:
  nodeName: ${NODE_NAME}
  restartPolicy: Never
  hostPID: true
  hostNetwork: true
  containers:
    - name: loader
      image: alpine:3.19
      command: ["sleep", "300"]
      securityContext:
        privileged: true
      volumeMounts:
        - name: host
          mountPath: /host
  volumes:
    - name: host
      hostPath:
        path: /
        type: Directory
EOF

kubectl wait --for=condition=Ready "pod/${LOADER_POD}" -n user-demo --timeout=60s
kubectl cp "${IMAGE_TAR}" "user-demo/${LOADER_POD}:/host/tmp/azure-user-service.tar"
kubectl exec -n user-demo "${LOADER_POD}" -- chroot /host ctr -n k8s.io images import /tmp/azure-user-service.tar
kubectl delete pod "${LOADER_POD}" -n user-demo --wait=false

echo "Stamping local overlay with image tag: ${TAG}"
KUSTOMIZATION="${ROOT}/k8s/overlays/local/kustomization.yaml"
tmp=$(mktemp)
sed "s/newTag: .*/newTag: \"${TAG}\"/" "${KUSTOMIZATION}" > "${tmp}" && mv "${tmp}" "${KUSTOMIZATION}"

echo "Applying Kubernetes manifests (local overlay)..."
kubectl apply -k "${ROOT}/k8s/overlays/local"

echo "Waiting for deployment..."
kubectl rollout status deployment/azure-user-service -n user-demo --timeout=180s

echo ""
echo "User service deployed — image: ${IMAGE}"
echo "  kubectl get svc azure-user-service -n user-demo"
echo ""
echo "Call from inside the cluster:"
echo "  curl http://azure-user-service.user-demo.svc.cluster.local/api/users"
