# Online Job Portal (Spring Boot REST API)

Backend for a job portal with three roles: **ADMIN**, **RECRUITER**, **CANDIDATE**.

## Tech Stack
- Java 17
- Spring Boot 3.2.x
- Spring Data JPA + Hibernate
- MySQL 8
- Spring Security + JWT (role-based access)
- Maven
- Jakarta Bean Validation + global exception handler
- Tools: Git/GitHub, Postman, IntelliJ IDEA

## Prerequisites
- JDK 17
- MySQL 8 running on `localhost:3306`
- Maven (or use IntelliJ's bundled Maven)

## Run
1. Open the folder in IntelliJ IDEA (**File > Open > pom.xml > Open as Project**).
2. Set your MySQL username and password in `src/main/resources/application.properties`
   (defaults are `root` / `root`). The database `job_portal` is created automatically.
3. Run `JobPortalApplication`, or from a terminal:
   ```
   mvn spring-boot:run
   ```
4. The API starts at `http://localhost:8080`. Tables are created automatically by Hibernate.

A default admin account is created on first start:
`admin@jobportal.com` / `Admin@123` (change it in `application.properties`).

## Test with Postman
Import `postman/JobPortal.postman_collection.json` and run the folders in order.
Login/register requests save the JWT automatically into collection variables.

## API Overview

| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/auth/register` | Public (role: CANDIDATE or RECRUITER) |
| POST | `/api/auth/login` | Public |
| GET | `/api/jobs?keyword=&location=&jobType=&maxExperience=&skill=&page=&size=` | Public |
| GET | `/api/jobs/{id}` | Public |
| POST / GET / PUT | `/api/recruiter/company` | RECRUITER |
| POST / GET | `/api/recruiter/jobs` | RECRUITER |
| PUT | `/api/recruiter/jobs/{id}` | RECRUITER (owner) |
| PATCH | `/api/recruiter/jobs/{id}/close` | RECRUITER (owner) |
| GET | `/api/recruiter/jobs/{jobId}/applications` | RECRUITER (owner) |
| PATCH | `/api/recruiter/applications/{id}/status` | RECRUITER (owner) |
| GET / PUT | `/api/candidate/profile` | CANDIDATE |
| POST / GET | `/api/candidate/applications` | CANDIDATE |
| GET | `/api/admin/users` | ADMIN |
| PATCH | `/api/admin/users/{id}/status?active=true|false` | ADMIN |
| DELETE | `/api/admin/jobs/{id}` | ADMIN |

Send the token as: `Authorization: Bearer <token>`

Application status flow: `APPLIED -> SHORTLISTED -> INTERVIEW -> SELECTED / REJECTED`

## Project Structure
```
com.jobportal
 |- config        SecurityConfig, DataInitializer (default admin)
 |- controller    REST controllers
 |- dto           Request/response records with validation
 |- entity        JPA entities and enums
 |- exception     Custom exceptions + GlobalExceptionHandler
 |- repository    Spring Data JPA repositories
 |- security      JwtUtil, JwtAuthFilter, UserDetailsService, CurrentUser
 |- service       Business logic
 |- spec          Dynamic job search (JPA Specification)
```

## Environment variables (optional)
`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (32+ chars), `ADMIN_EMAIL`, `ADMIN_PASSWORD`
