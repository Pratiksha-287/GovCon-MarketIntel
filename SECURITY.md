# Security: gateway-trusted backend that issues tokens for the gateway

Current scope: **same data for everyone** (no per-user data yet). The gateway validates the user's Keycloak JWT;
this backend trusts requests that carry the gateway secret and issues its own tokens for the gateway.
Mode is set by `SECURITY_MODE` (`gateway-only` = default, `token` = future per-account mode).

## Flow (mode `gateway-only`)

| Stage | Request | Backend does |
|---|---|---|
| Login | `POST /api/spend-insights/auth/token` (gateway forwards the Keycloak JWT) | checks `X-Gateway-Secret`; does **not** re-validate the Keycloak JWT (reads only `sub`, unverified); issues 30-min RS256 `auth_token` + `refresh_token` |
| Business APIs | any `/api/**` | checks `X-Gateway-Secret` only. No JWT check, no account filter: all rows for everyone. The gateway validates the `auth_token` with our JWKS |
| Refresh | `POST /api/spend-insights/auth/refresh` `{"refresh_token":"..."}` | checks `X-Gateway-Secret`; validates + rotates the refresh token (single use, replay revokes the session); returns new pair |
| Public key | `GET /.well-known/jwks.json` | no secret needed |

Anything without the right `X-Gateway-Secret` gets **403** (Swagger and JWKS excepted). Real protection = secret + network rule
(port 8080 reachable only from the gateway) + optional `GATEWAY_IPS`.

Response of token/refresh (flat): `{ "auth_token", "refresh_token", "token_type", "expires_in", "refresh_expires_in" }`.

## Mode `token` (future, per-account data)

Adds: login validates the Keycloak JWT (signature, issuer, expiry, `azp`) and needs the account claim (else 403);
business APIs validate our `auth_token` (signature, issuer, expiry, audience, `token_use=access`) and every query is
filtered by its account claim. Extra settings: `KEYCLOAK_ISSUER`, `KEYCLOAK_JWK_SET_URI`, `KEYCLOAK_ALLOWED_AZP`, `KEYCLOAK_ACCOUNT_CLAIM`.

## Settings

| Env variable | Needed in | Meaning |
|---|---|---|
| `GATEWAY_SECRET` | both | value of the `X-Gateway-Secret` header (required) |
| `AUTH_PRIVATE_KEY` | both | PKCS#8 PEM or `file:/path/token-private.pem` |
| `AUTH_TOKEN_ISSUER`, `AUTH_TOKEN_AUDIENCE` | both | strings the gateway checks in `auth_token` (issuer must differ from Keycloak's) |
| `SECURITY_MODE` | - | `gateway-only` (default) or `token` |
| `KEYCLOAK_*` | token | see above |
| `AUTH_ACCESS_TTL` / `AUTH_REFRESH_TTL` | - | default `30m` / `7d` |
| `AUTH_BASE_PATH` | - | default `/api/spend-insights/auth` |
| `GATEWAY_SECRET_HEADER`, `GATEWAY_IPS` | - | header name (default `X-Gateway-Secret`); optional IP allow-list |
| `PUBLIC_DOCS` | - | Swagger without secret; `false` in production |
| `SECURITY_ENABLED=false` | local only | disables everything incl. the secret. Never on a server |

Key: `openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out token-private.pem`

## Test checklist (gateway-only)

| Request | Expected |
|---|---|
| any `/api/**` without / with wrong `X-Gateway-Secret` | 403 |
| business API with correct secret (no token) | 200, all rows |
| `POST .../auth/token` with secret + any Keycloak JWT | 200 with tokens |
| `POST .../auth/refresh` valid refresh token | 200, new pair |
| same refresh token again | 401, session revoked |
| `GET /.well-known/jwks.json` | 200, public key |
