# Voice Notes Learnings

## Phase 1 & 2: Project Bootstrap & Auth
- Implemented JWT-based authentication with refresh token rotation.
- Configured Spring Security to be stateless and secured REST endpoints.
- Set up PostgreSQL with Liquibase migrations.

## Phase 3 & 4: Auth UI & Notes CRUD
- Built Next.js route handlers to proxy authentication and use HTTP-only cookies for security.
- Implemented a protected middleware to guard routes.
- Built a full CRUD for voice notes using React Query for server state management.

## Phase 5 & 6: WebSocket & Audio Capture
- Set up STOMP over SockJS with a custom JWT handshake interceptor.
- Implemented Web Audio API with `AudioWorklet` to stream PCM audio from the browser.
- Converted Float32 audio samples to 16-bit PCM for backend compatibility.

## Phase 7 & 8: Speech Provider & Live UI
- Integrated Google Cloud Speech-to-Text streaming API.
- Built a `SpeechSessionManager` to handle concurrent sessions, idle timeouts, and 5-minute rollover.
- Created a `useSpeechToText` hook to manage real-time transcript state.

## Phase 9: Hardening
- Added IP-based rate limiting for login.
- Implemented WebSocket session rate limiting to prevent user thrashing.
- Structured the project for production-readiness.
