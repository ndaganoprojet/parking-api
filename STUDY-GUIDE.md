# Parking API: Study Guide

Read this with pen and paper. Do the "On paper" tasks before you read on. If you can't do one, that is the part to study again.

---

**A. What changed, in one page**

Your API worked. I changed it so it behaves like a real API, and I added a UI. Here is the list.

| # | Change | File |
|---|--------|------|
| 1 | Removed the database file from the repo | `.gitignore`, `parking.db` deleted |
| 2 | Moved `test.http` out of the Java folder | `requests.http` |
| 3 | Login and secret now come from environment variables | `application.properties`, `AuthController`, `JwtUtil` |
| 4 | Real HTTP status codes (201, 400, 401, 404, 409) | `ParkingController`, `AuthController`, `SecurityConfig` |
| 5 | Table creation moved out of the controller | `schema.sql` |
| 6 | Real tests | `ParkingApiTests` |
| 7 | CORS, so the browser UI can call the API | `SecurityConfig` |
| 8 | React + TypeScript UI | `ui/` folder |

Not done yet (see section H): PostgreSQL, Flyway, JPA.

Important: I could not compile or run the Java code where I work, because Maven is not available there. I did build the UI and it passed the TypeScript check. So run `mvn test` yourself first. If something fails, copy the error to me and we fix it together. That is normal.

---

**B. The journey of one request**

Think of a school gate. The guard checks your ID. The reception desk checks your form. The store clerk gets the file from the cabinet.

| Part | Class | Job |
|------|-------|-----|
| Guard | `JwtFilter` | reads the token, lets you in or not |
| Reception | `ParkingController` | checks the data, chooses the status code |
| Store clerk | `ParkingRepository` | runs the SQL |
| Cabinet | SQLite `vehicles` table | keeps the data |

*On paper:* draw four boxes in a row with arrows, and write one line under each box. Then draw the arrow going back with the status code.

The filter runs first because of this line in `SecurityConfig`: `addFilterBefore(jwtFilter, ...)`. The controller never touches the token. (Earlier you said the controller reads it. Now you can see it is the filter.)

Your project has no service class. The controller talks to the repository directly. For a small project this is fine. In a bigger job, a service sits in the middle to hold the rules.

---

**C. File by file**

**C1. `JwtUtil`: the token maker**

Before, the key was made at random each time the app started. So a restart made every old token useless. Now, if `JWT_SECRET` is set, the key comes from it, and tokens survive a restart.

The `validToken` method also catches `IllegalArgumentException`. Without that, sending an empty token could crash the request instead of giving 401.

*On paper:* write why a server with two copies running would need the same `JWT_SECRET` in both.

**C2. `AuthController`: login**

Before: wrong password returned the text "Invalid credentials" with status 200. A client reads 200 as success. Now it returns 401. A correct login returns `{ "token": "..." }`, as JSON, so the UI can read it.

The password is no longer in the code. `@Value("${app.admin.password}")` reads it from the setting. If you forget to set `ADMIN_PASSWORD`, the app refuses to start. That is on purpose: a loud failure is better than a silent weak password.

**C3. `SecurityConfig`: the rules of the gate**

Three ideas in this file:

1. `/auth/login` is open, everything else needs login.
2. `authenticationEntryPoint` sends 401 with a JSON message when the token is missing or bad. Without it, Spring sends 403, which means something different ("I know who you are, but you can't do this").
3. CORS. The browser blocks a page on `localhost:5173` from calling an API on another address, unless the API says it is allowed. The `corsConfigurationSource` bean says that.

*On paper:* write the difference between 401 and 403 in one line each.

**C4. `ParkingController`: the reception desk**

Each method follows the same pattern: check the data (400), check the state (404 or 409), do the work, return the right code.

For `POST`, the order matters. First we check for a missing plate (400). Then we check if the plate is already there (409). Only then do we save (201).

*On paper:* write the order of checks for `PUT /vehicles/{plate}` and the status code of each.

**C5. `ParkingRepository`: the store clerk**

`deleteVehicle` and `updateVehicle` now return a number: how many rows changed. If `deleteVehicle` returns 0, the plate did not exist, so the controller sends 404. New method `findByPlate` looks up one vehicle. `MAPPER` turns a database row into a `Vehicle`, written once instead of copied.

Every SQL uses `?` and a value, never text glued together. That blocks SQL injection. Never join user input into SQL text.

**C6. `schema.sql`**

Creating a table inside a controller constructor mixes two jobs. Now `schema.sql` runs at startup, and `CREATE TABLE IF NOT EXISTS` means it is safe to run again. This is the small version of what Flyway does properly.

**C7. `ParkingApiTests`**

Seven tests. Each one has a name that says what should happen: `samePlateTwice_gives409`. A test sends a fake request with MockMvc and checks the status. `@BeforeEach` empties the table so tests don't affect each other.

*On paper:* pick `samePlateTwice_gives409`. Write each step it does, in order.

One weakness to know about: between "check if the plate exists" and "save", another request could slip in. The database's primary key still blocks the duplicate, but the user would get a 500 instead of a 409. This is called a race condition. Bring this up in an interview and you will stand out.

---

**D. Status codes**

Success codes:

| Code | Meaning | Used when |
|------|---------|-----------|
| 200 | OK | login works, list works, update works |
| 201 | Created | a new vehicle was saved |
| 204 | No content | a vehicle was deleted |

Error codes:

| Code | Meaning | Used when |
|------|---------|-----------|
| 400 | Bad request | plate or owner is missing |
| 401 | Not logged in | no token, bad token, wrong password |
| 404 | Not found | the plate does not exist |
| 409 | Conflict | the plate is already parked |

*On paper:* cover the right column and fill it in from memory.

---

**E. The UI**

The `ui/` folder is a small React 19 + TypeScript app (Vite, Tailwind 4, Zustand).

| File | Job |
|------|-----|
| `store.ts` | Zustand store that keeps the token in memory |
| `api.ts` | one `request` function that adds the token and turns errors into `ApiError` with the status |
| `Login.tsx` | login form, shows the error from the API |
| `Vehicles.tsx` | the list, add form, edit owner, delete |
| `App.tsx` | shows `Login` if there is no token, else `Vehicles` |

Follow one click. You type a duplicate plate and press Add. `handleAdd` calls `addVehicle`. `request` sends `POST /vehicles` with the token. The API answers 409. `request` throws `ApiError(409, "...already parked")`. `handleAdd` catches it and `showError` puts "409: Plate ... is already parked" on the screen.

*On paper:* draw this chain as arrows between the files.

Two choices to be able to explain:

1. The token is kept in memory, not in `localStorage`. Code from another site could steal it from `localStorage`. The cost: refreshing the page logs you out.
2. When any call gets 401 while you hold a token, `request` logs you out. That handles an expired token (it lasts 1 hour).

---

**F. How to run everything**

Backend:
```
export ADMIN_PASSWORD=choose-a-password     # PowerShell: $env:ADMIN_PASSWORD="choose-a-password"
mvn test
mvn spring-boot:run
```

UI, in another terminal:
```
cd ui
npm install
npm run dev
```
Open `http://localhost:5173`, log in with `admin` and your password.

Live site (Railway): add `ADMIN_PASSWORD` in the Railway variables before you deploy, or the app will not start. Add `JWT_SECRET` (32+ characters) too. If you deploy the UI somewhere, set `CORS_ORIGINS` to its address.

Warning: the live API now answers differently. Login returns JSON `{token}` and errors are JSON. Anything that used the old plain-text answers will need a small change.

---

**G. Check yourself (answer on paper, then send me your answers)**

1. Which class reads the token, and why not the controller?
2. A user sends a valid token but the plate is empty. What status, and which class decides it?
3. What is the difference between 401 and 409?
4. What happens to tokens when the server restarts, with and without `JWT_SECRET`?
5. Why do we use `?` in the SQL?
6. In the UI, where does the "409: ... already parked" text come from, step by step?
7. Why does the app refuse to start without `ADMIN_PASSWORD`?
8. What race condition can happen in `add`?

Also tell me which AI tool you used on this project, and which part you had to fix or rewrite yourself. The client asks exactly this.

---

**H. What is still missing, and how to say it honestly**

| Missing | Why it matters for the job |
|---------|----------------------------|
| PostgreSQL | they use it |
| Flyway migrations | they use it, and "follow the migrations we already have" is in the post |
| JPA (`@Entity`, `JpaRepository`) | they use it |
| A service layer | normal in their code |
| React Router, UI tests | in their stack |

I left PostgreSQL, Flyway and JPA out on purpose. I can't run them here, and a wrong migration could break your live app. They are the next step after the proposal is sent.

In the proposal, say it plainly. For example: "The API uses JdbcTemplate and SQLite today. I am moving it to PostgreSQL with Flyway and JPA next, and I will push that to the same repo." That is true and shows direction.

---

**I. Order for today**

1. Replace your repo files with these, run `mvn test`, fix anything that fails with me.
2. Run the API and the UI together. Add a vehicle, add it again, see the 409 on screen.
3. Push to GitHub. Check the repo in a private browser window.
4. Write your section G answers.
5. Send the proposal.
