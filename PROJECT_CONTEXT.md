# FoXus — Project Context

> This file is the handoff document for the FoXus Android app.
> It exists so any developer or AI assistant can pick up work without needing the
> previous chat history. Keep it updated when architecture, build process, or
> product rules change.

Last updated: 2026-12-23

---

## 1. Identity

| Item | Value |
|---|---|
| Product name (user-facing) | **FoXus** |
| Legacy internal name | FocusForest |
| Application ID | `com.aistudio.focusforest.urlfep` |
| Kotlin namespace | `com.example` |
| Version | `versionCode 25` / `versionName 1.0.25` |
| minSdk / targetSdk / compileSdk | 24 / 36 / 36.1 |
| Language / UI | Kotlin + Jetpack Compose (Material 3) |
| Architecture | Single-module native Android app, MVVM + Repository, offline-first |
| Owner | Lakshay Kumar (`lakshaykumar734@gmail.com`) |

The package name and `com.example` namespace are legacy. They are deliberately
kept so existing installs update in place and Firebase/Play configuration keeps
working. Do **not** rename them without a full migration plan.

---

## 2. What the app is

FoXus is a focus/productivity app with a gamified forest:

- **Focus sessions** — timer with phone-placement calibration (accelerometer +
  gyroscope + camera) and a motion guard that detects pickups.
- **Forest** — procedurally drawn trees that grow across 5 stages from session
  minutes; wither if a session is interrupted.
- **Tree collection** — 16 species. One default free tree, the rest unlocked by
  code, Play purchase, or special achievements.
- **App blocking** — Accessibility service blocks distracting apps, YouTube
  Shorts, selected channels, and adult content during strict sessions.
- **Planner** — study subjects, chapters, exams, tasks, schedules.
- **Stats / history** — sessions, streaks, daily stats, achievements.
- **AI Coach** — Gemini via Firebase AI Logic, with Firebase App Check.
- **Group study** — shared focus rooms synced through Firestore.
- **Flow Sanctuary** — ambient/deep-focus mode.
- **Pro** — subscription paywall (Play Billing / Razorpay / direct UPI).
- **Owner admin** — hidden admin screen for the app owner to grant Pro, manage
  UPI claims, pricing config, audit logs.

Bottom navigation (5 items): **Forest, Focus, Blocks, Plan, Stats**.
Profile is a separate dock item. Sub-screens open over the shell:
Tree Collection, AI Coach, Sanctuary, Group Study, Pro Paywall, Owner Admin,
Achievements & Rewards, Cinematic Intro.

---

## 3. Source layout

```
app/src/main/java/com/example/
  ai/            Firebase AI Logic / Gemini coach, App Check initializer, planner tools
  audio/         Sound feedback + ambient audio
  auth/          FirebaseAuthManager (Google / email / anonymous)
  billing/       PlayBillingManager (Play Billing v7)
  blocking/      Accessibility service, shield activity, blocker prefs (Pro flag lives here)
  camera/        Placement camera
  data/
    local/       Room database, DAOs, entities, DataStoreManager
    repository/  FocusRepositoryImpl
    sync/        CloudSyncManager, FirestoreCloudSyncManager, GroupStudyManager,
                 AdminFirestoreRepository (owner config, UPI claims, entitlements)
  domain/        Models, tree catalog + growth engine, unlock codes, admin policy
  lock/          Device admin + strict focus lock
  notifications/ Reminders, alarm receiver, UPI notification listener
  placement/     Movement detection
  presentation/  Screens, MainViewModel, navigation
  sensors/       Orientation sensor manager
  service/       Focus foreground service
  timer/         TimerEngine
  ui/theme/      Color, Type, Theme, LiquidGlassComponents, brand icons
```

---

## 4. Build & release

### Local build (verified working)

JDK 17 is required. Verified path on this machine:

```
C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot
```

Android SDK:

```
C:\Users\Lakshay Kumar\AppData\Local\Android\Sdk
```

Gradle wrapper: `9.3.1` · AGP `9.1.1` · Kotlin `2.2.10` · Compose BOM `2024.09.00`.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
.\gradlew.bat bundleRelease
```

Or build all three deliverables with the helper script:

```powershell
.\scripts\build-all.ps1
```

### The three deliverables (this is the expected release ritual)

| Artifact | Source | Copied to |
|---|---|---|
| `FoXus-Latest-Debug.apk` | `app/build/outputs/apk/debug/app-debug.apk` | `FoXus/builds/` |
| `FoXus-Latest-Release.apk` | `app/build/outputs/apk/release/app-release.apk` | `FoXus/builds/` |
| `FoXus-Latest-Release.aab` | `app/build/outputs/bundle/release/app-release.aab` | `FoXus/builds/` |

The release APK is the one to hand to users for smooth day-to-day use.
Debug APKs include debug-only Compose tooling and are heavier.

### Important signing fact

`my-upload-key.jks` does **not** exist in this copy of the project. The release
build config therefore falls back to `debug.keystore`. The last generated
`FoXus-Latest-Release.apk` is signed with `CN=Android Debug`
(SHA-256 `ab7a772648a17e9e63f0dfcfd55c3e72a8fcad40c8554414495bcc5f6a7b3417`).

Consequences:
- Sideloading and direct distribution work fine.
- Google Play uploads will be rejected unless signed with the Play upload key
  (or Play App Signing is configured with the matching key).
- Updating an install that was signed with a different key will fail with
  `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.

If Play distribution is intended, supply `my-upload-key.jks` and set
`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`.

### Optimization status

`release` currently has `isMinifyEnabled = false` and `isCrunchPngs = false`.
The release build is leaner than debug only because debug-only dependencies are
excluded. It is **not** R8/ProGuard-optimized. Enabling R8 requires a tested
`proguard-rules.pro` pass because Firebase, Room, Moshi, and Razorpay use
reflection.

### CI

`.github/workflows/build-apk.yml` builds only the **debug** APK on push to
`main` and generates a throwaway `debug.keystore`. It does not produce release
APKs or AABs.

---

## 5. Authentication

- Provider: **Firebase Authentication** (project `gen-lang-client-0634175235`).
- Google Sign-In: **Credential Manager** (`GetGoogleIdOption` with
  `filterByAuthorizedAccounts = false`, plus `GetSignInWithGoogleOption`
  fallback and a web OAuth fallback via `OAuthProvider("google.com")`).
- The Google server client ID is read from the generated
  `R.string.default_web_client_id` (from `app/google-services.json`,
  client type 3: `615135660291-o4ql6muh4a8mfk7pnmdl3vhkqlh058n1`).
- Also supported: email/password sign-in and sign-up, and anonymous sign-in.
- Session/profile mirrored into DataStore (`auth_uid`, `auth_email`, etc.).
- `public/assets` does not contain a WebView app; auth is fully native.

**Gotcha:** Google Sign-In requires the app's SHA-1/SHA-256 to be registered on
the Android OAuth client in Firebase/Google Cloud. Debug SHA-1 seen in app
error text: `B5:EC:7A:49:23:4C:ED:CE:26:E5:A3:9B:...`.

---

## 6. Backend & storage

### Local (source of truth when offline)
- **Room** database `FocusForestDatabase`: sessions, trees, daily stats,
  achievements, block rules, schedules, focus groups, study subjects/chapters/
  exams/tasks, AI coach messages, forest progress.
- **DataStore** preferences: settings, profile, onboarding flags, authenticated
  user cache, cloud-sync metadata.
- Tree ownership: `owned_trees` string set (default: `tree_default`) and
  `active_tree_id`.

### Cloud (Firestore)
```
users/{uid}
  (profile fields, proUnlocked)
  sessions/{id}
  trees/{id}
  dailyStats/{id}
  achievements/{id}
  planner/{doc}
entitlements/{uid}         -> authoritative Pro entitlement
app_config/billing         -> UPI id, Razorpay key/link, pricing labels, email
admins/{uid}               -> server-provisioned admin role
admin_sessions/{uid}
admin_audit_logs/{logId}
```

- `CloudSyncManager` orchestrates push/pull; `FirestoreCloudSyncManager` does
  the batched Firestore work.
- `GroupStudyManager` handles shared focus rooms (`focus_groups`).
- There are **no** `firestore.rules` / `firestore.indexes.json` files in the
  repo. The rules are generated as a string by
  `domain/admin/OwnerAdminPolicy.kt` for the owner to paste into the Firebase
  console manually.

### AI
- Firebase AI Logic (Gemini) with App Check.
- Release: Play Integrity. Debug: Debug App Check provider, token stored in
  SharedPreferences and shown in-app for registration in the Firebase console.
- AI features fail on sideloaded release builds if Play Integrity does not
  recognize the signing certificate.

---

## 7. Monetization

### Play Billing v7 product IDs (`billing/PlayBillingManager.kt`)

Subscriptions:
- `foxus_pro_yearly`
- `foxus_pro_monthly`

One-time:
- `foxus_pro_sanctuary`
- `foxus_peacock_vip`
- `foxus_all_trees_bundle`

Entitlement effects (`FocusForestApp.onCreate`):
- Yearly / monthly / sanctuary -> `BlockerPrefsStore.setProUnlocked(true, productId)`
- Peacock VIP -> unlock `tree_peacock`
- All Trees bundle -> unlock every tree in `TreeCatalog.ALL_TREES`

Restore Purchases and purchase acknowledgement are implemented. The code never
fabricates a purchase if a product is missing from Play Console.

### Other payment paths (paywall screen)
1. **Direct UPI intent** (default on this owner build) — opens installed UPI
   apps, user pays, then submits a UTR/transaction ID. An owner-side notification
   listener / admin screen matches and approves the claim.
2. **Razorpay SDK** — enabled when `app_config/billing.razorpayKeyId` is set.
3. **Payment link** — enabled when `razorpayPaymentLink` is set.
4. **Play Billing** — always offered as the store-compliant path.

Pro flag is stored in `BlockerPrefsStore` (`is_pro_unlocked`) and mirrored to
`entitlements/{uid}` in Firestore. Owner can grant/transfer/revoke Pro from
`OwnerAdminScreen`.

### FoXus Voucher (single-use timed recharge & custom codes)

A 5th paywall option: **FoXus Voucher**, shown directly below **Google Play
Billing** in the "Choose Payment Method" dialog and also as a gold "Have a FoXus
Voucher?" card on the paywall.

- **Formats:**
  - Auto-generated batch codes: 16 chars `FOXU-XXXX-XXXX-XXXX` (prefix `FOXU`, ambiguous `I/O/0/1` excluded from random body).
  - Admin custom codes: any uppercase alphanumeric code >= 4 chars (e.g. `MYSTIC10` or `LAKSH-DLSDD-2455`), preserving hyphens in `displayCode`, with configurable PRO duration (`durationDays`: `1..3650`).
- **Auto Batch Split:** Owner **Generate 50 Codes** creates up to 50 single-use codes split into **25 × 1 Month (30 days) PRO** and **25 × 15 Days PRO**.
- **Redeem & Single-Use Deactivation:** Paywall -> FoXus Voucher -> enter code -> **Unlock PRO**. A Firestore transaction atomically flips `isRedeemed = true` and `isActive = false`, preventing reuse forever. Locally and in `users/{uid}` + `entitlements/{uid}`, timed PRO stores `proExpiresAtMs` and `proDurationDays` and expires automatically after `durationDays`.
- **Dynamic Admin Delegation:** Owners can promote or revoke any email address via `admin_emails/{emailLower}`; `isOwner()` in Firestore rules checks `.lower()` email normalization + `admins/{uid}` + `admin_emails/{emailLower}` live.
- **Collections:** `foxus_vouchers/{CODE}`, `foxus_voucher_redemptions/{CODE}`, and `admin_emails/{emailLower}`.
- Code lives in `domain/voucher/FoxusVoucher.kt`, store in `data/sync/FoxusVoucherRepository.kt`, RBAC/rules in `domain/admin/OwnerAdminPolicy.kt` & `data/sync/AdminFirestoreRepository.kt`.

**Deployment requirement:** the updated voucher and `admin_emails` rules are part of `OwnerAdminPolicy.buildFirestoreSecurityRules()`. The owner must copy those rules from Admin Console and publish them in the Firebase console for live server enforcement.

### Individual trees
- Main path is **unlock codes** redeemed in Tree Collection, or Play IAP for the
  peacock / all-trees bundle.
- **Known issue:** `ProductionUnlockCodeService` is not actually server-side.
  Codes are hardcoded in the APK, and the "redeemed" flag is in-memory only, so
  it resets on every app restart. Comments claim server authority but no network
  call exists. This is both a security and a double-redemption problem and must
  be fixed before selling codes.

---

## 8. Design system

- Theme: Stitch-aligned deep obsidian-emerald glassmorphism (`#020803` base via
  `FoxusObsidianBackdrop` / `EmeraldAmbientBackdrop` with top/bottom emerald
  radial washes and two non-blocking drifting blurred green glow orbs).
  - Backdrop canvas `#020803`, surface `#050D08`, elevated `#07140D`, card `#0B1C12`.
  - Primary accent electric emerald `#8DEB75`, bright variant `#7BE362`.
  - Text: `#F5F7F4` primary, `#A4AF9C` muted, `#707A69` subtle; major headlines use
    vertical white-to-silver linear gradients (`GradientHeadlineText`,
    `GradientSplitHeadline`) with bold + regular split typography.
  - Gold `#F6D448` for Pro; amber banners for warnings.
  - Hairline glass borders (`#193223`, `#254833`), soft green aura, rounded "pill" surfaces.
- Shared components live in `ui/theme/LiquidGlassComponents.kt`
  (backdrop, glass cards, pills, dashed slots, progress rings, dock nav).
- Type: Global Material 3 typography uses `inter.ttf` (`InterFontFamily`) with tight
  negative headline tracking across display/headline/title/body/label styles (while
  retaining `plus_jakarta_sans.ttf` alias compatibility, plus `doto.ttf` for tiny
  technical labels).
- Visual identity: cinematic intro, custom procedural tree art
  (`SpeciesTreeRenderer`, `ProceduralTreeGrowthCanvas`), brand icons drawn in
  Compose (`AppBrandIcons.kt`), confetti-style celebrations.
- All UI copy is hardcoded in Kotlin. `res/values/strings.xml` contains only
  `app_name` and the accessibility service description, so there is no
  localization layer today.

---

## 9. Known gaps and risks

1. **Release is signed with the debug key** and there is no upload keystore in
   the project. Blocks Play distribution and cross-key updates.
2. **R8 & ARM ABI Optimization Enabled (`release`)**: Release builds now enable
   `isMinifyEnabled = true`, `isShrinkResources = true`, `isCrunchPngs = true`, and
   `abiFilters += listOf("arm64-v8a", "armeabi-v7a")` (`app/proguard-rules.pro`
   retains WebRTC JNI, Room, Firestore, Razorpay, Play Billing). Release APK
   shrank from ~70.6 MB to ~27.3 MB.
3. **Unlock codes are client-side and reusable** (see §7). Do not sell codes
   until this moves behind Firestore/Auth with atomic redemption.
4. **No version control in this folder.** There is no `.git` anywhere up the
   tree. Changes can only be recovered from copies/APKs. Initializing a repo is
   strongly recommended before any refactor.
5. **No Firestore rules/index files in repo.** Rules exist only as a string
   constant for manual pasting, so they can drift from the deployed rules.
6. **`com.example` namespace** with Firebase/Google config tied to the legacy
   `com.aistudio.focusforest.urlfep` package. Renaming is high-risk.
7. **Firebase config is checked into the repo** (`app/google-services.json`,
   `.env.example`), including API keys. Normal for Android, but the OAuth client
   is restricted by package + SHA-1, so new signing keys must be registered.
8. **CI only builds debug.** No automated release/AAB artifact.
9. **Huge files:** `MainViewModel.kt` (~107 KB), `StudyPlannerScreen.kt`
   (~100 KB), `OwnerAdminScreen.kt` (~81 KB). High merge/regression risk; changes
   should be surgical.
10. `FocusForest` naming remains internally (class names, DB name, project
    name). User-facing label is FoXus. Cosmetic only.

---

## 10. Rules for future work

- Preserve the package ID, Firebase project, auth flow, Room schema, Firestore
  paths, tree ownership model, and the emerald glass design language.
- Do not fabricate purchases, Pro entitlements, or Tree ownership. Entitlements
  must come from verified billing, Firestore, or the owner admin flow.
- No AI-generated placeholder art in the production UI unless explicitly asked.
- Keep the three-artifact build ritual: debug APK, release APK, release AAB,
  copied into `FoXus/builds/` with the `FoXus-Latest-*` names.
- Verify with `assembleDebug` (and ideally `assembleRelease`) before handing
  back an APK.
- Prefer additive, surgical edits in the giant Compose files.
- Keep this file updated when behavior or architecture changes.

---

## 11. Open questions (fill in as they are answered)

- Distribution target: Google Play, direct APK, or both?
- Where is the upload keystore (or should release stay debug-signed for
  sideloading)?
- Should unlock codes move to a real server-side collection?
- Is R8/minification wanted (needs a tested keep-rules pass)?
- Which UI/theme preferences are not yet visible in code?

---

## 12. Recent Upgrade Notes (Focus Studio, Stamp Book, Ekuu Cutouts & AI Coach Fix)

- **Ekuu AI Coach (`ai/AppCheckInitializer.kt`, `ai/FocusAiCoachService.kt`)**:
  Replaced nonexistent model IDs (`gemini-3.8-flash`, `gemini-4-hydrogen`, etc.) with live Gemini models (`gemini-2.5-flash`, `gemini-2.0-flash`, `gemini-2.5-flash-lite`), restricted `PlayIntegrityAppCheckProviderFactory` to genuine `com.android.vending` installs so sideloaded release APKs do not trigger 401/403 App Check rejections under Unenforced enforcement, and added an OkHttp Gemini Developer REST SSE fallback.
- **Transparent Ekuu Mascot Poses**: Extracted alpha-matted transparent PNGs (`ekuu_cutout_idle.png`, `ekuu_cutout_block.png`, `ekuu_cutout_pro_2x.png`, `ekuu_coach_avatar.png`) rendered unclipped across Focus, Blocking Shield (`BlockingShieldActivity.kt`), Paywall (`FoXusProPaywallScreen.kt`), Onboarding, AI Coach, Profile PRO card, and Notifications.
- **Focus Studio & Audio (`domain/focus/FocusThemeCatalog.kt`, `presentation/focus/FocusOverlays.kt`, `audio/SoundFeedbackManager.kt`)**: Added 9 ambient Focus wallpapers (Free + PRO preview/apply), Free + Science-Backed PRO music tracks (Lofi Beats, Cafe Jazz, Pink/White/Brown Noise, 40Hz Binaural Music & Birdsong), tactile tap/collect/stamp chime SFX, and Pause -> Stop / Resume bar.
- **Session Save, Time-Collect & Stamp Book (`data/local/StampBookStore.kt`, `presentation/stamps/StampBookFlow.kt`, `SessionCompletedDialog.kt`, `ForestHomeScreen.kt`)**: Added reflection Save sheet (title/notes/tag/Productive toggle), Home `+Xm` Time-Collect animation overlay, background-threaded CameraX desk stamp capture with `ResolutionSelector` (`~1280x960`) and `LruCache` thumbnails, color filter & border/borderless editor, animated `My Stamps` physical notebook, zoomable `StampFullImageDetailDialog` photo lightbox, crisp `PlusJakartaSansFontFamily` note typography, and full cloud sync of stamps + compressed JPEGs (`users/{uid}/stamps/{id}`) across reinstalls.
- **Persistent Cloud Forest Reset (`MainViewModel.kt`, `DataStoreManager.kt`, `CloudSyncModels.kt`, `FirestoreCloudSyncManager.kt`)**: `clearAllUserData()` records `forestResetAtMs` in DataStore & Firestore and prunes stale `trees`/`sessions`/`daily_stats` docs so reset trees stay cleared after uninstall/reinstall while preserving Stamps & Pro state.
- **Live Focus AI Tutor & Voice 2.0 (`domain/tutor/StudyCurriculumCatalog.kt`, `presentation/focus/LiveSessionTutorSheet.kt`, `presentation/ai/EkuuLiveVoiceOverlay.kt`, `presentation/admin/OwnerAdminScreen.kt`)**: Track-isolated (`JEE`, `NEET`, `CUET`, `CBSE` Class 9–12 + Commerce/Science/Arts streams) curriculum divided by official Books before Chapters (including Economics Book 1 Macroeconomics & Book 2 Indian Economic Development), instant zero-loading illustrated `VisualStudyInfographicPage` notes, interactive quizzes & doubt solver, plus pearlescent white-and-emerald voice-reactive `GreenWhiteVoiceWaveOrb`.
- **Stitch Post-Login Academic Onboarding & Reliable In-Place OTA (`presentation/onboarding/StitchAcademicOnboarding.kt`, `data/sync/AdminFirestoreRepository.kt`, `MainScreen.kt`, `SettingsScreen.kt`)**: Multi-screen Stitch academic track onboarding (`NEET`/`JEE`/`CBSE`/`CUET`, Class 9–12 rotary dial, Class 11–12 stream selector) responsive across smartphones and tablets, Firestore cloud persistence across reinstalls, active Settings `"Check for App Updates"`, Android 8+ `canRequestPackageInstalls()` check, and Google Drive virus-scan HTML confirm bypass for large APKs.

