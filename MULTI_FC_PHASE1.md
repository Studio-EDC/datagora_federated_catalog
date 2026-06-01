# Multi-FC Phase 1 (`catalog-datagora`, same host, path-based)

This rollout keeps the current Datagora backend contract unchanged:

- every Federated Catalog runtime uses `catalog-datagora`
- every runtime reads the same Datagora target-node endpoint
- every runtime is exposed under the same public host
- each Datagora instance points to its own path prefix such as `/fc-agro`

This phase does **not** introduce:

- provider scoping per FC
- automatic FC deployment from EDC Studio
- DCP/STOAuth migration

## Topology

For Datagoras `agro`, `mobility` and `tourism`, the target shape is:

- `https://api.edcstudio.datagora.eu/fc-agro`
- `https://api.edcstudio.datagora.eu/fc-mobility`
- `https://api.edcstudio.datagora.eu/fc-tourism`

Each path is routed to a different `catalog-datagora` container:

- `datagora_federated_catalog_agro`
- `datagora_federated_catalog_mobility`
- `datagora_federated_catalog_tourism`

Every runtime still crawls the same global list returned by:

- `GET /federated-catalog/target-nodes`

## Server layout

Keep one code/build directory:

```text
/home/juan/EDC_Studio/federated-catalog-local-work-012
```

Create one lightweight runtime folder per Datagora:

```text
/home/juan/EDC_Studio/fc-runtimes/
  agro/
    docker-compose.yml
    dataspaceconnector-configuration.properties
    nginx-paths.conf
  mobility/
    docker-compose.yml
    dataspaceconnector-configuration.properties
    nginx-paths.conf
```

## Runtime generation

From the FC repository root:

```bash
./scripts/scaffold-multi-fc-runtime.sh \
  --slug agro \
  --output-dir /home/juan/EDC_Studio/fc-runtimes \
  --api-key "<FEDERATED_CATALOG_API_KEY>" \
  --api-port 8281 \
  --catalog-port 8283
```

Run it again for each Datagora using different host ports.

The script generates:

- `docker-compose.yml`
- `dataspaceconnector-configuration.properties`
- `nginx-paths.conf`

## Nginx routing

Copy each generated `nginx-paths.conf` block into:

```text
EDC_Studio/nginx/vhost.d/api.edcstudio.datagora.eu
```

Then restart:

- `nginx-proxy`
- optionally `letsencrypt-nginx-proxy-companion`

## Datagora instance configuration

Each Datagora instance must point to its own FC base URL through:

- `upcxels.federated_catalog_url`
- or `datagora.federated_catalog_url`

Examples:

- Agro: `https://api.edcstudio.datagora.eu/fc-agro`
- Mobility: `https://api.edcstudio.datagora.eu/fc-mobility`

The Odoo connector code now supports path-based FC prefixes such as `/fc-agro`
without forcing `/api/catalog` into the URL.

## Migration order

1. Keep the current shared `/fc` runtime in place.
2. Generate one dedicated runtime for a pilot Datagora.
3. Add its nginx path routes.
4. Start the new runtime.
5. Change only that Datagora's `federated_catalog_url`.
6. Validate query and health endpoints.
7. Repeat for the remaining Datagoras.
8. Remove the old shared `/fc` route only after every Datagora has migrated.

## Validation

For slug `agro`:

- Query:
  `https://api.edcstudio.datagora.eu/fc-agro/v1alpha/catalog/query`
- Health:
  `https://api.edcstudio.datagora.eu/fc-health-agro/check/health`

Check from Odoo that:

- the catalog loads
- products still synchronize
- negotiations and transfers remain unchanged

## Unique vs shared parameters

Unique per FC runtime:

- container name
- published host ports
- `edc.participant.id`
- path prefixes (`/fc-<slug>` and `/fc-health-<slug>`)

Shared across all FC runtimes in Phase 1:

- image `datagora/catalog-datagora:local`
- Datagora backend base URL
- Datagora target-nodes path
- API key
- shared key aliases
