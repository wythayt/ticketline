# Local PostgreSQL and Docker

The `postgres` Spring profile uses PostgreSQL and Flyway migrations. The default
profile still supports H2. Existing master application features and CSV test data
are retained. PostgreSQL starts with the master seed accounts, 1,000 CSV users, 200 events,
800 performances, and the usual application data generators. It does not import
an existing H2 database.

Keep the following values in the ignored root `.env`:

```dotenv
SPRING_PROFILES_ACTIVE=postgres
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/ticketline
SPRING_DATASOURCE_USERNAME=replace_with_local_database_user
SPRING_DATASOURCE_PASSWORD=replace_with_local_database_password
JWT_SECRET=replace_with_signing_secret
MAIL_USERNAME=replace_with_mail_user
MAIL_PASSWORD=replace_with_mail_password
STRIPE_SECRET_KEY=replace_with_stripe_test_secret
```

## Entire stack in Docker

Start Docker Desktop, then run from the repository root:

```sh
docker compose up --build
```

Open http://localhost:4200. The API is available at http://localhost:8080 and
PostgreSQL at localhost:5433. Stop manually started frontend/backend processes
first, or set `FRONTEND_PORT`, `BACKEND_PORT`, and `MANAGEMENT_PORT` in `.env` to
unused ports. `POSTGRES_PORT` changes the host database port.

Compose reads `.env` automatically and overrides the backend database URL with
the internal `db` hostname. The Docker frontend proxy uses `backend:8080`; the
normal `npm start` proxy remains configured for localhost.

The first startup downloads dependencies, applies migrations, and generates test
data. `FAKE_DATA_ENABLED=false` disables the optional fake event/news/merch
loaders and the seatmap/purchase generator, while retaining the migration seed
rows. Persistent database, Maven, and npm data use named volumes. Backend
storage and test data remain in the mounted `backend` directory.

```sh
docker compose logs -f backend
docker compose down
```

`down` preserves the database volume. Database credentials must match those used
to initialize an existing volume; changing `.env` does not alter an existing
PostgreSQL role's password.

## PostgreSQL in Docker, applications on the host

```sh
docker compose up -d db
set -a
source .env
set +a
cd backend
mvn spring-boot:run
```

In another terminal, run `npm start` from `frontend`. The host backend URL must
use localhost and the published database port, not the container hostname.

Flyway validates existing migration checksums and Hibernate validates the schema.
The migrations target a fresh database or one already managed by these same
migrations. Do not point this local setup at an unrelated deployment database.

## Validation performed

The three services were built and started with isolated credentials and ports.
Flyway migrations V1–V5 applied successfully, including the 1,000/200/800 CSV
seed rows. Through the frontend proxy, registration returned 201, login returned
200 with a JWT, and authenticated account access plus event, performance, and
location searches returned 200. The existing five `AuthIntegrationTest` tests
also passed using H2, confirming that the default database path remains usable.
