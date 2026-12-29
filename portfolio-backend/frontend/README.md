# Portfolio frontend

React, TypeScript, and Vite frontend for the Spring Boot portfolio API. The public site includes a responsive studio layout, skills, experience and education, a project carousel, published résumé and contact links, and a contact form. The administrator workspace is available at `/admin`.

## Run locally

Requires Java 17, Node 22.12+ (or Node 24), and SQL Server with the existing `portfolio_db` database.

In a PowerShell terminal at the repository root, start the API:

```powershell
.\mvnw.cmd -pl backend spring-boot:run
```

The backend listens on `http://localhost:8080`. Its datasource is configured in `backend/src/main/resources/application.properties`; environment variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` override those settings. Use your own `JWT_SECRET` when deploying.

To enable the AI configuration, set `OPENAI_API_KEY` and `SPRING_PROFILES_ACTIVE=ai` in the backend environment and start Qdrant on port 6334. Default startup uses SQL Server with AI disabled.

In another terminal:

```powershell
cd frontend
npm.cmd ci
# First-time configuration only; preserve an existing .env.local:
if (!(Test-Path .env.local)) { Copy-Item .env.example .env.local }
npm.cmd run dev
```

Open **http://127.0.0.1:5173/** for the portfolio or **http://127.0.0.1:5173/admin** for sign-in.

The frontend reads `GET /api/public/portfolio` by default. Set `VITE_API_BASE_URL` in `.env.local` to use another API origin. The API must allow that frontend origin using `PORTFOLIO_FRONTEND_ORIGINS`. Localhost and 127.0.0.1 on ports 5173 and 4173 are allowed by default.

If the API is offline, the page displays an error and Retry button. Unpublished records are never substituted with sample content. Explicitly setting `VITE_PORTFOLIO_SOURCE=local` uses `src/data/publicPortfolio.ts`, which contains an empty portfolio until you edit it.

## Manage and publish content

Sign in at `/admin` with an existing ADMIN account to manage profile details, files, projects, skills, experience, education, contact settings, achievements, blog posts, and testimonials, and read the private inbox. Registration creates a USER account; a trusted database administrator must promote an owner account to ADMIN before it can use management APIs. Sign in again after changing its role.

Saving a record does not automatically publish it. Use `backend/publication.local.properties` to select the owner and the records visitors may see. The example is `backend/publication.example.properties`. Maven runs Spring Boot from the backend directory; when running a JAR, launch it from that directory so the same publication file is loaded.

- Profile publication includes name, title, bio, and location. The street address remains private.
- Choose project IDs and project image IDs separately. A featured flag alone does not publish a project.
- Choose profile photo and résumé file IDs independently.
- Choose contact fields independently: `EMAIL`, `LINKEDIN`, `GITHUB`, `SOCIAL`.
- Skill and experience image publication requires the approved image's SHA-256 digest because these files can be replaced at the same ID.
- Restart Spring Boot after changing the publication settings.

For the contact form, first save contact settings in the administrator workspace. Set `VITE_CONTACT_OWNER_ID` to the `ownerId` returned by `GET /api/contact`. Restart Vite or rebuild after changing frontend environment values. An unset owner ID keeps the form disabled; published contact links remain usable.

The form sends `{senderName, senderEmail, message}` to `POST /api/contact/{ownerId}/messages`. It clears the draft only after HTTP 201, prevents duplicate submissions while sending, and preserves text when delivery fails. Messages appear in the authenticated owner's inbox.

## Build and verify

From `frontend/`:

```powershell
npm.cmd run build
npm.cmd run preview
```

The production output is **`frontend/dist/`**. Preview it at **http://127.0.0.1:4173/**. Keep the API running for database content and administrator actions. Frontend environment values are embedded at build time. Configure a production static host to serve `index.html` for `/admin`, `/login`, and `/register`.

From the repository root, `.\mvnw.cmd -pl backend clean package` writes `backend/target/portfolio-backend-0.0.1-SNAPSHOT.jar`.

The existing artwork is bundled under `public/assets/avatar/`; see `artwork-prompts.md` for its references. Files placed under `public/` are available to visitors.
