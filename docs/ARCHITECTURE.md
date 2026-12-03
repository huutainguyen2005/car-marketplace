# Car Marketplace Architecture

## 1. Architectural Style
The backend follows a **Modular Monolith** architecture organized by business feature under `com.carmarketplace`. Each feature module encapsulates its own controller, service, repository, entity, DTOs, and mappers, avoiding premature microservices overhead while keeping clear module boundaries.

### Backend Package Structure
```text
com.carmarketplace
├── config          # CORS, OpenAPI, Web configuration
├── common          # ApiResponse, PageResponse, GlobalExceptionHandler, custom exceptions
├── security        # Spring Security OAuth2 Resource Server, Clerk JWT validation, CurrentUserService
├── webhook         # Clerk webhook endpoint, Svix signature verification, idempotent event processing
├── user            # User profile, role/status management, fallback provisioning
├── vehicle         # Car brands and models catalog
├── listing         # Vehicle listings, status transitions, search specifications, image management
├── favorite        # Saved listings with database-level uniqueness
├── inquiry         # Buyer-seller inquiries and status lifecycle
├── storage         # StorageService abstraction (LocalStorageService, CloudinaryStorageService)
└── admin           # Moderation, user suspension/reactivation, real-time platform statistics
```

## 2. Authentication & Authorization Flow
Authentication is delegated to **Clerk**, while authorization and business permissions remain strictly in **Spring Boot**:

1. **Frontend (React + `@clerk/react`)**:
   - Handles Sign In, Sign Up, Sign Out, Google OAuth, and session management.
   - Attaches the Clerk session JWT as `Authorization: Bearer <token>` on protected API requests.
2. **Backend (Spring Security OAuth2 Resource Server)**:
   - Verifies JWT signatures via Clerk's JWKS endpoint (`CLERK_JWKS_URL`) and validates `iss` (`CLERK_ISSUER_URI`), `exp`, and `nbf`.
   - Extracts `sub` (Clerk User ID) from the verified token.
   - Resolves or provisions the local `users` record (default role `USER`, status `ACTIVE`) and enforces `ACTIVE` account status on every request.
   - Enforces `ROLE_USER` and `ROLE_ADMIN` using database-backed roles.
3. **User Synchronization (Webhooks)**:
   - `POST /api/v1/webhooks/clerk` verifies Svix headers (`svix-id`, `svix-timestamp`, `svix-signature`) against the raw request body using `CLERK_WEBHOOK_SIGNING_SECRET`.
   - Processes `user.created`, `user.updated`, and `user.deleted` idempotently via `clerk_webhook_events`.

## 3. API Boundaries
All REST endpoints are prefixed with `/api/v1`:
- `/api/v1/listings/**` — Public search/detail for `ACTIVE` listings; authenticated CRUD & lifecycle actions for owners.
- `/api/v1/brands/**` — Public car brand and model catalog.
- `/api/v1/users/me/**` — Authenticated user profile and personal listings.
- `/api/v1/favorites/**` — Authenticated saved vehicles.
- `/api/v1/inquiries/**` — Authenticated buyer/seller inquiries.
- `/api/v1/admin/**` — `ROLE_ADMIN` only (moderation, user status, platform metrics).
- `/api/v1/webhooks/clerk` — Svix-verified Clerk webhook receiver.

## 4. Storage Abstraction
`StorageService` decouples image persistence from business logic:
- `LocalStorageService` (active in `dev` / `local` profiles): stores files in a local upload directory.
- `CloudinaryStorageService` (active in `prod` or when configured): uploads and deletes assets on Cloudinary without exposing `CLOUDINARY_API_SECRET` to the frontend.

## 5. Production Deployment Topology
| Component | Platform | Notes |
|---|---|---|
| Frontend | Vercel | React + Vite SPA, `VITE_*` public env vars only |
| Backend | Render | Dockerized Spring Boot Web Service |
| Database | Supabase PostgreSQL | Managed PostgreSQL with SSL & Flyway migrations |
| Auth | Clerk | JWKS + Svix webhooks |
| Media | Cloudinary | Vehicle images |

## 6. Development Roadmap
- **Phase 0**: Workspace inspection, architecture, ERD, and roadmap.
- **Phase 1**: Spring Boot + Flyway + OpenAPI foundation, React + Vite + Tailwind + ClerkProvider foundation, Docker Compose.
- **Phase 2**: Clerk JWT security, local user provisioning, Svix webhooks, user profile APIs.
- **Phase 3**: Brands, models, vehicle listings, status state machine, image upload & storage abstraction.
- **Phase 4**: Server-side JPA Specifications search, filtering, sorting, pagination, and public UI.
- **Phase 5**: Favorites, buyer-seller inquiries, user dashboard, My Listings.
- **Phase 6**: Admin dashboard, user management, listing moderation workflow.
- **Phase 7**: Full frontend completion with loading/empty/error states and form validation.
- **Phase 8**: Unit, integration (Testcontainers), frontend tests, and query optimization.
- **Phase 9**: Production deployment to Supabase, Render, and Vercel.

