
# 🧩 Task Manager – Spring Boot Starter (Full Project)

This repository contains a production-ready Spring Boot application for managing **Projects** and **Tasks**, featuring:

- ✅ AWS Cognito authentication  
- ✅ Role-Based Access Control (RBAC)  
- ✅ Pagination  
- ✅ Logging & error handling  
- ✅ Unit + integration test suite

---

## ⚙️ Requirements

- Java 17+
- Maven 3.8+
- Docker (optional)
- AWS Cognito User Pool (optional for real authentication)

---

## 🚀 Quickstart (Local with H2 In-Memory)

1. **Build the project:**
   ```bash
   mvn -B clean package
   ```

2. **Run the application:**
   ```bash
   java -jar target/task-manager-0.0.1-SNAPSHOT.jar
   ```

- The app starts on `http://localhost:8080` using an in-memory H2 database.

---

## 🧪 Development Without Cognito / JWT

Use the `local-noauth` profile to bypass Cognito during local development:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local-noauth
```

- This sets `app.security.disabled=true`, making all endpoints publicly accessible.
- ⚠️ Remember to switch back to the default profile before committing or deploying.

---

## 🐘 Run with PostgreSQL (via Docker Compose)

```bash
docker compose up -d
mvn -Dspring-boot.run.jvmArguments="\
  -Dspring.datasource.url=jdbc:postgresql://localhost:5432/taskdb \
  -Dspring.datasource.username=task \
  -Dspring.datasource.password=task" spring-boot:run
```

---

## 🌍 Environment Variables

| Variable               | Description                     |
|------------------------|---------------------------------|
| `AWS_REGION`           | AWS region for Cognito          |
| `COGNITO_POOL_ID`      | Cognito User Pool ID            |
| `SPRING_DATASOURCE_URL`| JDBC URL for database           |
| `SPRING_DATASOURCE_USERNAME` | DB username              |
| `SPRING_DATASOURCE_PASSWORD` | DB password              |

---

## 🧪 Testing

- **Unit tests:**  
  ```bash
  mvn test
  ```

- **Integration tests (includes security):**  
  ```bash
  mvn verify
  ```

---

## 📡 REST API Endpoints

### 🔧 Projects
- `POST /api/v1/projects`
- `GET /api/v1/projects`
- `GET /api/v1/projects/{id}`
- `PUT /api/v1/projects/{id}`
- `DELETE /api/v1/projects/{id}`

### 📋 Tasks (within a project)
- `POST /api/v1/projects/{projectId}/tasks`
- `GET /api/v1/projects/{projectId}/tasks`
- `GET /api/v1/projects/{projectId}/tasks/{taskId}`
- `PUT /api/v1/projects/{projectId}/tasks/{taskId}`
- `DELETE /api/v1/projects/{projectId}/tasks/{taskId}`

---

## 📈 Scaling for 10k Requests/Day

See the [@handle10K.txt](#) for architecture details:

- Stateless Spring Boot services
- JWT-based authentication via AWS Cognito
- Horizontal scaling with ECS/Fargate
- PostgreSQL via RDS with connection pooling
- Redis caching via ElastiCache
- Observability with CloudWatch/X-Ray
- CI/CD pipeline with GitHub Actions

---

## 🔁 Continuous Integration

GitHub Actions workflow:  
`.github/workflows/ci.yml`  
Runs build + tests on every push.

---