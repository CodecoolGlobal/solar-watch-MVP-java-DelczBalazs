# SolarWatch roadmap

Known weaknesses and planned improvements, in the order they should be done.
Each item lists the files it is expected to touch.

## Done (December 2026)

- OpenAPI documentation and Swagger UI for the backend and the AI service
- One-command Docker start (`.env.example`, configurable database port)
- AI chat endpoint: wildcard CORS removed, request size limits added
- Frontend dependencies updated to versions without known advisories (except zod, see below)
- Consistent JSON error format, 404 for missing resources, admin rule order fixed

## 1. Security

| # | Item | Why | Files expected to change |
|---|---|---|---|
| 1.1 | Require a valid JWT on `/api/ai/chat` | Today anyone who reaches the server can use the AI quota | `solarwatch-ai-service/pom.xml` (Spring Security, jjwt), new `ai/security/JwtAuthenticationFilter.java`, new `ai/security/SecurityConfig.java`, `ai/resources/application.properties`, `docker-compose.yml` (pass `APP_JWT_SECRET`), `solarwatch-frontend/src/lib/http-ai.ts` (send the token) |
| 1.2 | Rate limiting on login, registration and AI chat | Prevents password guessing and quota abuse | `solarwatch-backend/pom.xml` (Bucket4j), new `security/RateLimitFilter.java`, `security/SecurityConfig.java`, `nginx/prod/default.conf` (`limit_req`) |
| 1.3 | Upgrade zod to version 4 | Remaining `npm audit` advisory; breaking change | `solarwatch-frontend/package.json`, `package-lock.json`, `src/lib/safeZodResolver.ts`, `src/pages/LoginPage.tsx`, `src/pages/RegisterPage.tsx`, `src/pages/SolarWatchPage.tsx` |
| 1.4 | Stronger password rules (min. 8 characters) | 6 characters is weak | `dto/auth/RegisterRequest.java`, `src/pages/RegisterPage.tsx` |
| 1.5 | Refresh tokens and server-side logout | A stolen token stays valid for an hour and cannot be revoked | new `entity/user/RefreshToken.java`, new `repository/RefreshTokenRepository.java`, `security/AuthService.java`, `security/AuthController.java`, `security/JwtService.java`, `dto/auth/AuthResponse.java`, `src/features/auth/AuthProvider.tsx`, `src/lib/http.ts` |
| 1.6 | Keep the token in an HttpOnly cookie instead of `localStorage` | Protects the token from XSS | `security/AuthController.java`, `security/JwtAuthenticationFilter.java`, `security/SecurityConfig.java` (CSRF back on), `src/features/auth/AuthProvider.tsx`, `src/lib/http.ts` |
| 1.7 | Neutral registration response | "Email already registered" reveals which emails exist | `security/AuthService.java`, `src/pages/RegisterPage.tsx` |
| 1.8 | Run containers as a non-root user; stop publishing the database port by default | Limits damage if a container is compromised | `solarwatch-backend/Dockerfile`, `solarwatch-ai-service/Dockerfile`, `docker-compose.yml` |
| 1.9 | HTTPS for any deployment outside localhost | Tokens and passwords travel in clear text over HTTP | `nginx/prod/default.conf`, `docker-compose.yml` |

## 2. Quality

| # | Item | Why | Files expected to change |
|---|---|---|---|
| 2.1 | Frontend tests (Vitest + React Testing Library) | The frontend has no automated tests | `solarwatch-frontend/package.json`, `vite.config.ts`, new `src/**/*.test.tsx` |
| 2.2 | Tests for the admin services and the security rules | New admin code paths are untested | new `service/CityAdminServiceTest.java`, `service/SunTimesAdminServiceTest.java`, `security/SecurityConfigIT.java` |
| 2.3 | Database migrations with Flyway instead of `ddl-auto=update` | Schema changes become versioned and repeatable | `solarwatch-backend/pom.xml`, `resources/application.properties`, new `resources/db/migration/V1__init.sql` |
| 2.4 | CI pipeline (build, tests, `npm audit`) | Catches regressions before merge | new `.github/workflows/ci.yml` |
| 2.5 | Production frontend image in Compose | Compose currently runs the Vite dev server | `docker-compose.yml`, `solarwatch-frontend/Dockerfile`, `nginx/prod/default.conf` |

## 3. Features

| # | Item | Files expected to change |
|---|---|---|
| 3.1 | Admin screen for the existing admin endpoints, and a way to create the first admin user | new `src/pages/AdminPage.tsx`, new `src/features/admin/admin.api.ts`, `src/app/routes.tsx`, `src/components/Navbar.tsx`, new backend `configuration/AdminSeeder.java` |
| 3.2 | Map without an API key (OpenStreetMap) | `src/components/solarwatch/CityMapEmbed.tsx`, `docker-compose.yml`, `.env.example`, `README.md` |
| 3.3 | Show times in the city's local time zone | `controller/SolarWatchDashboardController.java`, `service/SolarWatchFacade.java`, `src/pages/SolarWatchPage.tsx` |
| 3.4 | Weather forecast and saved favourite cities | new entity, repository, service and controller for favourites; `weather/WeatherService.java`; `src/pages/SolarWatchPage.tsx` |
