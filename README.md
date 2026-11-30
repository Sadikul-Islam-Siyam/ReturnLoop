# ReturnLoop

Smart Reusable Packaging and Deposit Management Platform — CSE 3220 Software Engineering Lab.

## Team
- **Siyam** — Foundation, Security/JWT, Auth, Catalogue, Partners, Buyer & Seller UI
- **Sami** — Docker, Container CRUD & QR, State & Strategy Patterns, Inspection, Admin UI
- **Rupam** — CI/CD, Wallet Ledger, Borrow Flow, Observer & Factory Patterns, Demo Seeder, Render Deployment

---

## Security

ReturnLoop uses a **stateless JWT authentication and role-based authorization** architecture built on **Spring Security 6** and **JJWT 0.12.6**.

### 1. Password Hashing & Admin Seeding
- Passwords are hashed using **`BCryptPasswordEncoder(12)`** (work factor 12; hashes stored in `users.password_hash` begin with `$2a$12$`) and are never logged or returned in API responses.
- Public self-registration (`POST /api/v1/auth/register`) only accepts `BUYER` and `SELLER` roles (`@Pattern(regexp = "BUYER|SELLER")`). Self-registering as `ADMIN` is rejected with `400 Bad Request`.
- When a `SELLER` registers, a linked `Partner` row is atomically created in the same transaction.
- At startup, `DataSeeder` (`@Order(1)`) seeds the three roles (`ROLE_ADMIN`, `ROLE_SELLER`, `ROLE_BUYER`) and, if `ADMIN_EMAIL` and `ADMIN_PASSWORD` environment variables are provided, creates the initial `ADMIN` account (`System Admin`).

### 2. Stateless JWT Flow (HS256)
- `JwtTokenProvider` decodes the Base64 secret from `JWT_SECRET` (`app.jwt.secret`) and fails fast in `@PostConstruct` (`IllegalStateException`) if the decoded key is shorter than 32 bytes (256 bits).
- On `POST /api/v1/auth/login`, credentials are verified via `AuthenticationManager` + `CustomUserDetailsService`. A signed **HS256** JWT is returned containing:
  - `sub`: user's lower-cased email
  - `uid`: user's database ID (`Long`)
  - `role`: `"ADMIN"` | `"SELLER"` | `"BUYER"` (without the `ROLE_` prefix)
  - `iat` and `exp`: issued-at and expiration timestamps
- `JwtAuthenticationFilter` (`OncePerRequestFilter`) inspects `Authorization: Bearer <token>` on every request:
  - Valid token → populates `SecurityContextHolder` with `UserPrincipal(id, email, role)` and authority `ROLE_<role>`.
  - Invalid or expired token → clears the security context and continues the filter chain so protected endpoints trigger the JSON 401 entry point.

### 3. Role-Based Access Control (URL Rules + `@PreAuthorize`)
- **Public URLs (`permitAll`)**:
  - `POST /api/v1/auth/register`, `POST /api/v1/auth/login`
  - `GET /api/v1/container-types/**`
  - `/actuator/health/**`, `/actuator/info`, `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`
  - Static UI assets: `/`, `/*.html`, `/css/**`, `/js/**`, `/favicon.ico`, `/error`
- **Method-level RBAC (`@EnableMethodSecurity`)**: Every non-public controller endpoint enforces `@PreAuthorize("hasRole('...')")`, `hasAnyRole(...)`, or `isAuthenticated()`, combined with resource-ownership checks inside services (e.g., a `SELLER` can only update their own `Partner` profile).

### 4. RFC 7807 `ProblemDetail` 401 & 403 JSON Responses
Both the security filter chain (`JsonAuthenticationEntryPoint`, `JsonAccessDeniedHandler`) and `GlobalExceptionHandler` return `application/problem+json`:

**401 Unauthorized (missing, tampered, or expired token):**
```json
{
  "type": "about:blank",
  "title": "Unauthorized",
  "status": 401,
  "detail": "Authentication required or token invalid",
  "instance": "/api/v1/containers",
  "timestamp": "2026-12-01T06:00:00Z"
}
```

**403 Forbidden (authenticated user lacks required role or ownership):**
```json
{
  "type": "about:blank",
  "title": "Forbidden",
  "status": 403,
  "detail": "Access Denied",
  "instance": "/api/v1/container-types",
  "timestamp": "2026-12-01T06:00:00Z"
}
```

---

## API Endpoints

All REST endpoints are prefixed with `/api/v1`. Interactive OpenAPI documentation is available at `/swagger-ui.html`.

| # | Method | Path | Roles | Success Code | Description |
|---|---|---|---|---|---|
| A1 | `POST` | `/api/v1/auth/register` | PUBLIC | `201 Created` | Register a `BUYER` or `SELLER` (creates `Partner` for `SELLER`) |
| A2 | `POST` | `/api/v1/auth/login` | PUBLIC | `200 OK` | Authenticate and receive HS256 Bearer JWT |
| A3 | `GET` | `/api/v1/auth/me` | AUTH | `200 OK` | Get current authenticated user profile |
| A4 | `POST` | `/api/v1/auth/logout` | AUTH | `204 No Content` | Stateless logout (client clears stored JWT) |
| P1 | `GET` | `/api/v1/partners` | AUTH | `200 OK` | List all partner restaurants |
| P2 | `GET` | `/api/v1/partners/{id}` | AUTH | `200 OK` | Get partner details and supported container types |
| P3 | `POST` | `/api/v1/partners` | ADMIN | `201 Created` | Create a partner profile for a seller account |
| P4 | `PUT` | `/api/v1/partners/{id}` | ADMIN, SELLER (own) | `200 OK` | Update partner details and `@ManyToMany` supported types |
| P5 | `DELETE` | `/api/v1/partners/{id}` | ADMIN | `204 No Content` | Soft-deactivate a partner (`is_active = false`) |
| T1 | `GET` | `/api/v1/container-types` | PUBLIC | `200 OK` | List all container types sorted by name |
| T2 | `GET` | `/api/v1/container-types/{id}` | PUBLIC | `200 OK` | Get container type specification by ID |
| T3 | `POST` | `/api/v1/container-types` | ADMIN | `201 Created` | Create a new container type in the catalogue |
| T4 | `PUT` | `/api/v1/container-types/{id}` | ADMIN | `200 OK` | Update an existing container type |
| T5 | `DELETE` | `/api/v1/container-types/{id}` | ADMIN | `204 No Content` | Delete a container type (409 if in use by containers) |
| C1 | `POST` | `/api/v1/containers` | ADMIN | `201 Created` | Register a physical QR-serialized container at a partner |
| C2 | `GET` | `/api/v1/containers` | ADMIN, SELLER | `200 OK` | List containers (optional `status` and `partnerId` filters) |
| C3 | `GET` | `/api/v1/containers/{id}` | AUTH | `200 OK` | Get physical container details by ID |
| C4 | `GET` | `/api/v1/containers/qr/{uuid}` | AUTH | `200 OK` | Look up physical container by QR UUID |
| C5 | `GET` | `/api/v1/containers/{id}/qr-image` | AUTH | `200 OK` | Generate 300×300 PNG QR code image via ZXing |
| C6 | `PUT` | `/api/v1/containers/{id}` | ADMIN | `200 OK` | Update container type/location (when `AVAILABLE`) |
| C7 | `PUT` | `/api/v1/containers/{id}/condition` | SELLER (own), ADMIN | `200 OK` | Apply condition transition (`COMPLETE_CLEANING`, `REPAIR`, `RETIRE`) |
| C8 | `DELETE` | `/api/v1/containers/{id}` | ADMIN | `204 No Content` | Retire a container via State Pattern |
| B1 | `POST` | `/api/v1/borrows/issue` | SELLER | `201 Created` | Issue container to buyer and lock deposit in escrow |
| B2 | `POST` | `/api/v1/borrows/return` | SELLER | `200 OK` | Cross-location container return and late fee calculation |
| B3 | `GET` | `/api/v1/borrows/my-active` | BUYER | `200 OK` | List buyer's active and returned (unsettled) borrows |
| B4 | `GET` | `/api/v1/borrows/history` | ADMIN, SELLER | `200 OK` | List borrow history (all for `ADMIN`, own partner for `SELLER`) |
| B5 | `GET` | `/api/v1/borrows/{id}` | AUTH (involved/ADMIN) | `200 OK` | Get borrow transaction details by ID |
| W1 | `GET` | `/api/v1/wallets/balance` | BUYER | `200 OK` | Get available wallet balance and amount locked in escrow |
| W2 | `POST` | `/api/v1/wallets/top-up` | BUYER | `201 Created` | Top up simulated BDT credits in immutable wallet ledger |
| W3 | `GET` | `/api/v1/wallets/transactions` | BUYER, ADMIN | `200 OK` | List immutable wallet ledger entries newest first |
| I1 | `POST` | `/api/v1/inspections` | SELLER (return), ADMIN | `201 Created` | Inspect returned container (`PASS`/`DAMAGED`/`SCRAP`) & settle deposit |
| I2 | `GET` | `/api/v1/inspections/borrow/{borrowId}` | SELLER, ADMIN | `200 OK` | Get inspection log for a borrow transaction |
