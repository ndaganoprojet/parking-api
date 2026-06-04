# parking-api

A REST API built with Java and Spring Boot that manages vehicle parking with persistent storage.

## Live API
Base URL: https://parking-api-production-932c.up.railway.app

## Endpoints
- GET /vehicles — get all parked vehicles
- POST /vehicles — add a new vehicle
- DELETE /vehicles/{plate} — remove a vehicle by plate number
- PUT /vehicles/{plate} — update a vehicle by plate number

## Technologies used
- Java 17
- Spring Boot 3.5.14
- SQLite (database)
- JDBC (database connection)
- Maven (project management)
- Railway (deployment)

## How to run locally
1. Clone the repository
2. Open in VS Code
3. Run `mvn clean spring-boot:run`
4. API runs on `http://localhost:8081`

