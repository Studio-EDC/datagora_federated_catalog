Datagora connectors currently do not expose a ready-to-use OAuth STS configuration.

What exists today:
- shared key aliases used by connectors and identity hub:
  - `shared-private-key`
  - `shared-key`
- transitional identity handling in connector runtime:
  - `BearerJwtIdentityExtension`
- automatic generation of STS key material when the configured vault aliases are empty

What does not exist yet:
- `edc.iam.sts.oauth.token.url`
- `edc.iam.sts.oauth.client.id`
- `edc.iam.sts.oauth.client.secret.alias`
- a real issuer configuration for the federated catalog participant

To run `catalog-dcp` with real DCP configuration you need:

1. A real STS / OAuth token endpoint.
2. A client registration for the federated catalog runtime.
3. The client secret stored in Vault under the alias used in
   `edc.iam.sts.oauth.client.secret.alias`.
4. A published DID for the federated catalog issuer, used in:
   `edc.iam.issuer.id`.

The provided file
`dataspaceconnector-configuration.properties.datagora.example`
is the recommended starting point. Copy it to
`dataspaceconnector-configuration.properties`, fill the real STS values,
and mount it into the runtime with
`docker-compose.datagora-fc.local.yml.example`.
