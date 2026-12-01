# Deployment & CI/CD Guide

## 1. Database (Neon PostgreSQL)
- Create a Neon project and copy the pooled connection string (`postgresql://...`).
- Spring Boot automatically normalizes `postgresql://...` or `jdbc:postgresql://...` via `NeonDatabaseEnvironmentPostProcessor` and runs Flyway migrations (`V1__init_schema.sql`, `V2__seed_reference_data.sql`) on startup.

## 2. Media Storage & CDN (ImageKit.io)
Set the following environment variables on the Render backend service:
- `IMAGEKIT_PUBLIC_KEY`
- `IMAGEKIT_PRIVATE_KEY`
- `IMAGEKIT_URL_ENDPOINT` (e.g., `https://ik.imagekit.io/<your-id>`)

## 3. Backend Deployment (Render)
1. In Render, choose **New + -> Blueprint** and select this GitHub repository (uses `render.yaml` + `backend/Dockerfile`).
2. Fill in the `sync: false` secrets:
   - `NEON_DATABASE_URL`
   - `IMAGEKIT_PUBLIC_KEY`
   - `IMAGEKIT_PRIVATE_KEY`
   - `IMAGEKIT_URL_ENDPOINT`
   - `SENOX_BOOTSTRAP_ADMIN_PASSWORD`
   - `CORS_ALLOWED_ORIGINS` (set to your Vercel production URL)
3. Health check path: `/actuator/health`.
4. Copy the service **Deploy Hook URL** from Render Settings and add it as GitHub Secret `RENDER_DEPLOY_HOOK_URL`.

## 4. Frontend Deployment (Vercel)
Because you are adding Vercel details manually:
- **Option A (GitHub Actions -> Vercel, recommended):**
  Add these secrets in **GitHub Repository -> Settings -> Secrets and variables -> Actions**:
  - Secrets: `VERCEL_TOKEN`, `VERCEL_ORG_ID`, `VERCEL_PROJECT_ID`, `RENDER_DEPLOY_HOOK_URL`
  - Variables: `PRODUCTION_API_URL` (your Render URL, e.g. `https://senox-ott-backend.onrender.com`), `IMAGEKIT_URL_ENDPOINT`
- **Option B (Vercel Dashboard Git integration):**
  Import the GitHub repo in Vercel (root directory `.` uses root `vercel.json` + `frontend/build_web.sh`), and set `API_BASE_URL` and `IMAGEKIT_URL_ENDPOINT` in Vercel Environment Variables.

## 5. GitHub Actions Workflows
- `.github/workflows/ci-backend.yml`: Runs `mvn test`, packages JAR, and verifies Docker image build.
- `.github/workflows/ci-frontend.yml`: Runs `flutter analyze`, `flutter test`, and builds Web, Linux, Android APK, Windows, macOS, and iOS (unsigned).
- `.github/workflows/deploy-prod.yml`: On push to `main`, runs backend & frontend tests, deploys to Render + Vercel, and creates a versioned GitHub Release (`v1.1.<run_number>`).
