# Senox – OTT Streaming Platform

Full-stack OTT video streaming ecosystem built with **Flutter** (Web, Windows, Linux, macOS, Android, iOS) and **Java Spring Boot**, backed by **Neon PostgreSQL** and **ImageKit.io**.

## Repository Structure

```text
senox/
├── backend/                  # Java 21 / Spring Boot 3.4.5 REST API + Flyway + Dockerfile
├── frontend/                 # Multi-platform Flutter app (Web, Windows, Linux, macOS, Android, iOS)
├── docs/                     # PRD, Roadmap, Compliance, Architecture, and Deployment guides
├── .github/workflows/        # CI (all 6 Flutter targets + Maven/Docker) & Prod CD (Vercel + Render)
├── render.yaml               # Render Blueprint for Spring Boot backend
└── vercel.json               # Vercel static/SPA config for Flutter Web
```

## Documentation Index

| Document | Description |
| :--- | :--- |
| [Product Requirements Document (v1.1)](./docs/PRD.md) | Complete product specification (Sections 1–21) |
| [Delivery Roadmap & Acceptance Criteria](./docs/ROADMAP.md) | Phased scope, timelines, KPIs, and MVP checklist |
| [Compliance, Policy & Risk Register](./docs/COMPLIANCE.md) | India legal checklist (IT Rules 2021, DPDP Act 2023, RBI, GST/TDS, DLT) |
| [Architecture Overview](./docs/ARCHITECTURE.md) | Backend modules, Neon DB, and ImageKit.io integration |
| [Deployment & CI/CD Guide](./docs/DEPLOYMENT.md) | Render, Vercel, Neon, ImageKit, and GitHub Actions setup |

## Local Development

### Backend (Spring Boot)
```bash
cd backend
mvn test
mvn spring-boot:run
```
- Runs with Flyway migrations against `NEON_DATABASE_URL` when set, or in-memory PostgreSQL-mode H2 by default for local development.
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Default bootstrap admin email: `admin@senox.in` (override with `SENOX_BOOTSTRAP_ADMIN_EMAIL` / `SENOX_BOOTSTRAP_ADMIN_PASSWORD`; MFA secret `SENOX-MFA-DEFAULT` or OTP).

### Frontend (Flutter)
```bash
cd frontend
flutter pub get
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:8080
```
Supported targets: `web`, `windows`, `linux`, `macos`, `android`, `ios`.
