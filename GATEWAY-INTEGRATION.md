# Market Intel backend: integration guide

For the **React team**, **DevOps / pipeline** and anyone connecting to the Market Intel Spring Boot backend through the API gateway.

> Companion to the gateway's own README. That one explains the gateway; this one explains what the backend does, what it expects, and what each team must do.

---

## 1. How it works (current scope)

The user is already logged in at Keycloak. The **gateway** validates users. The **backend** trusts the gateway and does not look at users at all. For now **every user gets the same data**.

```
React ──Keycloak JWT──► Gateway ──X-Gateway-Secret──► Backend      (1) token exchange, once per session
React ◄──auth_token + refresh_token────────────────────────────────

React ──auth_token────► Gateway ──X-Gateway-Secret──► Backend      (2) every data request
        (gateway checks it with the backend's public key)

React ──refresh_token─► Gateway ──X-Gateway-Secret──► Backend      (3) when auth_token expires
React ◄──new auth_token + new refresh_token────────────────────────
```

| Who | What it checks |
|---|---|
| **Gateway** | Keycloak JWT (on the exchange route and on Liferay routes). The backend's `auth_token` (signature via JWKS, expiry) on all other `/api/**` routes. |
| **Backend** | **Only** the `X-Gateway-Secret` header. No JWT is validated, there is no Keycloak connection, and no data is filtered per user. |

The backend still **issues** the two tokens. The `auth_token` is the proof, checkable by the gateway, that a request belongs to a session the backend started.

---

## 2. Endpoints (all via the gateway, base `http://localhost:8090` locally)

| Method and path | Needs | Purpose |
|---|---|---|
| `POST /api/spend-insights/auth/token` | `Authorization: Bearer <Keycloak JWT>` | Exchange the Keycloak token for backend tokens. |
| `POST /api/spend-insights/auth/refresh` | JSON body, **no** `Authorization` header | Rotate tokens. |
| `POST /api/spend-insights/auth/logout` | `Authorization: Bearer <auth_token>` + JSON body | End the session. Returns `204`. |
| `GET /api/spend-insights/...` and other `/api/**` data routes | `Authorization: Bearer <auth_token>` | Business data. |
| `GET /.well-known/jwks.json` (backend only) | nothing | Public key. The gateway fetches this directly. React never calls it. |

### Token response (exchange and refresh)

```json
{
  "auth_token": "eyJraWQiOi...",
  "refresh_token": "lAAKZMaNjimltVY2VS9dIzH5jrbZZxHCld8xPQv1-x4",
  "token_type": "Bearer",
  "expires_in": 1800,
  "refresh_expires_in": 604800
}
```

### Refresh / logout request body

```json
{ "refresh_token": "lAAKZMaNjimltVY2VS9dIzH5jrbZZxHCld8xPQv1-x4" }
```

### The tokens

| | `auth_token` | `refresh_token` |
|---|---|---|
| Format | RS256 JWT, claims `iss`, `aud`, `sub`, `exp`, `iat`, `jti`, `token_use=access` | Random opaque string (43 characters) |
| Lifetime | **30 minutes** (`expires_in` seconds) | **7 days**, renewed on each refresh |
| Used for | Every data request | Only `/auth/refresh` and `/auth/logout` |
| Reusable | Until it expires | **One time only** (see below) |

The `refresh_token` is **single use**. Each refresh returns a new one, and the old one stops working at once. If an old one is presented again, the backend treats it as stolen and **ends the whole session** (all later refreshes fail).

---

## 3. React team: what to build

### The flow

1. **After Keycloak login**: call `POST /api/spend-insights/auth/token` once with the Keycloak access token. Keep `auth_token` and `refresh_token`.
2. **Every data call** (`/api/spend-insights/**`, `/api/**`): send `Authorization: Bearer <auth_token>`. Never send the Keycloak token to these routes; they return `401`.
3. **When a data call returns `401`**: the `auth_token` has expired. Call `/auth/refresh` **once**, store the new pair, and **retry the failed request once**.
4. **If refresh also fails with `401`**: the backend session is over. Repeat the step 1 exchange with a fresh Keycloak token. If that fails too, send the user to login.

### Rules that matter

| Rule | Why |
|---|---|
| **Run only one refresh at a time.** If several requests get a `401` together, they must wait for the same refresh and then retry. | The refresh token works once. Two parallel refreshes make the second fail and **end the whole session**. |
| **Never send `Authorization` on `/auth/refresh`.** | The gateway checks any bearer token it sees, even on routes that need none, and an expired token may be rejected with `401`. |
| **Replace both tokens** with the ones in each response. | The old refresh token is dead as soon as the new one is issued. |
| **Retry a request at most once** after refreshing. | Prevents endless `401` loops. |
| **Get a fresh Keycloak token before every exchange** (for example `keycloak.updateToken(30)`). | Keycloak tokens live about 5 minutes. |
| **Do not log tokens** and do not put them in URLs. | They are credentials. |
| **Keep the tokens in memory** if you can. | A reload can silently redo the exchange, because the Keycloak session still exists. Storing them in `localStorage` makes them readable by any injected script. Use `sessionStorage` only if the team accepts that. |

### What each status means

| Status | Meaning | React should |
|---|---|---|
| `401` on a data call | `auth_token` expired, invalid or missing | Refresh once, retry once (rules above) |
| `401` on `/auth/refresh` | Refresh token expired, already used, or revoked | Redo the exchange, else go to login |
| `401` on `/auth/token` | The gateway rejected the Keycloak token (expired, wrong client or issuer) | Get a fresh Keycloak token once and retry, else go to login |
| `403` | Gateway secret or configuration error | Do **not** retry; show an error and report it |
| `429` | Gateway rate limit (data 20 requests/s, burst 40; refresh 2/s, burst 5) | Wait and retry later |
| `503` `{"error":"SPRING_SERVICE_UNAVAILABLE"}` | Backend down or slower than 8 seconds | Show "try again later" |
| `400` | Bad request body | Fix the request |

The backend's own error body is `{"timestamp","status","errorCode","message","path"}`. The gateway's `401` and `429` may have an empty body, so decide using the **status code only**.

### Axios example

```js
import axios from "axios";

const BASE = import.meta.env.VITE_API_GATEWAY_URL;
const api  = axios.create({ baseURL: BASE });   // all data calls
const auth = axios.create({ baseURL: BASE });   // token calls: no interceptors, no Authorization

let tokens = null;          // { authToken, refreshToken }  (in memory)
let renewing = null;        // the one running renewal, shared by all waiting requests

const save = (d) => { tokens = { authToken: d.auth_token, refreshToken: d.refresh_token }; };

export async function exchange(keycloakToken) {
  const { data } = await auth.post("/api/spend-insights/auth/token", null,
    { headers: { Authorization: `Bearer ${keycloakToken}` } });
  save(data);
}

async function renew() {
  try {
    const { data } = await auth.post("/api/spend-insights/auth/refresh",
      { refresh_token: tokens.refreshToken });          // no Authorization header
    save(data);
  } catch (e) {
    if (e.response?.status !== 401) throw e;
    await keycloak.updateToken(30);                     // fresh Keycloak token
    await exchange(keycloak.token);                     // session over: start a new one
  }
}

api.interceptors.request.use((cfg) => {
  if (tokens) cfg.headers.Authorization = `Bearer ${tokens.authToken}`;
  return cfg;
});

api.interceptors.response.use(
  (res) => res,
  async (error) => {
    const req = error.config;
    if (error.response?.status === 401 && tokens && !req._retried) {
      req._retried = true;
      renewing = renewing || renew().finally(() => { renewing = null; });
      try {
        await renewing;
      } catch {
        tokens = null;
        keycloak.login();                               // nothing left to try
        return Promise.reject(error);
      }
      return api(req);                                  // retried with the new auth_token
    }
    return Promise.reject(error);
  }
);

export async function logout() {
  try {
    await api.post("/api/spend-insights/auth/logout", { refresh_token: tokens?.refreshToken });
  } catch { /* ignore: the local session is cleared anyway */ }
  tokens = null;
}
```

Optionally renew about 60 seconds before `expires_in` runs out. Keep the single-renewal rule and the `401` handler anyway.

### Things to know

- **Same data for everyone**: the backend returns all rows, whoever the user is. Development databases include dummy rows such as "Other-account record 1"; that is expected for now.
- **Logout** goes through the gateway as a normal data route and needs a **valid** `auth_token`. If it returns `401`, just clear the tokens locally.
- Keycloak tokens are still used for the **Liferay** routes (`/o/c/**`) and for the exchange.

---

## 4. DevOps / pipeline

### 4.1 Backend settings (environment variables)

| Variable | Required | Meaning |
|---|---|---|
| `GATEWAY_SECRET` | **yes** | Must equal the gateway's `GATEWAY_SHARED_SECRET`. Long random value, kept in a secret manager. Without it the app refuses to start. |
| `AUTH_PRIVATE_KEY` | **yes** | RSA private key, PKCS#8 PEM text or `file:/path/token-private.pem`. Same key on every instance. Never share it with the gateway or React. |
| `AUTH_TOKEN_ISSUER` | **yes** | Value of `iss` in issued tokens, e.g. `https://market-intel.local`. Must be agreed with the gateway. |
| `AUTH_TOKEN_AUDIENCE` | **yes** | Value of `aud`, e.g. `market-intel-api`. |
| `SECURITY_MODE` | no | `gateway-only` (default, current scope). `token` is for a future per-user mode. |
| `SECURITY_ENABLED` | no | Keep `true`. `false` is local development only and **removes the secret check**. |
| `AUTH_ACCESS_TTL`, `AUTH_REFRESH_TTL` | no | Default `30m` and `7d`. |
| `AUTH_BASE_PATH` | no | Default `/api/spend-insights/auth`; must match the gateway's token and refresh paths. |
| `GATEWAY_IPS` | no | Comma-separated gateway addresses or CIDRs as an extra layer. |
| `PUBLIC_DOCS` | no | Set `false` in production (turns off the Swagger pages without a secret). |
| `AUTH_ALLOW_EPHEMERAL_KEY` | no | `true` makes a throw-away key. **Local testing only.** |
| Database variables | yes | As before. |

Create a key once:

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out token-private.pem
```

The app stops at startup with a clear message if a required value is missing.

### 4.2 Gateway settings that must be changed

| Gateway `.env` | Value | Why |
|---|---|---|
| `SPRING_JWT_MODE` | `JWKS` | The backend signs with RS256. The default `HS256` cannot validate it. |
| `SPRING_JWT_JWKS_URI` | `<backend URL>/.well-known/jwks.json` | Where the gateway reads the public key. Must be reachable from the gateway container. |
| `SPRING_JWT_SECRET` | any value | Not used in JWKS mode. Never put the same string in the backend. |
| `GATEWAY_SHARED_SECRET` | same as backend `GATEWAY_SECRET` | The `X-Gateway-Secret` header value. |
| `SPRING_BOOT_BASE_URL` | the backend URL | Locally `http://host.docker.internal:8081`. |
| `KEYCLOAK_EXPECTED_ISSUER` | the exact `iss` of real Keycloak tokens | A mismatch makes every token exchange return `401`. |

**Recommended gateway change:** its JWKS decoder checks only signature and expiry. Add checks for `iss` = `AUTH_TOKEN_ISSUER` and `aud` = `AUTH_TOKEN_AUDIENCE`.

The gateway can cache the public key, and it must re-fetch when it sees a `kid` it doesn't know. Replacing the signing key invalidates all current tokens until clients exchange again.

### 4.3 Network and security

- The backend port must accept connections **only from the gateway**. The secret is the second layer; the network rule is the first.
- The backend must be able to reach the database. The gateway must be able to reach the backend, the Keycloak JWKS URL and Redis.
- Use HTTPS between React and the gateway.
- `X-Gateway-Secret` must never reach React or appear in logs. The gateway already removes any value sent by outside callers.
- Do not log `Authorization` headers or token response bodies.
- The refresh route's rate limit is keyed by client IP. Users behind one corporate IP share its 5-request burst.

### 4.4 Database

The backend needs one table, created automatically when `spring.jpa.hibernate.ddl-auto=update` is set. Otherwise run this once:

```sql
CREATE TABLE springboot.auth_refresh_tokens (
  id BIGSERIAL PRIMARY KEY,
  token_hash VARCHAR(64) NOT NULL UNIQUE,
  family_id VARCHAR(36) NOT NULL,
  subject VARCHAR(255) NOT NULL,
  account_external_reference_code VARCHAR(100),      -- empty in gateway-only mode
  issued_at TIMESTAMPTZ NOT NULL,
  expires_at TIMESTAMPTZ NOT NULL,
  revoked_at TIMESTAMPTZ
);
CREATE INDEX idx_auth_refresh_family  ON springboot.auth_refresh_tokens (family_id);
CREATE INDEX idx_auth_refresh_expires ON springboot.auth_refresh_tokens (expires_at);
```

If the table already exists from an older version with the account column set to `NOT NULL`, token requests fail with `500 DATABASE_ERROR`. Fix:

```sql
ALTER TABLE springboot.auth_refresh_tokens
  ALTER COLUMN account_external_reference_code DROP NOT NULL;
```

Only hashes of refresh tokens are stored. Expired rows are deleted automatically every hour.

### 4.5 Pipeline

- Build: `./mvnw clean verify`. Java 21.
- Deploy order: database table, then backend, then gateway settings, then gateway.
- Liveness check for the backend: `GET /.well-known/jwks.json` returns `200` with no secret (it contains only the public key).
- Verify after every deploy with the checks in section 5.

---

## 5. Verification checklist (after deployment)

Set `GW` to the gateway URL and `BE` to the backend URL. Get tokens straight from the backend with the secret, which stands in for the gateway:

```powershell
$GW="http://localhost:8090"; $BE="http://localhost:8081"; $S="<GATEWAY_SECRET>"
$r = curl.exe -s -X POST -H "X-Gateway-Secret: $S" "$BE/api/spend-insights/auth/token" | ConvertFrom-Json
```

| # | Test | Expected |
|---|---|---|
| 1 | Data route through the gateway with no token | `401` |
| 2 | Same route with `Authorization: Bearer $($r.auth_token)` | `200` with data |
| 3 | Same with one character of the token changed | `401` |
| 4 | Backend directly with no `X-Gateway-Secret` | `403` |
| 5 | `POST $GW/api/spend-insights/auth/refresh` with the refresh token body and **no** Authorization header | `200`, new pair |
| 6 | Repeat step 5 with the same old refresh token | `401` |
| 7 | `GET $BE/.well-known/jwks.json` | `200`, a key with `"alg":"RS256"` |
| 8 | Real exchange: `POST $GW/api/spend-insights/auth/token` with a fresh Keycloak token | `200` with both tokens |
| 9 | Run with `AUTH_ACCESS_TTL=2m`: after 2 minutes a data call returns `401`; refresh; retry returns `200` | as described |
| 10 | Stop the backend and call a data route | `503` fallback JSON |

Steps 1 to 7 and 9 need no Keycloak token. Step 8 checks the gateway's Keycloak settings.

---

## 6. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `401` on data calls with a fresh token | The gateway is not in JWKS mode, or it holds an old key. Check `SPRING_JWT_MODE` and the URI, then restart the gateway. |
| `403` `Requests are only accepted from the API gateway` | `GATEWAY_SECRET` and `GATEWAY_SHARED_SECRET` differ. |
| `503` `SPRING_SERVICE_UNAVAILABLE` | The gateway cannot reach the backend (address, firewall, backend down). |
| `500 DATABASE_ERROR` on `/auth/token` | The refresh table is missing or has the old `NOT NULL` column (section 4.4). |
| `401` on `/auth/token` through the gateway | Gateway rejected the Keycloak token: wrong `KEYCLOAK_EXPECTED_ISSUER`, wrong client (`azp`) or an expired token. This is gateway or Keycloak configuration, not the backend. |
| `401` on `/auth/refresh` right after a normal exchange | An `Authorization` header was sent, or the refresh token was already used (two refreshes at once). |
| All tokens fail after a backend restart | The backend used a throw-away key. Set `AUTH_PRIVATE_KEY`. |
| Backend won't start | A required variable is missing; the log names it. |

---

## 7. Later: per-user data

Setting `SECURITY_MODE=token` switches on full validation: the backend then verifies the Keycloak token at exchange, checks the `auth_token` on every data request, and filters data by the user's account. It needs `KEYCLOAK_ISSUER`, `KEYCLOAK_JWK_SET_URI`, `KEYCLOAK_ALLOWED_AZP` and `KEYCLOAK_ACCOUNT_CLAIM` on the backend. React's flow does not change.
