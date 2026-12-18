# CouncilCom

CouncilCom is a desktop app for student representatives who sit on several councils.
Each user only sees their own councils. Inside a council you can write notes and pass a
note on to your other councils. Notes that other councils passed on to you show up in your inbox.

Built with **Ktor** (server), **Compose Multiplatform** (desktop UI), **Exposed + H2** (database)
and **kotlinx.serialization** (JSON), all in Kotlin.

## Features

Desktop app:
- **Login** with username (not email) and password; the server returns a JWT that the app sends with every request
- **My councils**: a list of the councils I sit on, with my role in each (CHAIR or MEMBER)
- **Notes** inside a council: read them (newest first) and add new ones
- **Pass on** a note: a dialog with checkboxes for my other councils
- **Inbox**: notes that were passed on to one of my councils
- **Log out**

Server only (no screen yet):
- **Tasks** with a deadline: only the chair of a council can create them, for the whole council or for selected members. `GET /tasks` returns my tasks.

## Project structure

| Module | What it contains |
|---|---|
| `core/` | `@Serializable` DTOs shared by the server and the client (`Council`, `Note`, `Task`, ...) |
| `server/` | Ktor server: routes, JWT authentication, Exposed tables, seed data, API tests |
| `app/shared/` | Compose UI (screens, navigation, pass-on dialog) and `ApiClient` (Ktor Client) |
| `app/desktopApp/` | The desktop entry point (`main`) |

## How to run (Windows)

Requirements: JDK 21. The commands below are for PowerShell; on macOS/Linux use `./gradlew` instead of `.\gradlew.bat`.

1. **Create a `.env` file** in the project root with a secret to sign the tokens:
   ```powershell
   Copy-Item .env.example .env
   ```
   Then replace the example value in `.env` with your own long random string (`JWT_SECRET=...`).
   `.\gradlew.bat :server:run` reads this file automatically; the server refuses to start without `JWT_SECRET`.

2. **Start the server** (port 8080):
   ```powershell
   .\gradlew.bat :server:run
   ```
   On the first start it creates the H2 database file `server/data/councilcom.mv.db` and fills it with sample data.
   To start over with fresh sample data, stop the server and delete that file.

3. **Start the desktop app** in a second terminal, while the server runs:
   ```powershell
   .\gradlew.bat :app:desktopApp:run
   ```

4. **Build and run the tests** (no `.env` needed, the tests use their own secret):
   ```powershell
   .\gradlew.bat build
   ```
   The server tests (`ApiTest`, `ApplicationTest`) start the whole app in memory with `testApplication` and check:
   401 without a token, login with a seeded user, `/councils` returns only my councils, 403 when a non-chair creates a task,
   and the JSON response of `/councils`.

## Test users

All users have the password `test123`. Log in with the username.

| Username | Name | Councils (role) |
|---|---|---|
| `alice` | Alice Peeters | ASR (chair), SRS D&T (member), UAB Sports Council (member) |
| `bram` | Bram Janssens | SRS D&T (chair), ASR (member) |
| `chloe` | Chloé Dubois | UAB Sports Council (chair) |
| `daan` | Daan Maes | ASR (member), UAB Sports Council (member) |

## API

Every endpoint except `POST /login` and `GET /` (a "Hello, Ktor!" check) needs the header `Authorization: Bearer <token>`.

| Method | Path | Description |
|---|---|---|
| POST | `/login` | Username + password → JWT (401 if wrong) |
| GET | `/councils` | My councils with my role |
| GET | `/councils/{id}/notes` | Notes of a council, newest first |
| POST | `/councils/{id}/notes` | Create a note |
| POST | `/notes/{id}/pass-on` | Pass a note on to other councils |
| GET | `/inbox` | Notes passed on to my councils |
| POST | `/councils/{id}/tasks` | Create a task (chair only, otherwise 403; 400 if an assignee is not a member) |
| GET | `/tasks` | My tasks: tasks of my councils for everyone, or assigned to me |

## Known limitations

- The notes and pass-on endpoints check that you are logged in, but not that you are a member of that council.
  The desktop app only shows your own councils, but a direct API call could reach other councils.
- The pass-on dialog only lists your own other councils.

## Future work

- Tasks screen in the desktop app (the server API already exists)
- Microsoft login
- Live notifications
- Mobile app

## Learning process

Ktor, Exposed and Compose Multiplatform were new to me. I learned them using the official documentation and Claude (Anthropic) as a learning assistant: explanations of concepts, comparisons with Java/Spring and code reviews. Claude also helped with language corrections in this README.
