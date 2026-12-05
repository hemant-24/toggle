\# Toggle



A feature flag and progressive rollout platform: targeting rules, percentage rollouts

with consistent hashing, and real-time flag updates.



\## Tech stack

\- Java 21, Spring Boot

\- PostgreSQL (Flyway migrations)

\- Docker Compose



\## Run locally

```bash

docker compose up -d          # starts Postgres on localhost:5433

cd server \&\& ./mvnw spring-boot:run

```



Health check: http://localhost:8080/actuator/health

