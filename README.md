# 🧩 User Registration API

REST API for user registration built with **Spring Boot 3**, **JPA**, **MySQL (Docker)**, **Flyway**, and **JWT**.

---

## 🚀 Steps to Run

### 1️⃣ Start MySQL with Docker

```bash
docker compose up -d
```

Database credentials:
| Property | Value |
|-----------|--------|
| Host | localhost |
| Port | 3306 |
| Database | usersdb |
| User | users |
| Password | userspass |

---

### 2️⃣ Build the project

```bash
./gradlew clean build
```

---

### 3️⃣ Run the application

```bash
./gradlew bootRun
```

Server runs on **http://localhost:8081**

Flyway will automatically create tables:
`src/main/resources/db/migration/V1__init.sql`

---

### 4️⃣ Verify health (Actuator)

```bash
curl -s http://localhost:8081/actuator/health | jq
```

Expected:

```json
{
  "status": "UP"
}
```

---

## 🧩 Endpoints

### POST `/api/v1/users`

Registers a new user.

---

### Scenario 1: Successful registration

```bash
curl -X POST http://localhost:8081/api/v1/users -H "Content-Type: application/json" -d '{
  "name": "Juan Rodriguez",
  "email": "juan@rodriguez.org",
  "password": "Password1",
  "phones": [
    { "number": "1234567", "citycode": "1", "contrycode": "57" }
  ]
}'
```

**Response (201 Created):**

```json
{
  "id": "b1f31d30-78b9-4d23-9e6e-8a23b5c5fae1",
  "created": "2025-11-05T16:45:00.123",
  "modified": "2025-11-05T16:45:00.123",
  "lastLogin": "2025-11-05T16:45:00.123",
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqdWFuQHJvZHJpZ3Vlei5vcmciLCJpYXQiOjE3Mzg3ODQ1MjEsImV4cCI6MTczODg3MDkyMX0.t7DEo4bqnpazI4sxeUu2Rz8gGHevTUVcDWhXq4-4K5A",
  "isactive": true
}
```

---

### ❌ Scenario 2: Email already registered

```bash
curl -X POST http://localhost:8081/api/v1/users -H "Content-Type: application/json" -d '{
  "name": "Juan Rodriguez",
  "email": "juan@rodriguez.org",
  "password": "Password1",
  "phones": [
    { "number": "1234567", "citycode": "1", "contrycode": "57" }
  ]
}'
```

**Response (409 Conflict):**

```json
{
  "mensaje": "El correo ya registrado"
}
```

---

### ❌ Scenario 3: Invalid email format

```bash
curl -X POST http://localhost:8081/api/v1/users -H "Content-Type: application/json" -d '{
  "name": "Maria Perez",
  "email": "maria-invalid",
  "password": "Password1",
  "phones": [
    { "number": "1234567", "citycode": "1", "contrycode": "57" }
  ]
}'
```

**Response (400 Bad Request):**

```json
{
  "mensaje": "Correo con formato inválido (aaaaaaa@dominio.cl)"
}
```

---

### ❌ Scenario 4: Invalid password format

```bash
curl -X POST http://localhost:8081/api/v1/users -H "Content-Type: application/json" -d '{
  "name": "Pedro Lopez",
  "email": "pedro@lopez.org",
  "password": "123",
  "phones": [
    { "number": "9876543", "citycode": "2", "contrycode": "57" }
  ]
}'
```

**Response (400 Bad Request):**

```json
{
  "mensaje": "Contraseña con formato inválido"
}
```

---

## 🧩 Swagger UI

Once the app is running:

👉 [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)

---

## 🧩 JWT Token

- Each successful registration returns a **JWT** signed with **HS256**.
- Configuration:
  ```properties
  app.jwt.secret=mySuperSecretKey1234567890123456
  app.jwt.expiration-ms=86400000
  ```
- Token subject = user’s email.
- You can decode it on [jwt.io](https://jwt.io).

---

## 🧩 Actuator Endpoints

- Health → [http://localhost:8081/actuator/health](http://localhost:8081/actuator/health)
- Info → [http://localhost:8081/actuator/info](http://localhost:8081/actuator/info)

---

## ⚙️ Tech Stack

- Java 21
- Spring Boot 3.5.7
- JPA + Hibernate
- Flyway
- MySQL (Docker)
- JWT
- Lombok
- Actuator
- Swagger / OpenAPI

---

