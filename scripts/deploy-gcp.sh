#!/usr/bin/env bash
# Despliegue completo en la nube: Atlas + Artifact Registry + Cloud Run
# Requisitos: terraform, gcloud (con sesión iniciada), docker
#   export MONGODB_ATLAS_CLIENT_ID=...  MONGODB_ATLAS_CLIENT_SECRET=...
#   ./scripts/deploy-gcp.sh            (tag = hash corto del commit)
#   ./scripts/deploy-gcp.sh v1.0.0     (tag explícito)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TF_DIR="$ROOT/infra/terraform"
TAG="${1:-$(git -C "$ROOT" rev-parse --short HEAD 2>/dev/null || echo latest)}"

echo "▶ 1/4 Infraestructura base (Atlas, registro, secreto) — sin tocar Cloud Run todavía"
terraform -chdir="$TF_DIR" init -input=false
# -target: crea solo lo que se necesita antes de tener la imagen (y sus dependencias).
# En despliegues siguientes no afecta al servicio que ya está corriendo.
terraform -chdir="$TF_DIR" apply -input=false -auto-approve -var "image_tag=$TAG" \
  -target=google_artifact_registry_repository.images \
  -target=google_secret_manager_secret_iam_member.run_reads_uri \
  -target=google_secret_manager_secret_version.mongodb_uri \
  -target=mongodbatlas_database_user.app \
  -target=mongodbatlas_project_ip_access_list.app

REGISTRY="$(terraform -chdir="$TF_DIR" output -raw registry)"
IMAGE="$REGISTRY/franchise-api:$TAG"
REGISTRY_HOST="${REGISTRY%%/*}"

echo "▶ 2/4 Construyendo la imagen $IMAGE"
docker build --platform linux/amd64 -t "$IMAGE" "$ROOT"

echo "▶ 3/4 Subiendo la imagen"
gcloud auth configure-docker "$REGISTRY_HOST" --quiet
docker push "$IMAGE"

echo "▶ 4/4 Desplegando Cloud Run"
terraform -chdir="$TF_DIR" apply -input=false -auto-approve -var "image_tag=$TAG"

URL="$(terraform -chdir="$TF_DIR" output -raw service_url)"
echo
echo "✅ API desplegada: $URL"
echo "   Swagger: $URL/swagger-ui.html"
echo "   Salud:   $URL/actuator/health"
