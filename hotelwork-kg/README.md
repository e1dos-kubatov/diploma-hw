# HotelWork KG — web platform (Java / Spring Boot + React)

Web platform for hotel operations: roles, staff, rooms, tasks, audit log, manager dashboard.
Mobile client (Flutter) is **not** part of this stage.

## Stack
- Backend: Java 21, Spring Boot 3.3 (Web, Security, Data JPA, Validation), JWT (jjwt), Maven
- DB: H2 in-memory by default; PostgreSQL via `postgres` profile
- Web: React 18 + TypeScript + Vite
- Tests: JUnit 5, Spring Boot Test, MockMvc

## Run (VS Code)
Install the recommended extensions (Extension Pack for Java, Spring Boot Extension Pack), JDK 21, Maven 3.9+, Node 20+.

1. Backend: open `backend/`, run `mvn spring-boot:run` (or Run on `HotelWorkApplication` via the Spring Boot Dashboard). API on http://localhost:8080.
   - PostgreSQL instead of H2: `docker compose up -d`, then `mvn spring-boot:run -Dspring-boot.run.profiles=postgres`.
2. Web: `cd web && npm install && npm run dev`. UI on http://localhost:5173 (proxies `/api` to the backend).
3. Open the UI → "Зарегистрировать гостиницу" creates a hotel and its OWNER; then add departments, staff, rooms, tasks.
4. Tests: `cd backend && mvn test`.

## Multi-tenant isolation
`hotelId` comes from the signed JWT, never from request bodies. Every repository lookup is scoped by `hotelId`
(`findByIdAndHotelId`), so another hotel's object returns 404. `TenantIsolationTest` covers this.

## Roles (MVP rules)
- OWNER / ADMIN: create staff, departments, rooms; all managers: create tasks, see all hotel tasks, dashboard, audit log.
- HOUSEKEEPER / TECHNICIAN: see only their own tasks and change their status; housekeepers can change room status.

## API
POST `/api/auth/register-hotel`, POST `/api/auth/login`, GET `/api/me`,
GET/POST `/api/users`, GET/POST `/api/departments`, GET/POST `/api/rooms`, PATCH `/api/rooms/{id}/status`,
GET/POST `/api/tasks`, PATCH `/api/tasks/{id}/status`, GET `/api/dashboard`, GET `/api/audit`.

## Next steps (not done yet)
Task comments and photo attachments, notifications, JWT refresh, Flyway migrations, Postman collection, mobile client.
