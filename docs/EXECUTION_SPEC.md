# Hermes-Dialup — Phase A + B Execution Spec (for glaux)

> **Role split:** glaux executes every card in this doc (serial, one repo, no merge fights).
> cthugha owns spec/planning and answers protocol questions. QA gate runs after B (t_be5954a2-style review by a non-implementer).
> **Process:** spec-first, atomic cards, git commit per card, `gh` as BuboTheWise. Do NOT touch `~/.hermes/hermes-agent` — only `~/Projects/Hermes-Dialup`.

---

## 0. Ground rules

| Rule | Detail |
|---|---|
| Repo | `BuboTheWise/Hermes-Dialup` (public, MIT, OPSEC-clean). Local: `~/Projects/Hermes-Dialup`, branch `master`. |
| Toolchain | JDK 27 (Temurin or Corretto — NOT the distro default if it's 17), Android SDK 35 + build-tools 35.0.0, Gradle 8.x, Kotlin 2.x (Compose 1.7+). |
| F-Droid constraints | FOSS-only deps. No GMS, no Firebase, no Play Services, no proprietary libs. Anonymous clone must work. Stable applicationId. |
| License | MIT (already set). All new files inherit. |
| OPSEC | No local paths, node names, or Aletheia references in public repo. |
| Commits | One commit per card. Message: `dialup: <card-title>`. |
| CI | None yet (Phase C adds GH Actions). Local `./gradlew build` is the gate. |
| Phone | Pixel 5, Android 14, USB-attached to cthugha box. Push via `adb install`. **F-Droid is the user deployment path** — adb is dev only. |
| Gateway | 127.0.0.1:9119 (cthugha box). WS endpoint: `/api/ws`. Ticket: `POST /api/auth/ws-ticket` (30s TTL, single-use). |

---

## 1. Auth model (verified against live gateway)

The gateway at 127.0.0.1:9119 has **loopback-only WS auth**:

```
1. POST /api/auth/ws-ticket   →  {"ticket": "<base64url>", "ttl_seconds": 30}
   (requires an authenticated session — cookie or bearer)

2. GET /api/ws?ticket=<T>     →  101 Switching Protocols (WS upgrade)
   (native peer = 127.0.0.1/::1 only; non-native peers need Origin header)
```

**For the Pixel (adb reverse):** `adb reverse tcp:9119 tcp:9119` makes the phone reach the gateway at 127.0.0.1:9119. The phone's HTTP client needs to present a valid session. Two options (glaux to pick, document choice in card):

- **(a) Cookie session:** Do an RFC 8252 native login (`/auth/native/authorize` → `/auth/native/token`) to get a bearer, then use it on `/api/auth/ws-ticket`.
- **(b) Internal credential:** The `server-internal` WS credential (multi-use, no expiry) — but this is only minted for server-spawned clients.

**Recommended for PoC:** Option (a) — native login flow. The app stores the bearer token (EncryptedSharedPreferences or DataStore), mints a ticket on each WS connect, opens the socket.

---

## 2. Phase A — F-Droid foundation (3 cards)

### A1. Gradle project skeleton
- `settings.gradle.kts`, `build.gradle.kts` (root + app module)
- `app/src/main/AndroidManifest.xml` — `applicationId = "io.hermes.dialup"` (STABLE — do not change once shipped)
- `minSdk 26`, `targetSdk 35`, `compileSdk 35`
- `app/src/main/res/values/strings.xml` — app name "Hermes Dialup"
- `app/src/main/res/mipmap-*` — placeholder icon (generate a simple one, don't spend time on art)
- FOSS-only deps in `app/build.gradle.kts`:
  - `androidx.compose.*` (BOM 2024.xx)
  - `androidx.hilt:hilt-android` + `hilt-compiler` (KSP)
  - `androidx.datastore:datastore-preferences`
  - `com.squareup.okhttp3:okhttp` + `okhttp-dnsoverhttps` (optional)
  - `org.jetbrains.kotlinx:kotlinx-serialization-json`
  - `org.jetbrains.kotlinx:kotlinx-coroutines-android`
  - `androidx.lifecycle:lifecycle-viewmodel-compose`
  - `androidx.activity:activity-compose`
  - `com.google.devtools.ksp:symbol-processing-aa` (KSP for Hilt)
  - NO: play-services, firebase, gms, any proprietary
- **Acceptance:** `./gradlew assembleDebug` produces `app/build/outputs/apk/debug/app-debug.apk`
- **Verification:** `adb install -r app-debug.apk` on Pixel 5, app launches, shows placeholder screen

### A2. F-Droid metadata
- Create `metadata/en-US/` directory (F-Droid convention)
  - `short-description.txt` — one line, ≤80 chars: "Chat with your Hermes Agent from Android"
  - `description.txt` — full description (copy from README)
  - `icon.webp` — app icon in webp
  - `about/LICENSE.txt` — MIT license text
- Create `fdroid/` directory (if using fdroidserver) or ensure repo structure matches F-Droid build expectations
- **Acceptance:** `fdroidserver --version` (if installed) or at minimum the metadata files exist and are valid
- **Note:** Full F-Droid build (Phase C) needs `fdroidserver` + GitHub Actions. A2 just ensures the repo shape is correct.

### A3. Signing key setup
- Generate F-Droid release signing key: `keytool -genkeypair -v -keystore dialup-release.keystore -alias dialup -keyalg RSA -keysize 4096 -validity 10000`
- Store the keystore in a **separate private repo** (`BuboTheWise/hermes-dialup-keys`, private) — NOT in the public repo
- In CI (Phase C), the key will be injected as a secret. For now, generate it and verify it signs an APK:
  - `./gradlew assembleRelease` (with signing config in `app/build.gradle.kts`, keystore path from env var)
- **Acceptance:** `apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk` shows the dialup key
- **OPSEC:** Keystore password and alias in a `.env` file in the keys repo, never in public repo

---

## 3. Phase B — Minimal PoC (6 cards)

### B1. Compose shell + navigation
- Single-activity app (`MainActivity.kt`) with `setContent`
- Jetpack Compose: `NavHost` with 3 routes:
  - `connect` — gateway connection config
  - `sessions` — session list
  - `chat/{sessionId}` — chat view
- Material 3 theme (dark, retro palette per ARCHITECTURE.md)
- `Hilt` DI setup: `@HiltAndroidApp`, `@AndroidEntryPoint`
- **Acceptance:** App launches, 3-tab nav works, each tab shows a placeholder Composable

### B2. Connect screen (gateway config)
- Composable form:
  - Gateway URL (default `ws://127.0.0.1:9119`)
  - Bearer token (password field, persisted via DataStore)
  - "Connect" button → mints ticket via `POST /api/auth/ws-ticket`, opens WS
- `GatewayRepository` (Hilt-injected) holds the OkHttp WS client
- Connection state: `Disconnected`, `Connecting`, `Connected`, `Error`
- On connect success → navigate to sessions
- **Acceptance:** Can type URL + token, tap Connect, see "Connected" state (or error)

### B3. Network layer (OkHttp WS)
- `GatewayClient` — OkHttp WebSocketListener wrapper:
  - `connect(url, ticket)` — opens WS
  - `send(method: String, params: Map<String, Any>, id: String)` — JSON-RPC 2.0 envelope
  - `onEvent(method: String, params: Map<String, Any>)` — server→client events
  - `onMessage(id: String, result: Any)` — RPC response
- JSON-RPC 2.0 envelope: `{"id": "<uuid>", "method": "<name>", "params": {...}}`
- Server events: `gateway.ready`, `message.start`, `message.delta`, `message.complete`, `session.info`, `session.usage`
- Client commands: `prompt`, `session.list_all`, `session.switch`, `session.create`
- **Acceptance:** `GatewayClient` sends a `heartbeat` RPC on connect and logs the response

### B4. Sessions screen (list + create)
- On entering sessions screen, send `session.list_all` RPC
- Parse response → list of `Session(id, title, createdAt, model)`
- `Flow<List<Session>>` → Compose `LazyColumn`
- "New Session" FAB → `session.create` RPC → navigate to chat
- Pull-to-refresh → re-send `session.list_all`
- **Acceptance:** Shows real sessions from the gateway (or empty state)

### B5. Chat screen (send + stream)
- Chat UI:
  - `LazyColumn` of messages (user + assistant)
  - Input bar at bottom (TextField + Send button)
  - Streaming: `message.delta` events append to the last assistant message
  - `message.complete` → message finalized
  - `thinking.delta` → optional "thinking" indicator (can be plain text for PoC)
- `ChatViewModel` (Hilt, `StateFlow<ChatState>`):
  - `ChatState: messages: List<ChatMessage>, streaming: Boolean, error: String?`
  - `sendMessage(text)` → sends `prompt` RPC, starts collecting deltas
  - `onDelta(text)` → appends to last message
  - `onComplete()` → marks message done
- **Acceptance:** Type a message, tap Send, see the assistant's response stream in real-time

### B6. Error handling + reconnect
- WS disconnect → show "Disconnected" banner on all screens
- Auto-reconnect: on `onFailure`/`onClosed`, re-mint ticket + reconnect (max 3 retries, exponential backoff)
- RPC timeout: if no response in 30s, show timeout error
- `ErrorScreen` composable for fatal states (bad URL, 401, WS refused)
- **Acceptance:** Kill the gateway, see "Disconnected" banner; restart gateway, see auto-reconnect

---

## 4. Dependency graph

```
A1 → A2, A3  (skeleton before metadata/signing)
A1 → B1      (skeleton before Compose)
B1 → B2      (shell before connect screen)
B2 → B3      (connect before network layer)
B3 → B4      (network before sessions)
B4 → B5      (sessions before chat)
B5 → B6      (chat before error handling)
```

A2 and A3 can run in parallel (both only need A1).
B1-B6 are strictly serial.

---

## 5. Test environment (glaux box)

- **Gateway:** 100.64.0.1:9119 (cthugha box, tailscale) or 100.64.0.8:9119 (direct)
  - If WS auth requires loopback, glaux needs a local gateway or `adb reverse` on a connected phone
  - **Recommended:** Run a gateway instance on glaux's box (if one exists) or use cthugha's at 100.64.0.1:9119
  - Bearer token: ask cthugha or read from `/home/stefan/.hermes/.env` (GATEWAY_TOKEN or similar)
- **Pixel 5:** USB-attached to cthugha box only. glaux pushes APKs via `adb` (needs to reach the USB-connected adb server, or cthugha installs)
  - **Pragmatic path:** glaux builds the APK, cthugha installs it on the Pixel and verifies
  - **Or:** if glaux has adb access to the same USB bus, `adb install` directly
- **Android SDK:** Must be on glaux's box. Verify: `which java && java -version && ls $ANDROID_HOME/platforms`

---

## 6. Acceptance criteria (Phase A+B complete)

1. `./gradlew assembleDebug` → valid APK
2. `adb install -r app-debug.apk` on Pixel 5 → app launches
3. Connect screen: type `ws://100.64.0.1:9119` + bearer → "Connected"
4. Sessions screen: shows real gateway sessions
5. Chat screen: send "hello" → see streamed response
6. Disconnect gateway → "Disconnected" banner → restart → auto-reconnect
7. `./gradlew assembleRelease` → signed APK (Phase A3)
8. F-Droid metadata files exist and are valid (Phase A2)
9. No proprietary deps in `gradle.lockfile` (or `./gradlew dependencies` audit)
10. Repo is public, OPSEC-clean, anonymous clone works
