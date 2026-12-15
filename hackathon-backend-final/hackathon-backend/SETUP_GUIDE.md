# Setup Guide — Smart Hackathon Backend

Target layout on your machine:
```
D:\smart-hackathon-frontend   ← your existing React frontend (untouched)
D:\hackathon-backend          ← this project
```

## 1. Prerequisites

- Java 17+ (`java -version`)
- Maven (bundled via `mvnw.cmd`, no separate install needed — it self-downloads on first run)
- MongoDB running locally on `27017` (Community Server or `mongod` service)
- Node.js (for the existing frontend's `npm`/`vite`)

## 2. MongoDB

Start MongoDB locally (if installed as a Windows service it's likely already running). Verify:
```powershell
mongosh --eval "db.runCommand({ ping: 1 })"
```
No manual database creation is needed — `smart_hackathon` is created automatically on first write.

To use MongoDB Atlas instead, set an environment variable with your connection string (see step 4) instead of the local default.

## 3. Gemini API key (optional — only needed for AI question generation)

Get a key from Google AI Studio, then in PowerShell (this session only):
```powershell
$env:GEMINI_API_KEY = "your-key-here"
```
To make it persistent across sessions:
```powershell
setx GEMINI_API_KEY "your-key-here"
```
The app **starts fine without this** — only `POST /api/questions/generate` requires it, and returns a clear `503` if it's missing.

## 4. Configure environment variables (PowerShell)

```powershell
cd D:\hackathon-backend
$env:JWT_SECRET = "replace-with-a-long-random-string-at-least-32-characters"
$env:MONGODB_URI = "mongodb://localhost:27017/smart_hackathon"   # optional, this is already the default
$env:CORS_ALLOWED_ORIGINS = "http://localhost:5173"              # optional, this is already the default
$env:GEMINI_API_KEY = "your-key-here"                             # optional
```

Never commit these values or the `GEMINI_API_KEY` to Git.

## 5. Run the backend

```powershell
cd D:\hackathon-backend
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```
First run downloads dependencies and can take a few minutes. Watch the console for:
- `Started HackathonBackendApplication` — the app is up on `http://localhost:8080`
- Two log lines from `DataSeeder` confirming the demo Admin/Judge accounts were seeded.

## 6. Run the frontend (unchanged)

```powershell
cd D:\smart-hackathon-frontend
npm install
npm run dev
```
Opens at `http://localhost:5173`. The frontend currently has no wired API calls — connecting specific screens to these endpoints is the next step once you confirm the backend runs cleanly.

## 7. Testing the API

Quick check with curl / PowerShell `Invoke-RestMethod`:
```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login `
  -ContentType "application/json" `
  -Body '{"email":"admin@hackathon.com","password":"Admin@123"}'
```
Or import `API_DOCUMENTATION.md`'s endpoint list into Postman/Insomnia.

## 8. Demo credentials (seeded automatically on first boot)

| Role  | Email | Password |
|---|---|---|
| ADMIN | admin@hackathon.com | Admin@123 |
| JUDGE | judge@hackathon.com | Judge@123 |

**These are demo credentials — change or remove them before any real deployment.**

## 9. Connecting frontend and backend

The frontend currently has no API integration (it's a static UI mockup — confirmed by inspecting `App.jsx`, `admin.jsx`, `judge.jsx`, `participant.jsx`, `login.jsx`). To wire it up without touching the visual design:
1. Add a small `src/lib/api.js` in the frontend with a `fetch`/`axios` wrapper that reads the JWT from state/localStorage and calls `http://localhost:8080/api/...`.
2. Add `src/lib/socket.js` using `@stomp/stompjs` + `sockjs-client` (`npm install @stomp/stompjs sockjs-client`) pointed at `http://localhost:8080/ws`.
3. Wire existing button `onClick` handlers to call these functions instead of (or in addition to) any local mock state — without changing JSX structure, CSS, or layout.

This wiring step is intentionally not done automatically in this pass, per your instruction to touch backend code only — say the word and I'll do it as a clearly separate, additive patch.

## 10. Known limitation — build not verified here

I could not run `mvn clean install` myself in the environment I built this in (its network access doesn't reach Maven Central), so **running step 5 yourself is the real first compile check**. If `mvnw.cmd clean install` reports errors, send me the output and I'll fix them directly.
