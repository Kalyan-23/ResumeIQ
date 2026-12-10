# ResumeIQ — AI-Powered Resume Screening and Job Matching

ResumeIQ is a Java 21 / Spring Boot / MySQL application with a React TypeScript interface for explainable resume-to-job matching. Scores are estimates to support human review, never an automated hiring decision.

## What is implemented

- PDF and DOCX text extraction (PDFBox and Apache POI), file validation, skill extraction, synonym normalization, token preprocessing and cosine-based description similarity.
- Explainable score: skills 40%, description similarity 25%, experience 15%, education 10%, projects 10%.
- REST endpoints for registration, jobs, resume upload, analysis history and live dashboard values.
- Flyway-managed MySQL schema with sample roles, Docker Compose, API docs at `/swagger-ui/index.html`, and a responsive premium React UI.

## Run locally (Windows / IntelliJ / VS Code)

1. Install JDK 21, Maven 3.9+ and Node 20+; copy `.env.example` to `.env` and choose secure passwords.
2. Start MySQL: `docker compose up -d mysql`
3. Backend: `cd backend; mvn spring-boot:run`
4. Frontend: `cd frontend; npm install; npm run dev`
5. Visit `http://localhost:5173`. API is on `http://localhost:8080`; OpenAPI UI is on `http://localhost:8080/swagger-ui/index.html`.

Or start the API and database together with `docker compose up --build`.

## API overview

`POST /api/auth/register`, `POST /api/auth/login`, `GET|POST /api/jobs`, `POST /api/resumes` (multipart: `userId`, `file`), `POST /api/analysis`, `GET /api/dashboard`.

## Architecture and data methodology

```mermaid
flowchart LR
  UI[React TypeScript] --> API[Spring REST API]
  API --> Parse[PDFBox / POI parser]
  Parse --> NLP[Skill dictionary + normalizer + cosine similarity]
  NLP --> Score[Explainable scoring service]
  Score --> DB[(MySQL / Flyway)]
```

The skill matcher uses only job-relevant technical content. It never uses a candidate’s name or protected characteristics. The cosine component compares normalized token sets; current implementation is intentionally deterministic and local, so it makes no paid API calls.

## Honest limitations / next steps

**The API is currently locked down while authentication is unfinished.** Only public job listing is allowed; login, registration, uploads, analysis, and dashboard API calls will be denied. Do not deploy this application or upload personal information until authenticated sessions, ownership checks, CSRF handling, and tests are implemented. The dashboard currently displays sample fallback values when its API fails; they are not live statistics.

The supplied local host has Java 8 and no Maven, so the backend could not be compiled in this environment; the project targets Java 21 as specified. Before production, add authenticated JWT/session guards around every resume route, durable object storage, report-PDF generation, richer TF-IDF corpus statistics, and comprehensive JUnit/Testcontainers/Playwright coverage.
