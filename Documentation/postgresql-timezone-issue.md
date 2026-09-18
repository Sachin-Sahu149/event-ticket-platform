# PostgreSQL Timezone Startup Failure — `Asia/Calcutta`

## Issue Summary

The Spring Boot application initially failed during startup with:

```text
FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"
```

The failure occurred while **Flyway/Hikari was opening the PostgreSQL connection**, before Flyway could execute migrations.

The relevant startup chain was:

```text
Spring Boot
    ↓
Flyway
    ↓
HikariCP
    ↓
PostgreSQL JDBC Driver
    ↓
PostgreSQL
    ↓
FATAL: invalid value for parameter "TimeZone": "Asia/Calcutta"
```

## Root Cause

The Java runtime was using the legacy timezone identifier:

```text
Asia/Calcutta
```

The PostgreSQL connection was receiving that timezone during JDBC connection initialization.

Although:

```powershell
echo $env:TZ
```

returned nothing, the JVM/system timezone was still resolving to the legacy identifier.

Changing only Hibernate properties was insufficient because the failure happened **before Hibernate initialization**, when Flyway was attempting to establish the database connection.

## Exact Solution

Configure the JVM default timezone explicitly at runtime.

### IntelliJ IDEA

Open:

```text
Run
→ Edit Configurations...
→ Select the Spring Boot application
→ VM options
```

Add:

```text
-Duser.timezone=UTC
```

Save:

```text
Apply
→ OK
```

Then completely stop and restart the Spring Boot application.

### Why `-Duser.timezone=UTC` is the preferred solution

The JVM timezone is controlled at the runtime level instead of being hard-coded into application logic.

Therefore the same approach can be applied to:

```text
Local IntelliJ
Docker
CI/CD
Kubernetes
Cloud deployment
```

This prevents the application from depending on the host machine's legacy timezone identifier.

## Recommended `application.properties`

Use:

```properties
spring.application.name=event-ticket-platform
server.port=8080

# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/event_platform
spring.datasource.username=postgres
spring.datasource.password=postgres
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true
spring.jpa.open-in-view=false
spring.jpa.properties.hibernate.jdbc.time_zone=UTC

# Flyway
spring.flyway.enabled=true
```

Do **not** add a workaround such as:

```text
?options=-c%20TimeZone=UTC
```

to the JDBC URL unless there is a separate, deliberate reason to configure the PostgreSQL session timezone that way.

## Deployment-Safe Configuration

The IntelliJ VM option is only for local execution.

For Docker:

```yaml
environment:
  TZ: UTC
  JAVA_TOOL_OPTIONS: "-Duser.timezone=UTC"
```

For Kubernetes:

```yaml
env:
  - name: TZ
    value: UTC
  - name: JAVA_TOOL_OPTIONS
    value: "-Duser.timezone=UTC"
```

`JAVA_TOOL_OPTIONS` is useful because the JVM reads it automatically when the Java process starts.

## Recommended Timezone Policy for This Project

Use UTC internally across the backend:

```text
Java/JVM       → UTC
PostgreSQL     → UTC
Hibernate      → UTC
Kafka events   → UTC
Redis          → UTC
Audit logs     → UTC
Payment times  → UTC
Booking times  → UTC
Ticket times   → UTC
```

Convert timestamps to the user's local timezone only at the presentation/API boundary.

For example:

```text
Database:
2026-08-30T10:03:02Z

India display:
2026-08-30 15:33:02 IST
```

## Optional Verification

Temporarily print the JVM timezone:

```java
public static void main(String[] args) {
    System.out.println(
        "JVM timezone = " +
        java.util.TimeZone.getDefault().getID()
    );

    SpringApplication.run(
        EventTicketPlatformApplication.class,
        args
    );
}
```

Expected:

```text
JVM timezone = UTC
```

After verification, remove the debug print.

## Final Successful Startup

After applying the fix, the application successfully reached:

```text
Hibernate ORM core version 7.4.5.Final
```

and:

```text
Database JDBC URL [jdbc:postgresql://localhost:5432/event_platform]
Database driver: PostgreSQL JDBC Driver
Database dialect: PostgreSQLDialect
Database version: 17.11
Default catalog/schema: event_platform/public
Isolation level: READ_COMMITTED
```

Then:

```text
Initialized JPA EntityManagerFactory
```

and finally:

```text
Tomcat started on port 8080 (http)
Started EventTicketPlatformApplication
```

This confirms that:

```text
Application
    ↓
Flyway
    ↓
HikariCP
    ↓
JDBC
    ↓
PostgreSQL
```

is now functioning correctly.

## Secondary Startup Warning

The following message is separate from the timezone issue:

```text
Using generated security password: ...
```

This means Spring Security is currently using its default development security configuration.

For this project, replace it in the next phase with:

```text
Custom UserDetailsService
JWT authentication
Refresh tokens
Role-based authorization
```

Do not use the generated development password in production.

## Final Rule

For this project:

```text
Do not fix the timezone by hard-coding Asia/Calcutta.
Do not rely on the Windows machine timezone.
Do not put timezone hacks into every repository/service.
Do not use a special JDBC URL workaround as the primary solution.

Use:

-Duser.timezone=UTC
```

at runtime and keep the backend's internal time handling in UTC.
