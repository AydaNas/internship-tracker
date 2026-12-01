# Internship Tracker

![CI/CD](https://github.com/AydaNas/internship-tracker/actions/workflows/ci.yml/badge.svg)

A small **Spring Boot REST API** to track internship applications (company, position, status, dates, notes), with a full **DevOps pipeline**: tests and Docker image build on every push, image published to the GitHub Container Registry, and **Kubernetes** manifests to deploy it.

I built it to replace the spreadsheet I use for my own internship search.

## ✨ Features

- CRUD for job applications, with input validation (Bean Validation)
- Status workflow `TO_APPLY → APPLIED → INTERVIEW → OFFER / REJECTED`; the applied date is recorded automatically
- Filter by status and get statistics per status
- Health, liveness and readiness endpoints (Spring Boot Actuator) for container orchestration
- Runs with zero setup on in-memory H2, or with PostgreSQL through Docker Compose / Kubernetes

## 🛠️ Tech stack

| Area | Tools |
|---|---|
| Back-end | Java 17, Spring Boot 3, Spring Data JPA, Bean Validation, Actuator |
| Database | PostgreSQL (H2 for local runs and tests) |
| Tests | JUnit 5, MockMvc (integration tests) |
| DevOps | Docker (multi-stage, non-root), Docker Compose, GitHub Actions, GitHub Container Registry |
| Cloud | Kubernetes (Deployments, Services, Secret, health probes) |

## 🏗️ Architecture

```
            ┌──────────────────────── Spring Boot API ────────────────────────┐
HTTP/JSON → │ Controller  →  Service (business rules)  →  Repository (JPA) │ → PostgreSQL
            └───────────────────────────────────────────────────────────────┘

git push → GitHub Actions: mvn verify (tests) → docker build → push to ghcr.io → kubectl apply
```

## 📡 API

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/applications?status=APPLIED` | List applications (optional status filter) |
| `GET` | `/api/applications/{id}` | Get one application |
| `POST` | `/api/applications` | Create an application |
| `PUT` | `/api/applications/{id}` | Update an application |
| `PATCH` | `/api/applications/{id}/status` | Change only the status |
| `DELETE` | `/api/applications/{id}` | Delete an application |
| `GET` | `/api/applications/stats` | Number of applications per status |
| `GET` | `/actuator/health` | Health check |

Example:

```bash
curl -X POST localhost:8080/api/applications \
  -H "Content-Type: application/json" \
  -d '{"company": "Thales", "position": "Java Full-Stack Intern", "location": "Lyon"}'

curl -X PATCH localhost:8080/api/applications/1/status \
  -H "Content-Type: application/json" -d '{"status": "APPLIED"}'

curl localhost:8080/api/applications/stats
# {"TO_APPLY":0,"APPLIED":1,"INTERVIEW":0,"OFFER":0,"REJECTED":0}
```

## 🚀 Running it

**With Docker Compose (API + PostgreSQL):**

```bash
docker compose up --build
```

**Locally with Maven (in-memory H2 database):**

```bash
mvn spring-boot:run
```

**Tests:**

```bash
mvn verify
```

**On Kubernetes (minikube or kind):**

```bash
kubectl apply -f k8s/
kubectl get pods
kubectl port-forward service/internship-tracker 8080:8080
```

## 🔁 CI/CD pipeline

On every push to `main`, GitHub Actions ([`ci.yml`](.github/workflows/ci.yml)):

1. Builds the project and runs the integration tests (`mvn verify`)
2. Builds the Docker image (multi-stage, runs as a non-root user)
3. Pushes it to `ghcr.io/aydanas/internship-tracker`, tagged with the commit SHA and `latest`

## 🗺️ Next steps

- [ ] Angular front end
- [ ] Flyway database migrations
- [ ] Terraform to provision a GKE cluster on Google Cloud
- [ ] OpenAPI / Swagger documentation

## 👩‍💻 Author

**Ayda Nassir**, M2 Cloud Computing & Data Infrastructures, Ensimag – Université Grenoble Alpes · [LinkedIn](https://www.linkedin.com/in/ayda-shafi/)
