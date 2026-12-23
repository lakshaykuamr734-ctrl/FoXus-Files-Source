# AGENTS.md — FoXus

Read `PROJECT_CONTEXT.md` first. It is the authoritative handoff document.

## Hard facts
- Native Android: Kotlin + Jetpack Compose (Material 3), single `:app` module.
- applicationId: `com.aistudio.focusforest.urlfep` · namespace: `com.example`
- versionCode 22 · versionName 1.0.21 · minSdk 24 · compile/target SDK 36 (36.1)
- JDK 17: `C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot`
- Android SDK: `C:\Users\Lakshay Kumar\AppData\Local\Android\Sdk`
- Gradle 9.3.1 wrapper, AGP 9.1.1, Kotlin 2.2.10

## Build
```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-17.0.21.103-hotspot"
.\gradlew.bat assembleDebug
.\gradlew.bat assembleRelease
.\gradlew.bat bundleRelease
```
Or `.\scripts\build-all.ps1` which copies the three deliverables into
`FoXus/builds/`:

- `FoXus-Latest-Debug.apk`
- `FoXus-Latest-Release.apk`
- `FoXus-Latest-Release.aab`

## Do not break
- Package ID, Firebase project, Room schema, DataStore keys, Firestore paths.
- Google Sign-In via Credential Manager and the existing auth states.
- Tree ownership (`owned_trees`), growth engine, procedural tree art.
- The obsidian/emerald glass design system (`ui/theme/`).
- Existing Pro granting paths: Play Billing, Razorpay, UPI claim + owner admin.
- FoXus Voucher redemption: must stay single-use via a Firestore transaction in
  `data/sync/FoxusVoucherRepository.kt`; never add hardcoded voucher codes.

## Rules
- Never fake purchases or unlock entitlements.
- No placeholder/lorem/stock imagery in shipped UI unless asked.
- Surgical edits only in the huge files (`MainViewModel.kt`,
  `StudyPlannerScreen.kt`, `OwnerAdminScreen.kt`).
- Verify a build before delivering an APK/AAB.
- Update `PROJECT_CONTEXT.md` when architecture or product rules change.

## Voucher feature (quick facts)
- Files: `domain/voucher/FoxusVoucher.kt`,
  `data/sync/FoxusVoucherRepository.kt`.
- Collections: `foxus_vouchers/{CODE}`, `foxus_voucher_redemptions/{CODE}`.
- Owner generates up to 50 codes from Admin Console -> Approvals & Billing.
- Firestore rules for vouchers live in
  `OwnerAdminPolicy.buildFirestoreSecurityRules()`; they must be re-published by
  the owner in the Firebase console or redemption is denied.

## Current known issues
- Release APK is debug-signed (no `my-upload-key.jks`); not Play-uploadable.
- R8/minify is disabled.
- Unlock codes are hardcoded client-side and the redeemed flag resets on restart.
- No git repository in this copy.
