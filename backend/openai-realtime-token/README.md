# FoXus AI Coach 2.0 — OpenAI Realtime Ephemeral Token Backend

FoXus uses WebRTC (`https://api.openai.com/v1/realtime/calls`) directly from Android for sub-second Hindi/English/Hinglish speech-to-speech conversations.

Because the master `OPENAI_API_KEY` (`sk-...`) must **never** live inside the APK, the Android app fetches a 10-minute ephemeral credential (`ek_...`) from this tiny HTTPS endpoint before opening a WebRTC PeerConnection.

## Required Environment Variables

- `OPENAI_API_KEY` — Your OpenAI API key with Realtime API access (`gpt-realtime-2.1` / `gpt-realtime`).
- `GOOGLE_APPLICATION_CREDENTIALS` — (Automatic on Firebase Cloud Functions / Cloud Run) Firebase Admin SDK credentials for project `gen-lang-client-0634175235`.

## Quick Deployment Options

### Option A: Google Cloud Run / Render / Railway
1. Set `OPENAI_API_KEY=sk-...` in service environment variables.
2. Deploy `backend/openai-realtime-token` (`npm install && npm start`).
3. Copy your HTTPS endpoint URL (e.g., `https://your-service.run.app/realtime/session`).

### Option B: Connect to FoXus App (No APK Rebuild Needed!)
Store your deployed URL in Firestore document `app_config/realtime_voice`:
```json
{
  "tokenEndpointUrl": "https://your-service.run.app/realtime/session",
  "model": "gpt-realtime-2.1",
  "voice": "marin"
}
```
Or pass it at build time via `gradle.properties` / `-POPENAI_REALTIME_TOKEN_URL=https://...`.
