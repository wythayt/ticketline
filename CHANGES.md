# Three‑Tier Refactor (ticketline.*)

- Java sources moved to `backend/java/ticketline/...`
- Packages rewritten from `at.ac.tuwien.sepr.groupphase.backend.*` → `ticketline.*` with layer mapping:
  endpoint→api, service(.impl)→application(.impl), entity→domain.model, repository→domain.repository,
  config→infrastructure.config, security→infrastructure.security, datagenerator→infrastructure.datagenerator,
  exceptionhandler→api.exceptionhandler, exception→infrastructure.exception.
- Maven:
  - `backend/pom.xml` points sources to `backend/java`, uses `<release>21`,
    and runs `git-commit-id-plugin` **only if** `.git` exists.
- Resources kept in `backend/src/main/resources`.

## Run locally with PostgreSQL
```
cd backend
SPRING_PROFILES_ACTIVE=compose mvn spring-boot:run    
   -Dspring-boot.run.jvmArguments="-Dspring.jpa.hibernate.ddl-auto=update"
```
Then subsequent runs:
```
SPRING_PROFILES_ACTIVE=compose mvn spring-boot:run
```


## Data Tier 

- Local (Docker Compose): `docker-compose.yml` defines a `db` (PostgreSQL 16) service.
  - Connection: `jdbc:postgresql://localhost:5432/sepr` (user `sepr`, password `composepass`)
- Kubernetes: `k8s/` contains:
  - `postgres-statefulset.yaml`, `postgres-service.yaml`, `postgres-configmap.yaml`, `postgres-secret.yaml`
  - `media-pvc.yaml` — a PersistentVolumeClaim mounted at `/media` in the backend deployment.

> Reminder: `/media` is a volume mount, not a separate pod. The application tier reads/writes media files there and stores only their paths (e.g., `/media/<file>`) in Postgres.

## How to run (Mac)

# start postgres
brew services start postgresql@16

# create db + user
createdb sepr
psql -d postgres -c "CREATE USER sepr WITH PASSWORD 'composepass';"
psql -d postgres -c "GRANT ALL PRIVILEGES ON DATABASE sepr TO sepr;"

# backend config (application-compose.yml)
spring:
datasource:
url: jdbc:postgresql://localhost:5432/sepr
username: sepr
password: composepass
driver-class-name: org.postgresql.Driver
jpa:
hibernate:
ddl-auto: update
properties:
hibernate:
dialect: org.hibernate.dialect.PostgreSQLDialect

# build backend
cd backend
mvn clean install -DskipTests

# run backend
SPRING_PROFILES_ACTIVE=compose mvn spring-boot:run

# install frontend
cd ../frontend
npm install

# run frontend
ng serve
