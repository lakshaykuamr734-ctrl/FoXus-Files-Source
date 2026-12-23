import express from 'express';
import admin from 'firebase-admin';

// Initialize Firebase Admin for verifying FoXus Firebase Auth ID tokens (project gen-lang-client-0634175235)
if (!admin.apps.length) {
  admin.initializeApp();
}

const app = express();
app.use(express.json({ limit: '64kb' }));

const ALLOWED_MODELS = new Set(['gpt-realtime-2.1', 'gpt-realtime-2.1-mini', 'gpt-realtime']);
const ALLOWED_VOICES = new Set(['marin', 'shimmer', 'alloy', 'coral', 'sage']);

app.get('/health', (_req, res) => {
  res.json({ ok: true, service: 'foxus-realtime-voice-token' });
});

app.post('/realtime/session', async (req, res) => {
  try {
    const apiKey = process.env.OPENAI_API_KEY;
    if (!apiKey) {
      return res.status(500).json({ error: 'Server missing OPENAI_API_KEY environment variable.' });
    }

    const authHeader = req.headers.authorization || '';
    const idToken = authHeader.startsWith('Bearer ') ? authHeader.slice(7).trim() : '';
    if (!idToken) {
      return res.status(401).json({ error: 'Missing Firebase Auth Bearer token.' });
    }

    const decoded = await admin.auth().verifyIdToken(idToken);
    const reqModel = ALLOWED_MODELS.has(req.body?.model) ? req.body.model : 'gpt-realtime-2.1';
    const reqVoice = ALLOWED_VOICES.has(req.body?.voice) ? req.body.voice : 'marin';

    const upstream = await fetch('https://api.openai.com/v1/realtime/client_secrets', {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${apiKey}`,
        'Content-Type': 'application/json',
        'OpenAI-Safety-Identifier': decoded.uid.slice(0, 64),
      },
      body: JSON.stringify({
        session: {
          type: 'realtime',
          model: reqModel,
          audio: {
            output: {
              voice: reqVoice,
            },
          },
        },
        expires_after: {
          anchor: 'created_at',
          seconds: 600,
        },
      }),
    });

    const data = await upstream.json();
    if (!upstream.ok) {
      const msg = data?.error?.message || `OpenAI returned HTTP ${upstream.status}`;
      return res.status(upstream.status).json({ error: msg });
    }

    // OpenAI returns value (`ek_...`) under data.value or data.client_secret.value depending on revision
    const secret = data?.value || data?.client_secret?.value || data?.client_secret;
    const expiresAt = data?.expires_at || data?.client_secret?.expires_at || Math.floor(Date.now() / 1000) + 600;
    if (!secret || typeof secret !== 'string') {
      return res.status(502).json({ error: 'Invalid ephemeral token payload from OpenAI.' });
    }

    return res.json({
      client_secret: secret,
      expires_at: expiresAt,
      model: reqModel,
      voice: reqVoice,
    });
  } catch (err) {
    console.error('[RealtimeToken] Error:', err?.message || err);
    return res.status(401).json({ error: 'Authentication or token minting failed.' });
  }
});

const port = process.env.PORT || 8080;
app.listen(port, () => {
  console.log(`FoXus Realtime token service listening on port ${port}`);
});
