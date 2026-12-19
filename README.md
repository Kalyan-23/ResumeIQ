<p align="center">
  <a href="#score-lab"><img width="100%" src=".github/readme/cover.svg" alt="ResumeIQ · Calculate a score"></a>
</p>

<p align="center">
  <a href="#score-lab">Score lab</a> &nbsp; · &nbsp; <a href="#guest-access">Guest access</a> &nbsp; · &nbsp; <a href="#run-locally">Run locally</a> &nbsp; · &nbsp; <a href="backend/src/main/java/com/resumeiq/service/ResumeService.java">Scoring code</a>
</p>

**ResumeIQ** compares the text in a PDF or DOCX with a job description. The Spring Boot service returns matched skills, missing terms and a component breakdown to a React interface. Use fictional documents to explore the scoring rules. A score cannot establish a person’s suitability for a job.

## Score lab

A synthetic test document has the following component scores. Which change has a larger effect, raising skill coverage by 10 points or raising text similarity by 10 points?

| Component | Weight | Example score |
| --- | ---: | ---: |
| Skill coverage | 40% | 75 |
| Description similarity | 25% | 60 |
| Experience | 15% | 100 |
| Education | 10% | 100 |
| Projects | 10% | 80 |

<details>
<summary><strong>Reveal the total and compare both changes</strong></summary>

**78.0 out of 100** comes from adding 30 + 15 + 15 + 10 + 8. Ten more points of skill coverage would make the total **82.0**. Ten more points of description similarity would make it **80.5**, with everything else fixed.

These are illustrative inputs to the [weighted calculation](backend/src/main/java/com/resumeiq/service/ResumeService.java). The result is a text-matching heuristic, not a probability.

</details>

<details>
<summary><strong>What does the matcher actually see?</strong></summary>

[TextAnalyzer](backend/src/main/java/com/resumeiq/nlp/TextAnalyzer.java) uses a dictionary to find skill names. A separate step normalises terms like `js` to `javascript` before calculating cosine similarity over term-frequency vectors. Repetition can affect similarity, so keyword stuffing is still a limitation; skills are matched using token boundaries.

The project component awards 80 points when the text contains “project”. A heading alone can trigger it. Read the underlying document and check the evidence behind the score.

</details>

## Guest access

[The current access rules](backend/src/main/java/com/resumeiq/config/SecurityConfig.java) allow these two guest analysis requests without authentication. Use them locally with synthetic data.

| Request | Purpose |
| --- | --- |
| `GET /api/jobs` | List active roles from [the seeded schema](backend/src/main/resources/db/migration/V1__initial_schema.sql) |
| `POST /api/guest-analysis` | Submit multipart fields `file` and `jobId`. The guest method calculates a result without saving a résumé record. |

The [controller](backend/src/main/java/com/resumeiq/controller/ApiController.java) also supports candidate registration and sign-in, private résumé upload and history, and recruiter-only job management and aggregate dashboard access. Keep the prototype local and use fictional documents until the complete authentication and storage workflow has been integration tested.

## Run locally

Use Docker Compose and a current Node.js LTS release. Copy [.env.example](.env.example) to `.env` in a fresh clone and set local database credentials before starting Compose.

```sh
git clone https://github.com/Kalyan-23/ResumeIQ.git
cd ResumeIQ
```

After configuring `.env`, start MySQL and the Java 21 API from the root.

```sh
docker compose up --build
```

In a second terminal at the repository root, start the frontend.

```sh
cd frontend
npm ci
npm run dev
```

Open `http://localhost:5173`. Confirm `http://localhost:8080/api/jobs` returns roles. Choose a role and a small, text-based test PDF or DOCX under 5 MB. Image-only scans may contain no extractable text.

<details>
<summary><strong>Run the backend with Maven or an IDE instead</strong></summary>

Install JDK 21 and Maven 3.9+. Run `docker compose up -d mysql` from the root. Supply the matching database settings as process environment variables in your IDE or shell, then start the backend.

```sh
cd backend
mvn spring-boot:run
```

[Application settings](backend/src/main/resources/application.yml) · [Docker Compose](docker-compose.yml) · [React client](frontend/src/App.tsx)

PDFBox reads PDFs, Apache POI reads DOCX files and Flyway manages the MySQL schema. The matching logic runs locally without a paid model API.

</details>

## Candidate accounts and private history

Guest analysis remains available without registration. Candidates can register,
sign in, upload a resume, and review saved analysis reports from **Saved analyses**.
The API issues an opaque bearer token with a one-hour expiry; the frontend retains
it only in memory. Signing out revokes the token, and reloading requires sign-in.
Resume upload and history are bound to the authenticated candidate; a caller
cannot supply another user's ID. Both guest and saved reports use the same scorer.

Public registration always creates a candidate. Recruiter authorization is for
trusted accounts provisioned by the database administrator; only recruiters can
manage jobs or access the existing aggregate dashboard. Use HTTPS outside local
development. The token store is in-process and intentionally suitable for a
single-instance demonstration, not distributed or production authentication.
