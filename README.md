# parking-api

A REST API built with Java and Spring Boot that manages parked vehicles, with JWT login and a small React + TypeScript UI.

## Live API
Base URL: https://parking-api-7kzi.onrender.com

Opening it in a browser shows `{"message":"Missing or invalid token"}`. This is correct: every endpoint except `POST /auth/login` needs a token, and a browser address bar cannot send one. Use the UI or the examples in `requests.http`.

Hosted on Render's free plan: the first request after inactivity takes about a minute, and data resets when the service restarts.

## How a request travels
`JwtFilter` (checks the token) -> `ParkingController` (checks the data, picks the status code) -> `ParkingRepository` (SQL on SQLite)

## Endpoints
`POST /auth/login` is open. Every other endpoint needs the header `Authorization: Bearer <token>`.

| Method | Path | What it does | Success |
|--------|------|--------------|---------|
| POST | /auth/login | send `{username, password}`, get `{token}` | 200 |
| GET | /vehicles | list all vehicles | 200 |
| POST | /vehicles | add a vehicle | 201 |
| PUT | /vehicles/{plate} | change the owner of a vehicle | 200 |
| DELETE | /vehicles/{plate} | remove a vehicle | 204 |

## Error codes
| Code | When |
|------|------|
| 400 | `plateNumber` or `ownerName` is missing |
| 401 | no token, bad token, expired token, or wrong login |
| 404 | the plate does not exist (PUT, DELETE) |
| 409 | the plate is already parked (POST) |

Example: `POST /vehicles` with `{"plateNumber":"UBA 123A","ownerName":"Integre","category":"Car"}`
returns `201`. Sending it again returns `409` with `{"message":"Plate UBA 123A is already parked"}`.

## Settings (environment variables)
| Name | Needed | Meaning |
|------|--------|---------|
| ADMIN_PASSWORD | yes | the login password (the app will not start without it) |
| ADMIN_USER | no | login name, default `admin` |
| JWT_SECRET | no | at least 32 characters; keeps tokens valid after a restart |
| CORS_ORIGINS | no | address of the UI, default `http://localhost:5173` |

## Technologies
Java 17, Spring Boot 3.5, Spring Security, JJWT, JdbcTemplate, SQLite, Maven, React 19, TypeScript, Vite, Tailwind 4, Zustand, Railway.

## Run the API locally
```
export ADMIN_PASSWORD=choose-a-password      # Windows PowerShell: $env:ADMIN_PASSWORD="choose-a-password"
mvn spring-boot:run
```
The API runs on `http://localhost:8081`. Try the calls in `requests.http`.

## Run the tests
```
mvn test
```

## Run the UI
```
cd ui
npm install
npm run dev
```
Open `http://localhost:5173`. To use the live API instead, copy `.env.example` to `.env`.


## Screenshot
<img width="1363" height="539" alt="image" src="https://github.com/user-attachments/assets/772be446-9d1b-4c19-8d70-c4462b91bf00" />

