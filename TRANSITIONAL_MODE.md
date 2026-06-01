Use this mode when Datagora connectors still rely on the transitional Bearer JWT identity flow.

Build:

`./gradlew :launchers:catalog-datagora:shadowJar`

Run:

1. Copy `dataspaceconnector-configuration.properties.transitional.example`
   to `dataspaceconnector-configuration.properties`
2. Fill `edc.datagora.catalog.api-key`
3. Use `docker-compose.datagora-fc.transitional.yml.example`

This launcher:
- uses `federatedcatalog-base-bom`
- loads the Datagora node directory extension
- seeds generated `shared-private-key` / `shared-key` values into an empty vault
- uses the same transitional Bearer JWT identity flow as current Datagora connectors

It does not require:
- `edc.iam.issuer.id`
- `edc.iam.sts.oauth.token.url`
- `edc.iam.sts.oauth.client.id`
- `edc.iam.sts.oauth.client.secret.alias`
