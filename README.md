<!-- PROJECT LOGO -->
<br />
<div align="center">
<a id="readme-top"></a>
  <a href="https://github.com/CodecoolGlobal/solar-watch-MVP-java-DelczBalazs">
    <img src="images/yellowsun.png" alt="Logo" width="80" height="80">
  </a>

<h3 align="center">SolarWatch</h3>

  <p align="center">
SolarWatch is a full-stack Java + React demo that shows authentication, external API integrations (weather, maps, sunrise/sunset) and an AI chat microservice on a single dashboard.
    <br />
    <br />
    <br />
    &middot;
    <a href="https://github.com/CodecoolGlobal/solar-watch-MVP-java-DelczBalazs">View Demo</a>
    &middot;
  </p>
</div>

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started-with-docker">Getting started with Docker</a>
      <ul>
        <li><a href="#prerequisites-using-docker">Prerequisites</a></li>
        <li><a href="#quick-start">Quick start</a></li>
        <li><a href="#managing-the-stack">Managing the stack</a></li>
      </ul>
    </li>
    <li>
      <a href="#getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#api-documentation-openapi">API documentation (OpenAPI)</a></li>
    <li><a href="#tests">Tests</a></li>
    <li><a href="#roadmap">Roadmap</a></li>
    <li><a href="#usage">Usage</a></li>
    <li><a href="#contact">Contact</a></li>
    
    
   
  </ol>
</details>

<!-- ABOUT THE PROJECT -->

## About The Project

A full‑stack demo showing authentication and multiple integrations on a single dashboard:

SolarWatch answers a practical question: when does the sun rise and set in a given city, and what is the
weather there right now? It is useful for planning anything that depends on daylight, such as photography,
running, hiking or solar panel checks.

- Sunrise and sunset times for a selected city
- Weather summary cards (temperature, pressure, humidity, wind)
- Google Maps city embed (Google Cloud Maps Embed API)
- AI chat assistant (separate Spring Boot microservice) to ask city‑related questions

The backend (Spring Boot) serves the core API. The AI capability is split into a dedicated microservice so secrets (AI keys) never reach the browser. The frontend (React + Vite + Tailwind) provides an accordion chat panel, loading states, and a dark, glassy UI.

  <p align="center">
External APIs used:
    <br />
    &middot;
    <a href="https://sunrise-sunset.org/api">Sunset and sunrise times API</a>
    &middot;
    <br>
    &middot;
    <a href="https://openweathermap.org/api/geocoding-api">Geocoding API (OpenWeather)</a>
    &middot;
    <br>
    &middot;
    <a href="https://developers.google.com/maps/documentation/embed">Google Maps Embed API (Google Cloud)</a>
    &middot;
  </p>

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Built With

- [![React][React.js]][React-url]
- [![Typescript][Typescript.ts]][Typescript-url]
- [![Tailwind][Tailwind.css]][Tailwind-url]
- [![Springboot][Springboot.jar]][Springboot-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Architecture at a glance

```
Browser ──> Nginx (:80) ──┬─> solarwatch-frontend   React + Vite SPA          (presentation tier)
                          ├─> solarwatch-backend    Spring Boot REST API      (business logic tier)
                          │        └─> PostgreSQL   users, cities, sun_times  (data tier)
                          └─> solarwatch-ai-service Spring Boot, Gemini/OpenAI chat
```

The backend itself is layered:

| Layer | Package | Responsibility |
|---|---|---|
| Controller | `controller`, `security.AuthController` | HTTP endpoints, validation, DTOs in and out |
| Service | `service`, `weather`, `security.AuthService` | Business logic, caching decisions, orchestration |
| Repository | `repository` | Spring Data JPA access to PostgreSQL |
| Client | `client` | Calls to OpenWeather and sunrise-sunset.org |

City coordinates and sunrise/sunset times are stored in the database the first time they are requested, so
repeated lookups do not call the external APIs again.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## API documentation (OpenAPI)

The endpoints are documented with OpenAPI 3, generated from the code by springdoc.

| What | URL (stack running) |
|---|---|
| Swagger UI, backend | http://localhost/swagger-ui/index.html |
| OpenAPI JSON, backend | http://localhost/v3/api-docs |
| Swagger UI, AI service | http://localhost/api/ai/swagger-ui/index.html |
| OpenAPI JSON, AI service | http://localhost/api/ai/v3/api-docs |

A static copy of both specifications is in [`docs/openapi-backend.json`](docs/openapi-backend.json) and
[`docs/openapi-ai-service.json`](docs/openapi-ai-service.json).

To call protected endpoints from Swagger UI: run `POST /api/auth/login`, copy the `token` from the response,
click **Authorize** and paste it.

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | public | Register a user |
| POST | `/api/auth/login` | public | Log in, returns a JWT |
| GET | `/api/solarwatch` | USER, ADMIN | Sunrise and sunset for a city |
| GET | `/api/solarwatch/dashboard` | USER, ADMIN | Sunrise, sunset and current weather |
| GET, POST | `/api/admin/cities` | ADMIN | List / create cities |
| PATCH, DELETE | `/api/admin/cities/{id}` | ADMIN | Update / delete a city |
| GET, POST | `/api/admin/suntimes` | ADMIN | List / create sunrise-sunset records |
| PATCH, DELETE | `/api/admin/suntimes/{id}` | ADMIN | Update / delete a record |
| POST | `/api/ai/chat` | public | Ask the AI assistant about a city |

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Tests

Backend unit and integration tests (JUnit 5, Mockito, H2 in-memory database):

```sh
cd solarwatch-backend
./mvnw test
```

Without a local JDK 21 the same tests run in Docker:

```sh
docker run --rm -v "$PWD/solarwatch-backend:/app" -w /app maven:3.9-eclipse-temurin-21 mvn test
```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- GETTING STARTED WITH DOCKER -->

## Getting started with Docker

Run the full stack (frontend + backend + AI microservice + database + dev Nginx reverse proxy) using Docker.

### Prerequisites using Docker

- Docker Desktop (Windows/macOS) or Docker Engine (Linux)
- Docker Compose v2 (bundled with Docker Desktop)

### Quick start (single command)

1. Open a terminal and **navigate to the project root** (the folder containing `docker-compose.yml`).
2. Copy `.env.example` to `.env` and fill in the values:
   ```sh
   cp .env.example .env
   ```
   | Variable | Required | Purpose |
   |---|---|---|
   | `DATABASE_USERNAME`, `DATABASE_PASSWORD` | yes | Credentials of the PostgreSQL container |
   | `APP_JWT_SECRET` | yes | Random string (32+ characters) used to sign JWT tokens; the backend does not start without it |
   | `OPENWEATHER_API_KEY` | yes | Geocoding and current weather ([openweathermap.org](https://openweathermap.org/api)) |
   | `DB_HOST_PORT` | no | Host port of the database, default `5433` |
   | `AI_PROVIDER`, `GOOGLE_API_KEY` | no | AI chat (Gemini by default). Without a key only the chat panel is unavailable |
   | `VITE_GOOGLE_MAPS_EMBED_KEY` | no | Map widget. Without a key the map is hidden |
3. Build and start the stack in the background:
   ```sh
   docker compose up -d --build
   ```
4. (Optional) Tail logs during the first run:
   ```sh
   docker compose logs -f
   ```
5. Open the app via the dev reverse proxy (Nginx):
   - App (proxied): http://localhost/  
     - Nginx forwards `/` → Vite dev server, `/api` → backend, `/api/ai` → AI microservice
   - API documentation (Swagger UI): http://localhost/swagger-ui/index.html
   - Frontend Vite dev server directly: http://localhost:5173/
   - The backend, the AI service and the database are only reachable inside the Docker network
     (the database is also published on `localhost:5433` for DB tools).

### Managing the stack

- See running services:
  ```sh
  docker compose ps
  ```
- Stop and remove containers (keep data volumes):
  ```sh
  docker compose down
  ```
- Stop only (keep containers for quick restart):
  ```sh
  docker compose stop
  ```
- Rebuild images without cache:
  ```sh
  docker compose build --no-cache
  ```
- **Reset everything** (containers **and** volumes, e.g., wipe the DB):
  ```sh
  docker compose down -v
  ```

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- GETTING STARTED -->

## Getting Started

This section explains how to run the project locally. Follow the steps below:

### Prerequisites

- Node.js and npm (frontend)
- Java 21+ (Spring Boot services)
- IntelliJ IDEA or another IDE

### Installation & Local development

Frontend (React + TypeScript)

1. Navigate to `solarwatch-frontend/`
2. Install packages:
   ```sh
   npm install
   ```
3. Start the development server:
   ```sh
   npm run dev
   ```
4. Open http://localhost:5173/

Backend (Spring Boot)

1. Start a PostgreSQL database named `solarwatch` and set the environment variables
   `APP_JWT_SECRET`, `OPENWEATHER_API_KEY`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`
   (optionally `DB_URL`, default `jdbc:postgresql://localhost:5432/solarwatch`).

2. Open the `solarwatch-backend/` folder in IntelliJ IDEA and run `SolarWatchApplication`.

   - Alternatively, you can start the backend from the terminal with:

   ```sh
   mvn spring-boot:run
   ```

3. The backend will be available at http://localhost:8080/ by default.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

## Roadmap

Known weaknesses and planned improvements are listed in [`docs/ROADMAP.md`](docs/ROADMAP.md).

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- USAGE EXAMPLES -->

## Usage

1. Register and log in.
2. Open the SolarWatch dashboard.
3. Enter a city to see:
   - Sunrise and sunset times
   - Weather summary cards (temperature, pressure, humidity, wind)
   - Google Maps city embed (if `VITE_GOOGLE_MAPS_EMBED_KEY` is set)
   - AI Assistant accordion → ask questions about the selected city

Notes
- The AI service uses a separate API key on the server. If the provider returns 429 (insufficient quota), you’ll see a friendly message in the UI.
- In development, Vite proxies `/api` to :8080 and `/api/ai` to :8082.

### Environment variables

AI microservice (server):
- `AI_PROVIDER` – gemini (default) or openai
- For Gemini:
  - `GOOGLE_API_KEY` – required
  - `AI_GEMINI_MODEL` – optional (default: gemini-2.5-flash)
- For OpenAI:
  - `AI_OPENAI_API_KEY` – required
  - `AI_OPENAI_MODEL` – optional (default: gpt-4o-mini)

Frontend:
- `VITE_GOOGLE_MAPS_EMBED_KEY` – Google Maps Embed API key (Google Cloud) to show the map
- `VITE_AI_BASE_URL` – optional for production if the AI service is on a different origin; in dev the proxy is used

  <p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- CONTACT -->

## Contact

Délczeg Balázs - dbalazsworkemail@gmail.com

Project Link - [GitHub repository](https://github.com/CodecoolGlobal/solar-watch-MVP-java-DelczBalazs)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- MARKDOWN LINKS & IMAGES -->
<!-- https://www.markdownguide.org/basic-syntax/#reference-style-links -->

[contributors-shield]: https://img.shields.io/github/contributors/github_username/repo_name.svg?style=for-the-badge
[contributors-url]: https://github.com/github_username/repo_name/graphs/contributors
[forks-shield]: https://img.shields.io/github/forks/github_username/repo_name.svg?style=for-the-badge
[forks-url]: https://github.com/github_username/repo_name/network/members
[stars-shield]: https://img.shields.io/github/stars/github_username/repo_name.svg?style=for-the-badge
[stars-url]: https://github.com/github_username/repo_name/stargazers
[issues-shield]: https://img.shields.io/github/issues/github_username/repo_name.svg?style=for-the-badge
[issues-url]: https://github.com/github_username/repo_name/issues
[license-shield]: https://img.shields.io/github/license/github_username/repo_name.svg?style=for-the-badge
[license-url]: https://github.com/github_username/repo_name/blob/master/LICENSE.txt
[linkedin-shield]: https://img.shields.io/badge/-LinkedIn-black.svg?style=for-the-badge&logo=linkedin&colorB=555
[linkedin-url]: https://linkedin.com/in/linkedin_username
[product-screenshot]: images/screenshot.png
[React.js]: https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB
[React-url]: https://reactjs.org/
[Typescript.ts]: https://shields.io/badge/TypeScript-3178C6?logo=TypeScript&logoColor=FFF&style=flat-square
[Typescript-url]: https://www.typescriptlang.org/
[Tailwind.css]: https://img.shields.io/badge/Tailwind_CSS-grey?style=for-the-badge&logo=tailwind-css&logoColor=38B2AC
[Tailwind-url]: https://tailwindcss.com/
[Springboot.jar]: https://img.shields.io/badge/SpringBoot-6DB33F?style=flat-square&logo=Spring&logoColor=white
[Springboot-url]: https://spring.io/projects/spring-boot
