# Study & Knowledge Manager — Dual SQL + NoSQL Cloud Application

**Vistula University — Team Project IT (Semester Project)**  
**Team Members:** Kamal Abbasli (`73740`) & Abdulhakim (`74025`)  
**Topic:** A06 — Document Databases and SQL vs NoSQL  

- **Live Deployed App (Render):** https://study-knowledge-manager-73740-74025.onrender.com  
- **GitHub Repository:** https://github.com/Kamal-Abbasli-73740/study-knowledge-manager-73740-74025  
- **Presentation Repository:** https://github.com/Kamal-Abbasli-73740/presentation-sql-vs-nosql  
- **120-Minute Video Presentation:** https://youtu.be/tv2Z9mcc9N4  

> *Note: Hosted on Render's free tier; if the service sleeps after inactivity, the first request typically takes ~50–60 seconds to wake up.*

---

## 1. Architecture Overview (Polyglot Persistence)

This application combines **PostgreSQL (Supabase)** for structured relational data with **MongoDB Atlas** for flexible JSON-style documents inside a single **Java 21 + Spring Boot 4.2.0** backend.

```mermaid
flowchart LR
    UI["Web UI (HTML / CSS / JS)"] --> API["Spring Boot 4.2.0 REST API<br/>(Docker on Render)"]
    API --> SQL[("PostgreSQL 17<br/>(Supabase Cloud)<br/>Structured Study Notes")]
    API --> NOSQL[("MongoDB Atlas<br/>(NoSQL Cloud)<br/>Flexible Knowledge Docs")]
```

### Why Two Databases?
- **PostgreSQL (`study_notes` table):** Enforces strict columns, categories (`JAVA`, `DATABASES`, `ALGORITHMS`, `GENERAL`), priorities (`LOW`, `MEDIUM`, `HIGH`), and workflow statuses (`ACTIVE`, `PINNED`, `ARCHIVED`).
- **MongoDB Atlas (`study_docs` collection):** Stores schema-flexible knowledge documents containing variable-length `tags` arrays and `references` URL lists without rigid table migrations.

---

## 2. Live Deployment & UI Screenshots

### Dual SQL + NoSQL Dashboard
![Live Application UI](doc/app-live.png)

### Render Cloud Docker Deployment
![Render Live Deployment](doc/render-live.png)

---

## 3. REST API Endpoints

| Method | Endpoint | Database | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/stats` | Both | Returns summary counts (`sqlTotal`, `pinnedCount`, `activeCount`, `archivedCount`, `nosqlTotal`) |
| `GET` | `/api/sql/notes` | PostgreSQL | List study notes (supports `?search=`, `?category=`, `?status=`) |
| `POST` | `/api/sql/notes` | PostgreSQL | Create a new structured study note (with Jakarta Validation) |
| `PUT` | `/api/sql/notes/{id}` | PostgreSQL | Update an existing SQL study note |
| `PATCH` | `/api/sql/notes/{id}/status` | PostgreSQL | Toggle note status (`ACTIVE`, `PINNED`, `ARCHIVED`) |
| `DELETE` | `/api/sql/notes/{id}` | PostgreSQL | Delete a SQL study note |
| `GET` | `/api/nosql/notes` | MongoDB | List knowledge documents (supports `?search=`, `?tag=`) |
| `POST` | `/api/nosql/notes` | MongoDB | Create a new flexible knowledge document with tags & URLs |
| `PUT` | `/api/nosql/notes/{id}` | MongoDB | Update an existing MongoDB document |
| `DELETE` | `/api/nosql/notes/{id}` | MongoDB | Delete a MongoDB document |

---

## 4. Environment Variables & Local Setup

Database credentials are never committed to GitHub (see `src/main/resources/application-example.properties`). Configure these environment variables locally or in Render:

```properties
SUPABASE_URL=jdbc:postgresql://<your-supabase-host>:5432/postgres
SUPABASE_USER=<your-supabase-user>
SUPABASE_PASSWORD=<your-supabase-password>
MONGO_URI=mongodb+srv://<user>:<password>@<cluster>.mongodb.net/study_manager_nosql?retryWrites=true&w=majority
APP_TEAM=Kamal Abbasli (73740) & Abdulhakim (74025)
```

### Run & Test Locally
```bash
# Run automated JUnit 5 + MockMvc tests (uses in-memory H2 + mocked MongoDB)
mvn test

# Build and start the Spring Boot application
mvn spring-boot:run
```

---

## 5. Team Collaboration & Contributions
- **Kamal Abbasli (`73740`):** Repository architecture, PostgreSQL JPA entity/repository/REST controller (`StudyNote`, `StudySqlController`), global exception handling (`GlobalExceptionHandler`), multi-stage `Dockerfile`, Render cloud deployment, and documentation.
- **Abdulhakim (`74025`):** MongoDB document model/repository/REST controller (`StudyDoc`, `StudyNoSqlController`), analytics summary endpoint (`StatsController`), interactive dual-panel frontend (`index.html`), automated JUnit 5 / MockMvc tests (`StudyManagerApplicationTests`), and Git feature-branch Pull Request integration.
