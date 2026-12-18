# CouncilCom

CouncilCom is a desktop app for student representatives who sit on several councils.
Each user only sees their own councils. Inside a council you can write notes and pass a
note on to other councils. Notes that other councils passed on to you show up in your inbox.

Built with **Ktor** (server), **Compose Multiplatform** (desktop UI), **Exposed + H2** (database)
and **kotlinx.serialization** (JSON), all in Kotlin.

## Features

- Login with username and password; the server returns a JWT
- A list of my councils, with my role in each (CHAIR or MEMBER)
- Notes inside a council: read them and add new ones
- Pass a note on to selected other councils
- Inbox: notes passed on to my councils
- Tasks with a deadline (server API only): only a chair can create them, for the whole council or for selected members

## Project structure

| Module | What it contains |
|---|---|
| `core/` | `@Serializable` DTOs shared by the server and the client (`Council`, `Note`, `Task`, ...) |
| `server/` | Ktor server: routes, JWT authentication, Exposed tables, seed data, API tests |
| `app/shared/` | Compose UI (screens, navigation) and `ApiClient` (Ktor Client) |
| `app/desktopApp/` | The desktop entry point (`main`) |

## How to run

Requirements: JDK 21. On Windows use `.\gradlew.bat` instead of `./gradlew`.

1. **Create a `.env` file** in the project root (next to `.env.example`) with a secret to sign the tokens:
   ```
   JWT_SECRET=some-long-random-string
   ```
   `./gradlew :server:run` loads this file automatically.

2. **Start the server** (port 8080):
   ```
   ./gradlew :server:run
   ```
   On the first start it creates the H2 database in `server/data/` and fills it with sample data.
   To start over with fresh sample data, stop the server and delete `server/data/councilcom.mv.db`.

3. **Start the desktop app** (in a second terminal, while the server runs):
   ```
   ./gradlew :app:desktopApp:run
   ```

4. **Run the tests**:
   ```
   ./gradlew build
   ```

## Test users

All users have the password `test123`. Log in with the username.

| Username | Name | Councils (role) |
|---|---|---|
| `alice` | Alice Peeters | ASR (chair), SRS D&T (member), UAB Sports Council (member) |
| `bram` | Bram Janssens | SRS D&T (chair), ASR (member) |
| `chloe` | Chloé Dubois | UAB Sports Council (chair) |
| `daan` | Daan Maes | ASR (member), UAB Sports Council (member) |

## API

Everything except `POST /login` needs the header `Authorization: Bearer <token>`.

| Method | Path | Description |
|---|---|---|
| POST | `/login` | Username + password → JWT |
| GET | `/councils` | My councils with my role |
| GET | `/councils/{id}/notes` | Notes of a council |
| POST | `/councils/{id}/notes` | Create a note |
| POST | `/notes/{id}/pass-on` | Pass a note on to other councils |
| GET | `/inbox` | Notes passed on to my councils |
| POST | `/councils/{id}/tasks` | Create a task (chair only, otherwise 403) |
| GET | `/tasks` | My tasks |

## Learning process

Ktor, Exposed and Compose Multiplatform were new to me. I learned them using the official documentation and Claude (Anthropic) as a learning assistant: explanations of concepts, comparisons with Java/Spring and code reviews. Claude also helped with language corrections in this README.
