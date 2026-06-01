# Multi-FC Phase 2

Phase 2 moves multi-instance Federated Catalog management into `EDC Studio`.

## What Phase 2 adds

- Managed `Federated Catalog instances` persisted in MongoDB.
- Start, stop, redeploy, update, and delete from the backend API.
- Automatic runtime generation under `runtime/federated-catalogs/<slug>/`.
- Automatic `target-nodes` scoping by instance through:
  - `/federated-catalog/target-nodes?fc_instance_slug=<slug>`
- Optional provider selection per FC instance:
  - `provider_scope_mode=all`
  - `provider_scope_mode=selected`
- Automatic nginx path block synchronization for running instances.
- Basic frontend pages to create and operate FC instances.

## Backend requirements

The backend container must be able to:

- write runtime files under `/app/runtime`
- call Docker through `/var/run/docker.sock`
- write the shared vhost file used by `nginx-proxy`

For that reason `EDC_Studio/docker-compose.prod.yml` and
`EDC_Studio/docker-compose.local.yml` mount:

- `./runtime:/app/runtime`
- `./nginx/vhost.d:/app/nginx-vhost`

And provide these environment variables:

- `FEDERATED_CATALOG_IMAGE`
- `FEDERATED_CATALOG_PUBLIC_BASE_URL`
- `FEDERATED_CATALOG_RUNTIME_LOCAL_ROOT`
- `FEDERATED_CATALOG_NGINX_VHOST_FILE`

## Generated runtime

Each managed instance produces:

- `docker-compose.yml`
- `dataspaceconnector-configuration.properties`
- `nginx-paths.conf`

under:

- `runtime/federated-catalogs/<slug>/`

## Notes

- The old shared `/fc/` runtime can coexist with Phase 2 instances during migration.
- nginx-managed instance blocks are written inside a dedicated marked section:
  - `# BEGIN MANAGED FEDERATED CATALOG INSTANCES`
  - `# END MANAGED FEDERATED CATALOG INSTANCES`
- Provider scoping only affects discovery. It does not change connector identity,
  negotiation, or transfer behavior.
