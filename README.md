# Distributed Meeting Room Booking

A Java application for managing meeting-room reservations through several distributed communication interfaces: REST, SOAP, Java RMI, and TCP sockets. Swing clients provide desktop interfaces, and MySQL stores rooms, users, and reservations.

## Features

- Browse meeting rooms and check availability for a time slot.
- Create, view, and cancel reservations.
- Access the system through REST, SOAP, or Java RMI clients.
- Receive booking notifications through a TCP connection.
- Use Swing interfaces for user and administrative workflows.

## Technology stack

Java 11 · Maven · Jersey / JAX-RS · JAX-WS · Java RMI · TCP sockets · Swing · MySQL

## Repository layout

The Maven application lives inside the nested `reservation-salles-distribue-main/` directory. Run build and startup commands from that directory.

```text
reservation-salles-distribue-main/
  pom.xml
  schema.sql
  api.http
  src/main/java/ma/ensias/salles/
    AllServersMain.java
    config/       # Service port configuration
    core/         # Application services
    dao/          # Data access
    db/           # JDBC connection configuration
    model/        # Application data models
    rmi/          # RMI interface and server
    socket/       # TCP clients and notifications
    ui/           # Swing interfaces
    ws/           # REST and SOAP services
```

## Run locally

### 1. Requirements

Install JDK 11 or later, Maven, and MySQL. Keep the services on your local machine for this demonstration.

```bash
git clone https://github.com/SalaheddineHaidarah/reservation-salles-distribue-main.git
cd reservation-salles-distribue-main/reservation-salles-distribue-main
```

### 2. Initialize the database

Open the MySQL client from the application directory:

```bash
mysql -u root -p
```

At the MySQL prompt:

```sql
SOURCE schema.sql;
```

The script creates `reservation_salles` and sample data. It drops and recreates the application's rooms, reservations, and users tables, so use a dedicated demonstration database.

Set the JDBC URL, user, and password in [`DBConnection.java`](reservation-salles-distribue-main/src/main/java/ma/ensias/salles/db/DBConnection.java) to match your local database. The current source uses a local MySQL connection with the `root` user and an empty password.

### 3. Build and start the services

```bash
mvn compile
mvn -q exec:java -Dexec.mainClass="ma.ensias.salles.AllServersMain"
```

`AllServersMain` starts the notification, RMI, and SOAP servers, followed by the REST server. Stop the application with **Ctrl+C**.

| Service | Local address or port |
| --- | --- |
| REST | `http://localhost:8081/api/` |
| SOAP WSDL | `http://localhost:8082/soap/reservation?wsdl` |
| RMI registry | `localhost:1099` |
| TCP notifications | `localhost:9100` |
| MySQL | `localhost:3306` |

### 4. Try the REST API

```bash
curl http://localhost:8081/api/salles
```

In Windows PowerShell, use `curl.exe` for this command. The repository also includes [`api.http`](reservation-salles-distribue-main/api.http), which contains example requests for rooms, availability, reservations, and users.

## Implementation

This project explores how one booking application can expose several communication protocols. It combines HTTP web services, Java remote calls, persistent relational data, and TCP event notifications in the same application.

## Documentation

- [Original project overview](reservation-salles-distribue-main/README.md)
- [HTTP API guide](reservation-salles-distribue-main/GUIDE_API_HTTP.md)
- [Testing guide](reservation-salles-distribue-main/TESTING_GUIDE.md)
- [Database schema and sample data](reservation-salles-distribue-main/schema.sql)

## Scope and next steps

This is a demonstration project. The current schema contains plaintext sample passwords and the JDBC connection settings are stored in source. Future improvements include password hashing, externalized configuration, stronger access controls, and automated integration tests. A recorded walkthrough of the booking and notification flow would make a useful addition to the documentation.
