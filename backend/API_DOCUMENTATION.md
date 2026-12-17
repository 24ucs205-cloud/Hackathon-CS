# API Documentation — Smart Hackathon Backend

Base URL: `http://localhost:8080`
Auth: `Authorization: Bearer <token>` header, obtained from `/api/auth/login` or `/api/auth/register`.

All error responses share this shape:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request", "message": "...", "path": "/api/..." }
```

## Auth (`/api/auth`) — public

| Method | URL | Auth | Body | Notes |
|---|---|---|---|---|
| POST | `/api/auth/register` | none | `{ name, email, password, teamName? }` | Creates a PARTICIPANT. If `teamName` matches an existing team with <2 members, joins it; otherwise creates a new team. |
| POST | `/api/auth/login` | none | `{ email, password }` | Works for ADMIN, JUDGE, PARTICIPANT. |
| GET | `/api/auth/me` | any | — | Current user profile (password hash never returned). |

Response shape (`AuthResponse`):
```json
{ "id": "...", "name": "...", "email": "...", "role": "PARTICIPANT", "token": "...", "teamId": "..." }
```

## Teams (`/api/teams`) — authenticated

- `POST /api/teams` `{ teamName }` → create team
- `GET /api/teams` → list all
- `GET /api/teams/{id}` → one team
- `PUT /api/teams/{id}` `{ teamName }` → rename
- `POST /api/teams/{id}/members` `{ participantId }` → add member (max 2/team, enforced)
- `DELETE /api/teams/{id}/members/{participantId}` → remove member

## Competition (`/api/competition`)

Backend is the authoritative timer. WebSocket broadcasts the same state every second.

- `GET /api/competition/status` (any authenticated user) → `{ status, activeRound, startTime, endTime, remainingSeconds }`
- `POST /api/competition/start-morning` (ADMIN) → starts Morning (C/C++/Java, 3h)
- `POST /api/competition/start-evening` (ADMIN) → starts Evening (HTML/CSS/JS, 2h)
- `POST /api/competition/stop` (ADMIN) → stops competition, closes submissions

Invalid transitions (e.g. starting Evening while it's already active, or starting a round while another is active) return `409 Conflict`.

## WebSocket

STOMP over SockJS at `ws://localhost:8080/ws`.

- Subscribe `/topic/competition` → `{ type: "COMPETITION_STATUS", round, status, startTime, endTime, remainingSeconds }` every second while a round is active, or `{ type: "COMPETITION_STOPPED" }` on stop/timeout.
- Subscribe `/topic/alerts` → proctoring alerts for Admin/Judge dashboards.
- Subscribe `/topic/notifications` → notification broadcasts.

## Questions (`/api/questions`)

- `GET /api/questions?round=MORNING|EVENING` (any authenticated) → list
- `GET /api/questions/{id}` → one
- `POST /api/questions` (any authenticated; intended for admin use) → create manually
- `POST /api/questions/generate` (ADMIN) `{ language, topic, difficulty, numberOfQuestions, round }` → calls Gemini, validates the JSON, saves only valid questions. Returns `503` if `GEMINI_API_KEY` isn't set, `502` if Gemini's response is malformed.

## Submissions (`/api/submissions`)

- `POST /api/submissions` (PARTICIPANT) `{ questionId, language, sourceCode, round }` → runs the code (DEMO-ONLY execution, see limitations), stores results. `409` if the round isn't currently active.
- `GET /api/submissions/{id}` → one
- `GET /api/submissions/mine` (PARTICIPANT) → own submissions
- `GET /api/submissions/team/{teamId}` → team submissions

## Evaluations (`/api/evaluations`)

- `POST /api/evaluations/{submissionId}` → builds an evaluation from real execution results (never fabricated). Returns status `UNAVAILABLE` with an explanation when correctness can't be automatically determined (e.g. HTML/CSS/JS submissions, or a question with no test cases).
- `GET /api/evaluations/{submissionId}`, `GET /api/evaluations`, `GET /api/evaluations/team/{teamId}`

## Judge (`/api/judge`) — JUDGE or ADMIN

- `GET /api/judge/submissions` → all submissions
- `POST /api/judge/submissions/{id}/score` `{ score, feedback, decision }` → record a judge's score
- `GET /api/judge/submissions/{id}/scores` → all judge scores for a submission

## Proctoring (`/api/proctoring`)

- `POST /api/proctoring/events` (PARTICIPANT) `{ eventType, severity?, message?, metadata? }` → `eventType` one of `TAB_SWITCH, VISIBILITY_CHANGE, FULLSCREEN_EXIT, CAMERA_UNAVAILABLE, FACE_NOT_DETECTED, HEAD_MOVEMENT, SUSPICIOUS_ACTIVITY, MULTIPLE_WARNINGS`. HIGH-severity events notify Admin immediately.
- `GET /api/proctoring/alerts` → all (Admin/Judge dashboards)
- `GET /api/proctoring/alerts/{participantId}` → one participant's alerts

All proctoring signals are stored and surfaced as *signals for human review*, never as proof of misconduct.

## Plagiarism (`/api/plagiarism`)

- `POST /api/plagiarism/analyze/{questionId}` → Jaccard shingle-similarity comparison across all submissions for a question (same-team pairs skipped). Flags "Potential similarity detected." above a threshold; never claims proof.
- `GET /api/plagiarism` → all stored results

## Analytics (`/api/analytics`)

- `GET /api/analytics` → `{ totalParticipants, totalTeams, totalJudges, activeParticipants, totalSubmissions, completedSubmissions, suspiciousAlerts, averageScore, competitionStatus }`

## Leaderboard (`/api/leaderboard`)

- `GET /api/leaderboard` → overall, computed live from real submission scores (never randomly generated)
- `GET /api/leaderboard/round/{round}` → MORNING or EVENING
- `GET /api/leaderboard/final` → final

## Certificates (`/api/certificates`)

- `POST /api/certificates` (intended for admin use) `{ participantId, certificateType, rank?, score? }`
- `GET /api/certificates`, `GET /api/certificates/participant/{participantId}`
- `GET /api/certificates/verify/{code}` — **public**, no auth required

## Notifications (`/api/notifications`)

- `GET /api/notifications` → notifications addressed to the current user's id or role, plus broadcasts

## Admin (`/api/admin`) — ADMIN only

- `GET /api/admin/participants`, `GET /api/admin/judges`, `GET /api/admin/teams`

## PostgreSQL / Neon tables

`users, teams, competitions, questions, evening_challenges, submissions, evaluations, judge_evaluations, proctoring_alerts, plagiarism_results, certificates, notifications, leaderboard`

## Known limitations (disclosed, not hidden)

1. **Code execution is DEMO-ONLY.** `CodeExecutionService` runs C/C++/Java/JavaScript submissions with `ProcessBuilder` directly on the backend host with a 10s timeout. This is **not** a safe sandbox for untrusted code — no container/VM isolation, no resource limits beyond a wall-clock timeout. Do not expose this to untrusted participants in a real deployment; replace it with Docker/gVisor/Firecracker or a managed execution API before going further than a supervised one-day demo. HTML/CSS/JS (Evening round) submissions are not auto-executed/graded — they're stored for manual/judge review.
2. **This backend was not compile-verified with Maven** in the sandbox this was built in — that sandbox's network egress only allows a fixed list of domains and does not include Maven Central (`repo.maven.apache.org`), so `mvn` couldn't download Spring Boot's dependencies to run a real build. I reviewed every file by hand for consistency (imports, method signatures, matching field names between services/controllers/DTOs), but you should run `mvnw clean install` as the first step locally — see `SETUP_GUIDE.md` — and treat any compiler errors it surfaces as the real source of truth.
3. **Plagiarism/similarity detection** is a heuristic (Jaccard similarity over 5-character shingles), not proof of copying — it's meant to flag pairs for human review only.
4. **Proctoring signals** (face/head/tab events) are heuristic browser-side signals only; the backend never claims they prove what a participant was doing.
5. **Judge "live watch mode"** (streaming a participant's keystrokes in real time) is not implemented — only final submitted code is stored and reviewable.
