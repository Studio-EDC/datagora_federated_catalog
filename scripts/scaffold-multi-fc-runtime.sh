#!/usr/bin/env bash

set -euo pipefail

usage() {
  cat <<'EOF'
Create a path-based catalog-datagora runtime directory for one Datagora.

Usage:
  ./scripts/scaffold-multi-fc-runtime.sh \
    --slug agro \
    --output-dir /home/juan/EDC_Studio/fc-runtimes \
    --api-key <FEDERATED_CATALOG_API_KEY> \
    --api-port 8281 \
    --catalog-port 8283

Optional flags:
  --public-host api.edcstudio.datagora.eu
  --backend-base-url https://api.edcstudio.datagora.eu
  --image datagora/catalog-datagora:local
  --container-name-prefix datagora_federated_catalog
  --query-path-prefix fc
  --health-path-prefix fc-health
  --refresh-seconds 60
  --connect-timeout-seconds 10
  --read-timeout-seconds 30
  --force

Output:
  <output-dir>/<slug>/
    docker-compose.yml
    dataspaceconnector-configuration.properties
    nginx-paths.conf
EOF
}

SLUG=""
OUTPUT_DIR=""
API_KEY=""
API_PORT=""
CATALOG_PORT=""
PUBLIC_HOST="api.edcstudio.datagora.eu"
BACKEND_BASE_URL="https://api.edcstudio.datagora.eu"
IMAGE="datagora/catalog-datagora:local"
CONTAINER_PREFIX="datagora_federated_catalog"
QUERY_PATH_PREFIX="fc"
HEALTH_PATH_PREFIX="fc-health"
REFRESH_SECONDS="60"
CONNECT_TIMEOUT_SECONDS="10"
READ_TIMEOUT_SECONDS="30"
FORCE="0"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --slug)
      SLUG="${2:-}"
      shift 2
      ;;
    --output-dir)
      OUTPUT_DIR="${2:-}"
      shift 2
      ;;
    --api-key)
      API_KEY="${2:-}"
      shift 2
      ;;
    --api-port)
      API_PORT="${2:-}"
      shift 2
      ;;
    --catalog-port)
      CATALOG_PORT="${2:-}"
      shift 2
      ;;
    --public-host)
      PUBLIC_HOST="${2:-}"
      shift 2
      ;;
    --backend-base-url)
      BACKEND_BASE_URL="${2:-}"
      shift 2
      ;;
    --image)
      IMAGE="${2:-}"
      shift 2
      ;;
    --container-name-prefix)
      CONTAINER_PREFIX="${2:-}"
      shift 2
      ;;
    --query-path-prefix)
      QUERY_PATH_PREFIX="${2:-}"
      shift 2
      ;;
    --health-path-prefix)
      HEALTH_PATH_PREFIX="${2:-}"
      shift 2
      ;;
    --refresh-seconds)
      REFRESH_SECONDS="${2:-}"
      shift 2
      ;;
    --connect-timeout-seconds)
      CONNECT_TIMEOUT_SECONDS="${2:-}"
      shift 2
      ;;
    --read-timeout-seconds)
      READ_TIMEOUT_SECONDS="${2:-}"
      shift 2
      ;;
    --force)
      FORCE="1"
      shift
      ;;
    -h|--help)
      usage
      exit 0
      ;;
    *)
      echo "Unknown argument: $1" >&2
      usage
      exit 1
      ;;
  esac
done

if [[ -z "$SLUG" || -z "$OUTPUT_DIR" || -z "$API_KEY" || -z "$API_PORT" || -z "$CATALOG_PORT" ]]; then
  echo "Missing required arguments." >&2
  usage
  exit 1
fi

if ! [[ "$API_PORT" =~ ^[0-9]+$ && "$CATALOG_PORT" =~ ^[0-9]+$ ]]; then
  echo "--api-port and --catalog-port must be numeric." >&2
  exit 1
fi

SLUG="$(printf '%s' "$SLUG" | tr '[:upper:]' '[:lower:]' | sed -E 's/[^a-z0-9]+/-/g; s/^-+//; s/-+$//')"
if [[ -z "$SLUG" ]]; then
  echo "Slug cannot be empty after normalization." >&2
  exit 1
fi

PUBLIC_HOST="${PUBLIC_HOST#http://}"
PUBLIC_HOST="${PUBLIC_HOST#https://}"
PUBLIC_HOST="${PUBLIC_HOST%%/*}"
if [[ -z "$PUBLIC_HOST" ]]; then
  echo "--public-host must resolve to a host name." >&2
  exit 1
fi

RUNTIME_DIR="${OUTPUT_DIR%/}/${SLUG}"
if [[ -e "$RUNTIME_DIR" && "$FORCE" != "1" ]]; then
  echo "Runtime directory already exists: $RUNTIME_DIR" >&2
  echo "Use --force to overwrite the generated files." >&2
  exit 1
fi

mkdir -p "$RUNTIME_DIR"

CONTAINER_NAME="${CONTAINER_PREFIX}_${SLUG}"
PARTICIPANT_ID="did:web:${PUBLIC_HOST}:participants:federated-catalog-${SLUG}"
QUERY_PATH="/${QUERY_PATH_PREFIX}-${SLUG}/"
HEALTH_PATH="/${HEALTH_PATH_PREFIX}-${SLUG}/"
CATALOG_BASE_URL="https://${PUBLIC_HOST}/${QUERY_PATH_PREFIX}-${SLUG}"

cat > "${RUNTIME_DIR}/docker-compose.yml" <<EOF
services:
  datagora-federated-catalog:
    image: ${IMAGE}
    container_name: ${CONTAINER_NAME}
    ports:
      - "${API_PORT}:8181"
      - "${CATALOG_PORT}:8183"
    volumes:
      - ./dataspaceconnector-configuration.properties:/app/dataspaceconnector-configuration.properties:ro
    networks:
      - edc_network
    restart: unless-stopped

networks:
  edc_network:
    external: true
EOF

cat > "${RUNTIME_DIR}/dataspaceconnector-configuration.properties" <<EOF
web.http.port=8181
web.http.path=/api
web.http.catalog.port=8183
web.http.catalog.path=/api/catalog
web.http.version.port=8184
web.http.version.path=/api/version

edc.participant.id=${PARTICIPANT_ID}

edc.datagora.catalog.base-url=${BACKEND_BASE_URL}
edc.datagora.catalog.api-key=${API_KEY}
edc.datagora.catalog.target-nodes-path=/federated-catalog/target-nodes
edc.datagora.catalog.refresh.seconds=${REFRESH_SECONDS}
edc.datagora.catalog.connect-timeout.seconds=${CONNECT_TIMEOUT_SECONDS}
edc.datagora.catalog.read-timeout.seconds=${READ_TIMEOUT_SECONDS}

edc.catalog.cache.execution.period.seconds=60
edc.catalog.cache.execution.delay.seconds=0

edc.iam.sts.privatekey.alias=shared-private-key
edc.iam.sts.publickey.id=shared-key
EOF

cat > "${RUNTIME_DIR}/nginx-paths.conf" <<EOF
location ${QUERY_PATH} {
    proxy_pass http://${CONTAINER_NAME}:8183/api/catalog/;
    proxy_set_header Host \$host;
    proxy_set_header X-Real-IP \$remote_addr;
    proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto \$scheme;
}

location ${HEALTH_PATH} {
    proxy_pass http://${CONTAINER_NAME}:8181/api/;
    proxy_set_header Host \$host;
    proxy_set_header X-Real-IP \$remote_addr;
    proxy_set_header X-Forwarded-For \$proxy_add_x_forwarded_for;
    proxy_set_header X-Forwarded-Proto \$scheme;
}
EOF

cat <<EOF
Created multi-FC runtime for slug '${SLUG}'.

Runtime directory:
  ${RUNTIME_DIR}

Container name:
  ${CONTAINER_NAME}

Catalog base URL for the Datagora instance:
  ${CATALOG_BASE_URL}

Query endpoint:
  ${CATALOG_BASE_URL}/v1alpha/catalog/query

Health endpoint:
  https://${PUBLIC_HOST}/${HEALTH_PATH_PREFIX}-${SLUG}/check/health

Next steps:
  1. Copy the contents of ${RUNTIME_DIR}/nginx-paths.conf into EDC_Studio/nginx/vhost.d/api.edcstudio.datagora.eu
  2. Restart nginx-proxy
  3. Run: docker compose -f ${RUNTIME_DIR}/docker-compose.yml up -d
  4. Set datagora.federated_catalog_url=${CATALOG_BASE_URL} in the Datagora instance
EOF
