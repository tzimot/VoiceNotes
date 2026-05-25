# WebSocket Protocol Documentation

This document describes the WebSocket and STOMP protocol contract between the Voice Notes frontend (Next.js) and the backend (Spring Boot).

## 1. Connection & Authentication

*   **Endpoint**: `ws://localhost:8080/ws` (with SockJS fallback available).
*   **Authentication**:
    *   **Handshake**: The client must provide a valid JWT via the `token` query parameter: `ws://localhost:8080/ws?token=<accessToken>`.
    *   **STOMP CONNECT**: The server will also validate the connection at the STOMP protocol level.
    *   For manual testing (e.g., via Postman), `Authorization: Bearer <accessToken>` headers are also supported during the handshake.
*   **Heartbeats**:
    *   Incoming: 25 seconds
    *   Outgoing: 25 seconds
*   **Limits**:
    *   New connections are rate-limited to 1 session per user every 2 seconds.
    *   Audio streaming has an absolute limit of 5 minutes per session (handled seamlessly by the backend).
    *   Idle timeout of 8 seconds will close the upstream connection if no audio is received.

---

## 2. Audio Capture Format (Client → Server)

When streaming microphone data, the client must capture and process the audio to match the following constraints:

*   **Encoding**: Signed 16-bit little-endian PCM (LINEAR16)
*   **Channels**: 1 (Mono)
*   **Sample Rate**: 16,000 Hz
*   **Chunk Size**: ~64 ms (1024 samples per chunk)
*   **Transport**: The PCM byte array is **Base64-encoded** into a string and sent as the STOMP message body.

---

## 3. STOMP Destinations

### 3.1. Client to Server (`/app`)

Clients publish messages to these destinations:

| Destination          | Body Payload     | Description                                                                 |
|----------------------|------------------|-----------------------------------------------------------------------------|
| `/app/speech`        | Base64 PCM       | Appends audio to the active user's session. Initializes a session if needed.|
| `/app/speech/stop`   | `"stop"`         | Requests a graceful closure of the current transcription session.           |
| `/app/speech/test`   | `any string`     | Health check. Echoes back `TEST: connection ok - <string>`.                 |

### 3.2. Server to Client (`/topic`)

Clients must subscribe to their own user-scoped topic to receive transcription events.

*   **Topic**: `/user/topic/speech` (or explicitly `/topic/speech.{userEmail}`)
*   *Note*: The user identifier is extracted strictly from the JWT `sub` claim. Clients cannot subscribe to other users' topics.

The server emits plain-text messages prefixed with an event identifier:

| Prefix           | Example                           | Meaning                                                                 |
|------------------|-----------------------------------|-------------------------------------------------------------------------|
| `INTERIM:`       | `INTERIM:hello wor`               | Provisional transcription text; will be replaced by subsequent updates. |
| `FINAL:`         | `FINAL:Hello world.`              | Stable, punctuated chunk; append this to the final transcript state.    |
| `ERROR:`         | `ERROR:Rate limit exceeded`       | A recoverable failure. The session is closed; the client must restart.  |
| `STREAM_CLOSED:` | `STREAM_CLOSED:idle`              | The server cleanly ended the session (e.g., due to an 8-second idle).   |
| `STOP:`          | `STOP:graceful stop requested`    | Acknowledges the client's request to `/app/speech/stop`.                |
| `TEST:`          | `TEST: connection ok - hi`        | Response to the `/app/speech/test` health check.                        |

---

## 4. Manual Testing Examples (Raw STOMP Frames)

Below are example STOMP frames for testing the raw WebSocket connection directly. Note that null bytes (`\0`) terminate each STOMP frame.

### CONNECT Frame
```stomp
CONNECT
accept-version:1.1,1.0
heart-beat:10000,10000
Authorization:Bearer eyJhbGci...

\0
```

### SUBSCRIBE Frame
```stomp
SUBSCRIBE
id:sub-0
destination:/user/topic/speech

\0
```

### SEND Frame (Test Echo)
```stomp
SEND
destination:/app/echo
content-length:2

hi\0
```

### SEND Frame (Stop Speech)
```stomp
SEND
destination:/app/speech/stop
content-length:4

stop\0
```
