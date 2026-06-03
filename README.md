# Bazaar Hijau Backend

Java Spring Boot backend generated to match the Bazaar Hijau React frontend.

## Requirements

- Java 17+
- Maven
- MySQL running locally

## Database

Create MySQL database manually or let the JDBC URL create it:

```sql
CREATE DATABASE bazaar_hijau;
```

Default config is in `src/main/resources/application.properties`:

```properties
server.port=8000
spring.datasource.url=jdbc:mysql://localhost:3306/bazaar_hijau?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
```

Change username/password if your MySQL uses a password.

## Run

```bash
mvn spring-boot:run
```

Backend base URL:

```text
http://localhost:8000/api
```

Swagger:

```text
http://localhost:8000/swagger-ui/index.html
```

## Demo accounts

```text
customer@test.com / password123
seller@test.com   / password123
admin@test.com    / password123
```

## Main shop registration flow

1. Customer logs in.
2. Customer sends `POST /api/sellers/apply`.
3. Backend creates seller application with `PENDING` status.
4. Admin checks `GET /api/admin/sellers`.
5. Admin approves using `PUT /api/admin/sellers/{id}/status` with `{ "status": "approved" }`.
6. Backend sets seller status `APPROVED`, `verified=true`, and user role `SELLER`.


## Database configuration

The backend reads database settings from environment variables and falls back to local defaults:

```properties
DB_URL=jdbc:mysql://localhost:3306/bazaar_hijau?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=root
```

If your MySQL root password is different, run with your actual password, for example:

```bash
DB_USERNAME=root DB_PASSWORD=your_mysql_password mvn spring-boot:run
```

On Windows PowerShell:

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

The previous startup error `Access denied for user 'root'@'localhost' (using password: NO)` happens when the password is empty. This package now supplies a non-empty default and supports environment overrides.

