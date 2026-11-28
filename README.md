# parking-api

A REST API built with Java and Spring Boot that manages vehicle parking with persistent storage.

## Live API
Base URL: https://parking-api-7kzi.onrender.com

Opening it in a browser shows `{"message":"Missing or invalid token"}`. This is correct: every endpoint except `POST /auth/login` needs a token, and a browser address bar cannot send one. Use the UI or the examples in `requests.http`.

Hosted on Render's free plan: the first request after inactivity takes about a minute, and data resets when the service restarts.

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

