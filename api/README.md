# Claims Workbench API

Spring Boot REST API for the ProtectYou Claims Workbench.

## Prerequisites

- Java 17 or later
- Maven 3.6.3 or later
- PostgreSQL

## Database setup

Run these from the `api` folder. They use port 5433; change it if your PostgreSQL uses another one.

```bash
createdb -h localhost -p 5433 -U postgres claims_workbench
```

```bash
psql -h localhost -p 5433 -U postgres -d claims_workbench -v ON_ERROR_STOP=1 -f ../db/create_table.sql
```

```bash
psql -h localhost -p 5433 -U postgres -d claims_workbench -v ON_ERROR_STOP=1 -f ../db/insert_sample_data.sql
```

The connection settings are in `src/main/resources/application.yml`. To override them without editing the file, set
any of these environment variables before starting the app:

| Variable | Default |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5433/claims_workbench` |
| `SPRING_DATASOURCE_USERNAME` | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | value in `application.yml` |

## Start

```bash
mvn spring-boot:run
```

The API runs on http://localhost:8080.

## Build

```bash
mvn clean package
```

This also runs the tests, and one of them needs the database to be running. To build without the tests:

```bash
mvn clean package -DskipTests
```

Run the built app with:

```bash
java -jar target/claims-workbench-0.0.1-SNAPSHOT.jar
```
