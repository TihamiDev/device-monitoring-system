# Device Monitoring System

A backend application for registering network-connected devices,
checking their reachability, and storing monitoring history.

**Current stack:** Java 25, Spring Boot 4.2, PostgreSQL 17, Spring Data
JPA/Hibernate, Flyway, Maven Wrapper and Docker Compose.

This repository contains the Java reference implementation. It can be
used as the behavioural reference when migrating the backend to Python.

## 1. Why this project was created

Infrastructure teams need a central service to keep an inventory of
network devices and understand whether those devices are responding.

This project provides the backend foundation for that purpose. It allows
users and future dashboard clients to register devices, manage their
details, run reachability checks, and inspect historical results.

Supported device categories include servers, computers, printers,
routers, switches, CCTV, NVR, biometric devices and other network
equipment.

## 2. Current functionality

-   Register, list, retrieve, update and delete devices.
-   Store device name, IP address, type, location and monitoring
    settings.
-   Configure a monitoring interval for each device.
-   Run a manual ping check.
-   Store each check's timestamp, reachability, response time and error
    message.
-   Retrieve the latest 50 monitoring records for a device, newest
    first.
-   Run scheduled checks for devices with monitoring enabled.

**Known issue:** The scheduler has previously been observed selecting
devices more frequently than their configured intervals. This was
deferred for later investigation. Do not assume the current scheduler
timing is correct or reproduce that behaviour as a requirement.

## 3. Technology stack

  Area                Technology
  ------------------- --------------------------------
  Language            Java 25
  Backend             Spring Boot 4.2
  Build               Maven Wrapper
  Database            PostgreSQL 17
  Persistence         Spring Data JPA / Hibernate
  Schema migrations   Flyway
  Local database      Docker Compose
  API testing         Postman or another HTTP client

## 4. Repository structure

``` text
device-monitoring-system/
├── .mvn/wrapper/
├── src/
│   ├── main/
│   │   ├── java/com/iskcon/monitor/
│   │   │   ├── common/exception/
│   │   │   ├── device/
│   │   │   └── monitoring/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │           ├── V1__create_devices.sql
│   │           ├── V2__add_device_check_interval.sql
│   │           └── V3__create_device_checks.sql
│   └── test/
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
└── pom.xml
```

The code is separated into device management, monitoring and common
exception handling. Some device classes currently sit under
`device/entity/` subpackages; preserve their actual Java package
declarations when working with the code.

## 5. Prerequisites

Install:

1.  Git
2.  JDK 25
3.  Docker Desktop
4.  Postman (optional)
5.  PowerShell (the commands in this guide are for Windows)

Verify Java:

``` powershell
java -version
```

The repository includes Maven Wrapper, so a separate Maven installation
is not required. Verify it from the project directory:

``` powershell
.\mvnw.cmd -version
```

## 6. Clone the repository

Open PowerShell:

``` powershell
git clone https://github.com/TihamiDev/device-monitoring-system.git
cd device-monitoring-system
```

If the repository is private, authenticate with GitHub when prompted.

## 7. Start PostgreSQL

1.  Open Docker Desktop.
2.  Wait until the Docker engine is running.
3.  In PowerShell, from the project root (where `docker-compose.yml` is
    located), run:

``` powershell
docker compose up -d
```

Check the container:

``` powershell
docker compose ps
docker ps
```

The Compose configuration uses PostgreSQL 17, database
`infrastructure_monitor`, username `monitor_user`, host port `5433`
mapped to container port `5432`, and a named volume called
`monitor_data`.

The port is bound to `127.0.0.1`, so the database is intended for local
access from the host machine.

### Database configuration

The intended local Spring datasource defaults are:

``` yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5433/infrastructure_monitor}
    username: ${DB_USERNAME:monitor_user}
    password: ${DB_PASSWORD:dev_monitor_password}
    driver-class-name: org.postgresql.Driver
```

Docker Compose uses matching development defaults. They are for local
development only, not production. For another environment, set `DB_URL`,
`DB_USERNAME` and `DB_PASSWORD` in the process environment.

If the checked-out `application.yml` still contains literal connection
values, update it to the environment-variable form above before relying
on those variables.

**Data safety:** Do not run `docker compose down -v` unless you
intentionally want to delete the named database volume and its data.

## 8. Run the Java backend

Keep Docker Desktop and PostgreSQL running. In a PowerShell terminal at
the project root:

``` powershell
$env:JAVA_TOOL_OPTIONS="-Duser.timezone=Asia/Kolkata"
.\mvnw.cmd spring-boot:run
```

The application should listen at:

``` text
http://localhost:8081
```

Keep this terminal open while using the APIs. Stop the application with
`Ctrl+C`.

During startup, check the logs for a successful database connection,
Flyway validation/migration, Hibernate initialization and Spring Boot
startup.

### Database migrations

Flyway migration files are under:

``` text
src/main/resources/db/migration/
```

  Migration   Purpose
  ----------- ----------------------------------------------
  V1          Creates the `devices` table
  V2          Adds `check_interval_seconds` to `devices`
  V3          Creates `device_checks` and its lookup index

Flyway applies pending migrations at application startup. Do not
manually recreate tables that Flyway has already created.

## 9. Test the APIs

Base URL:

``` text
http://localhost:8081
```

### Device management endpoints

  Method   Endpoint              Purpose
  -------- --------------------- ---------------------
  POST     `/api/devices`        Register a device
  GET      `/api/devices`        List devices
  GET      `/api/devices/{id}`   Retrieve one device
  PUT      `/api/devices/{id}`   Update a device
  DELETE   `/api/devices/{id}`   Delete a device

Example registration request:

**POST** `http://localhost:8081/api/devices`

Select **Body → raw → JSON** in Postman:

``` json
{
  "name": "Test Printer",
  "ipAddress": "192.168.1.100",
  "deviceType": "PRINTER",
  "location": "Office",
  "monitoringEnabled": true,
  "checkIntervalSeconds": 300
}
```

Use an IP address suitable for the test network. Take the device ID from
the response and use it in the following requests.

### Monitoring endpoints

  ----------------------------------------------------------------------------------------------
  Method                  Endpoint                                       Purpose
  ----------------------- ---------------------------------------------- -----------------------
  POST                    `/api/monitoring/devices/{deviceId}/check`     Run a manual check

  GET                     `/api/monitoring/devices/{deviceId}/history`   Retrieve latest 50
                                                                         checks
  ----------------------------------------------------------------------------------------------

Example manual check:

``` text
POST http://localhost:8081/api/monitoring/devices/4/check
```

Example history request:

``` text
GET http://localhost:8081/api/monitoring/devices/4/history
```

Replace `4` with an actual device ID.

The history endpoint returns up to 50 records, newest first. Each record
contains `checkId`, `deviceId`, `checkedAt`, `reachable`,
`responseTimeMs` and `errorMessage`.

An existing device with no check records should return an empty JSON
array. A nonexistent device ID should produce the application's
not-found error response.

## 10. Run tests

Run the automated tests from the project root:

``` powershell
.\mvnw.cmd test
```

Compile without running tests:

``` powershell
.\mvnw.cmd compile
```

Tests are located under `src/test/java`. Check test configuration before
running tests against any database containing important data.

## 11. Stop and restart the local environment

Stop the Java application with `Ctrl+C`.

Stop PostgreSQL but retain its data:

``` powershell
docker compose stop
```

Start it again:

``` powershell
docker compose start
```

Remove the stopped container and network while retaining the named
volume:

``` powershell
docker compose down
```

Do not add `-v` unless you intentionally want to delete the database
volume.

## 12. Troubleshooting

### Docker is not running

Start Docker Desktop, wait for the engine to become ready, then run:

``` powershell
docker compose up -d
```

### Port 5433 is already in use

Find the process or container using port `5433`. Stop the conflict or
change the Compose host port and the JDBC URL together.

### Spring Boot cannot connect to PostgreSQL

Check:

``` powershell
docker compose ps
docker logs iskcon-monitor-db
```

Confirm PostgreSQL is healthy and the database name, username, password
and port match the application configuration.

### Flyway or Hibernate reports a schema mismatch

Do not delete the database or edit Flyway history as a first response.
Inspect the migration files, current database schema and application
logs. `ddl-auto: validate` checks entity/schema compatibility; it does
not create missing tables.

### Ping fails

Check that the target IP is reachable from the machine running the
backend. Firewalls, network isolation, VPNs, ICMP restrictions and
operating-system differences can affect ping. A failed ping does not
always prove that the device or its application service is down.

## 13. Python migration plan

The Java application should be treated as the reference for existing API
behaviour and business rules.

Suggested Python stack:

  Java component                Python equivalent
  ----------------------------- -----------------------------------------------
  Spring Boot                   FastAPI
  Spring Data JPA / Hibernate   SQLAlchemy 2.x
  Java DTOs and validation      Pydantic
  Flyway                        Alembic, if Python will own future migrations
  Maven                         pip / Poetry
  Scheduled method              APScheduler or a separate worker

Migrate in this order:

1.  Connect Python to the existing PostgreSQL database and read existing
    device records.
2.  Recreate the device model and CRUD endpoints.
3.  Recreate manual ping checks.
4.  Recreate monitoring history and verify ordering and response fields.
5.  Implement scheduled monitoring and verify per-device intervals.
6.  Match validation, error responses and API contracts.
7.  Add automated tests and compare Python behaviour with Java.
8.  Prepare deployment and rollback before switching traffic.

Do not recreate the production database from scratch. Preserve existing
data and constraints. Do not run Java and Python schedulers
simultaneously against the same devices, as this can create duplicate
checks.

Investigate and correct the known scheduler interval/timestamp issue
rather than copying the observed faulty behaviour.

## 14. Migration acceptance checklist

-   [ ] Python connects to the existing PostgreSQL database.
-   [ ] Existing device records remain intact.
-   [ ] All device CRUD endpoints work.
-   [ ] Duplicate IP and invalid input handling are covered.
-   [ ] Manual checks save monitoring records.
-   [ ] History returns the latest 50 records, newest first.
-   [ ] Reachable and unreachable devices are tested.
-   [ ] Scheduler intervals and time-zone behaviour are correct.
-   [ ] Java and Python schedulers are not active simultaneously.
-   [ ] Automated regression tests pass.
-   [ ] API documentation and deployment/rollback instructions are
    provided.

## 15. Development and security notes

-   Keep production database credentials out of committed configuration.
-   Do not commit `.env` files or secrets.
-   Do not delete Docker volumes casually; they contain database data.
-   Keep API routes and JSON response fields compatible unless a change
    is approved.
-   Verify behaviour with tests and the running application; compilation
    alone does not prove correctness.

------------------------------------------------------------------------

**Repository:** https://github.com/TihamiDev/device-monitoring-system

**Core objective:** Preserve application behaviour, data integrity,
business rules and API contracts while migrating the backend from Java
to Python.
