# Commonroom Backend

Java 17 / Spring Boot REST API with H2 persistence. From the project root:

```powershell
mvn -f backend/pom.xml spring-boot:run
```

API base URL: `http://localhost:8080/api`. H2 data is stored in `backend/data/commonroom-guest`. The local H2 console is at `http://localhost:8080/db-console` (JDBC URL `jdbc:h2:file:./data/commonroom-guest`, user `sa`, blank password).

Keep this backend terminal running while you use the frontend. Vite at port `3000` forwards `/api` requests to this server during development.

## Endpoints

All routes are prefixed with `/api`. Auth endpoints return a bearer token; send it as `Authorization: Bearer <token>` for signed-in routes.

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/guest` | Create an anonymous guest session; no login required |
| POST | `/auth/register` | Optional account registration API |
| POST | `/auth/login` | Optional account login API |
| GET / PUT | `/me` | Read or update your profile |
| GET | `/users` | Discover people |
| GET | `/users/{username}` | Read a public profile |
| POST / DELETE | `/users/{username}/follow` | Follow or unfollow |
| GET / POST | `/feed` or `/posts` | Read feed or publish a post |
| POST | `/posts/{id}/comments` | Add a comment |
| POST / DELETE | `/posts/{id}/like` | Like or unlike a post |

The frontend automatically creates a guest profile and stores its session in the browser. Demo bearer sessions live in memory and reset when the backend restarts; the frontend creates a fresh guest session on the next load.
