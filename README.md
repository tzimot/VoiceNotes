# Voice Notes

A production-shaped full-stack voice-to-text application. This project features a Spring Boot backend that streams microphone audio from a Next.js client over an authenticated WebSocket, utilizes Google Cloud Speech-to-Text for real-time transcription, and persists notes in a PostgreSQL database.

## 🏗 System Architecture

```text
   ┌──────────────────────────┐         (1) HTTP /auth, /notes (JWT in cookie)
   │   Browser — Next.js      │ ───────────────────────────────────────────►  ┌────────────────────────┐
   │                          │                                                │                        │
   │  • shadcn UI             │         (2) WS /ws  ?token=...                 │   Spring Boot API      │
   │  • useSpeechToText hook  │ ◄═════════════════════════════════════════════►│                        │
   │  • AudioWorklet (PCM     │         STOMP frames over SockJS               │  • REST controllers    │
   │    16-bit, 16 kHz)       │                                                │  • SpeechController    │
   │                          │ ── publish /app/speech (base64 PCM) ──────────►│    (@MessageMapping)   │
   │                          │ ◄── subscribe /topic/speech.{userId} ─────────│  • NoteService → JPA   │
   └──────────────────────────┘   INTERIM:..  FINAL:..  ERROR:..               └───────────┬────────────┘
                                                                                            │
                                                                              ┌─────────────┴────────────┐
                                                                              │  Google Cloud Speech v1  │
                                                                              │  StreamingRecognize      │
                                                                              └──────────────────────────┘
```

## 🚀 Quick Start (Docker)

The fastest way to get the entire system up and running (including the database) is using Docker Compose.

```bash
# From the root directory
docker compose up --build
```

*   **Frontend**: http://localhost:3000
*   **Backend API**: http://localhost:8080/api/v1
*   **Swagger UI**: http://localhost:8080/swagger-ui.html

---

## 🛠 Manual Setup

### Prerequisites
*   **Java 21** & **Maven**
*   **Node.js 20+** & **pnpm**
*   **Docker** (for PostgreSQL)
*   **Google Cloud Credentials** (required for `prod` profile speech-to-text)

### 1. Backend Setup (`voice-notes-api/voice-notes`)

1.  **Start Database**:
    ```bash
    cd voice-notes-api/voice-notes
    docker compose up -d
    ```
2.  **Configure Environment**:
    Set the `JWT_SECRET` environment variable (minimum 32 characters).
3.  **Run Application**:
    ```bash
    ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,mock-speech
    ```
    *Note: `mock-speech` profile allows testing without real Google Cloud calls.*

### 2. Frontend Setup (`voice-notes-web`)

1.  **Install Dependencies**:
    ```bash
    cd voice-notes-web
    pnpm install
    ```
2.  **Configure Environment**:
    Create a `.env.local` file based on `.env.example`.
3.  **Run Dev Server**:
    ```bash
    pnpm dev
    ```

---

## 📁 Project Structure

*   `voice-notes-api/voice-notes`: Spring Boot 3.5 application.
    *   `src/main/java/.../controller/speech`: WebSocket/STOMP handlers.
    *   `src/main/java/.../service/speech`: Speech session management and Google Cloud integration.
    *   `docs/websocket.md`: Detailed WebSocket protocol documentation.
*   `voice-notes-web`: Next.js 15 application.
    *   `src/hooks/use-speech-to-text.ts`: Core hook for Web Audio and WebSocket orchestration.
    *   `src/lib/audio`: AudioWorklet and MediaStream handling.
    *   `src/app/api/v1`: Next.js route handlers for cookie-based proxying.

## 🧪 Testing

### Backend
```bash
cd voice-notes-api/voice-notes
./mvnw verify
```

### Frontend
```bash
cd voice-notes-web
pnpm test    # Unit & Component tests
pnpm e2e     # Playwright E2E tests
```

---

## 📜 Documentation

*   [WebSocket Protocol](voice-notes-api/voice-notes/docs/websocket.md)
*   [API Reference (Swagger)](http://localhost:8080/swagger-ui.html) (when backend is running)
