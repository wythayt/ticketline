## 1) Local Development Database (Docker)

We run PostgreSQL 16 inside a Docker container, not on your host system.

Start full stack:
```
docker compose up -d
```

Stop all containers:
```
docker compose down
```

Reset DB (remove volume + rerun db-init scripts):
```
docker compose down -v
```

Start only the database:
```
docker compose up -d db
```

### Verify Database Is Running
```
docker compose logs db  
docker compose exec db psql -U admin -d ticketline -c "\du"  
docker compose exec db psql -U admin -d ticketline -c "\l"  
docker compose exec db psql -U admin -d ticketline -c "\dt"
```

Inspect DB from terminal:
```
docker compose exec db psql -U admin -d ticketline
```

### DataGrip/IntelliJ db config:
(DataGrip -> + -> Data Source -> PostgreSQL)

Connection settings (from `docker-compose.yml`):
- Host: `localhost`
- Port: `5433` (host -> container `5432`)
- Database: `ticketline`
- User: `admin`
- Password: `password`
- Volume: `dbdata:/var/lib/postgresql/data`
- Init scripts: `db-init/*.sql` (run only on the first fresh volume)

### Where to add tables/insert data

All local development schema and test data are in:

db-init/02-schema.sql —> create/alter tables, constraints 
db-init/03-data.sql —> initial or demo data 

Whenever you change these files, you must reset the DB to rerun init scripts:

docker compose down -v  
docker compose up -d db

### How to run
frontend, backend, and database is fully containerised 
just run `docker compose up -d` and open https://localhost:4200 for the frontend 
and https://localhost:8080 for the backend API.
