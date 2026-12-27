# ReadVox – Android Application for OCR and Text-to-Speech

ReadVox is an Android application designed to improve document accessibility through Optical Character Recognition (OCR) and Text-to-Speech (TTS), backed by Firebase Authentication and Cloud Firestore with offline-first caching.

## Features
- PDF text extraction (PDFBox Android)
- On-device OCR text recognition (Google ML Kit)
- Text-to-Speech conversion with playback, speed, pitch, and language controls
- Multi-language app interface (English, Hindi, Tamil, Telugu, Malayalam, Kannada, French, Spanish, German, Japanese)
- **Backend (Firebase Auth + Cloud Firestore):**
  - Email/password registration, login, logout, persistent sessions, email verification links, and password reset emails
  - View and edit user profile (name synced across Auth and Firestore)
  - Save, list, open, edit, and delete OCR/extracted text scan history
  - Save and restore app language, speech language, speech speed, voice pitch, font size, auto-OCR, and dark mode
  - Offline support via Firestore persistent disk cache (`100 MB`) and local `SharedPreferences` preferences cache, with explicit online/offline/pending-sync indicators

## Architecture
- **UI:** Jetpack Compose + Material 3 (`ui/screens/`, `ui/components/`, `ui/theme/`)
- **Navigation:** Sealed route graph in `ui/navigation/Screen.kt`, hosted in `MainActivity.kt`
- **State controller:** `ui/state/ReadVoxBackendController.kt` exposes `StateFlow<BackendUiState>` and coordinates repositories, connectivity, and local caching
- **Data layer (`data/`):**
  - `FirebaseRuntime.kt` – safe Firebase initialization and Firestore persistent cache setup (never crashes or fakes data if `google-services.json` is absent)
  - `AuthRepository.kt` – `FirebaseAuthRepository` implementing email/password auth, verification refresh (with forced ID token refresh), password reset, and display name updates
  - `UserDataRepository.kt` – `FirestoreUserDataRepository` for user profiles and preferences with Firestore snapshot metadata (`isFromCache`, `hasPendingWrites`)
  - `ScanHistoryRepository.kt` – `FirestoreScanHistoryRepository` for atomic batched writes/updates/deletes of scans and UTF-8 byte-bounded text chunks
  - `TextChunker.kt` – splits extracted text into `<= 700,000` UTF-8 byte chunks (max 20 chunks / ~14 MB total) so every document stays safely below Firestore's `1 MiB` document size limit, including multi-byte Indic and CJK scripts
  - `LocalPreferencesStore.kt` – local cache for offline/logged-out persistence of language, speed, pitch, font size, auto-OCR, and dark mode
  - `ConnectivityMonitor.kt` – `ConnectivityManager` callback exposing `StateFlow<Boolean>`
  - `RecentDocsRepository.kt` – existing local PDF recent-document history (SAF URIs)

## Firestore Data Model
All data is scoped strictly per authenticated user (`request.auth.uid == uid`).

```text
users/{uid}
  displayName: string        (1..80 chars)
  email: string              (must match auth token email)
  emailVerified: bool        (must match auth token email_verified)
  createdAt: timestamp
  updatedAt: timestamp

users/{uid}/preferences/app
  appLanguageTag: string     (1..20 chars, e.g. "en", "hi", "ta")
  speechLanguageTag: string  (1..35 chars, e.g. "en-US", "hi-IN")
  speechSpeed: number        (0.5..2.5)
  speechPitch: number        (0.5..2.0)
  fontSizeSp: int            (12..24)
  autoOcrEnabled: bool
  darkMode: bool
  updatedAt: timestamp

users/{uid}/scans/{scanId}
  title: string              (1..200 chars)
  sourceType: string         ("PDF_TEXT" | "PDF_OCR" | "IMAGE_OCR" | "CAMERA_OCR")
  pageCount: int             (>= 1)
  previewText: string        (<= 1,600 UTF-8 bytes)
  charCount: int             (>= 0)
  totalSizeBytes: int        (0..14,000,000)
  chunkCount: int            (1..20)
  createdAt: timestamp
  updatedAt: timestamp

users/{uid}/scans/{scanId}/chunks/{chunkId}   (chunkId = "0".."19")
  index: int                 (0..19, must match chunkId)
  text: string               (<= 700,000 UTF-8 bytes)
  byteLength: int            (0..700,000)
```

> **Note on Firebase Storage:** Cloud Storage for Firebase requires the Blaze (pay-as-you-go) plan with a linked billing account. ReadVox intentionally stores only extracted OCR text and metadata in Cloud Firestore so the project stays on the free Spark plan. Original PDFs/images remain on the user's device.

## Offline & Sync Behavior
- **Preferences:** Saved immediately to local `SharedPreferences` and applied to the TTS engine across restarts, even when signed out or offline. When signed in, changes sync to `users/{uid}/preferences/app` (labeled `Synced`, `Pending sync`, `Offline cache`, `Local only`, or `Sync failed`). If a newly signed-in account has no cloud preferences document yet, local preferences seed it automatically.
- **Scan History & Profile:** Firestore's persistent cache serves cached reads immediately when offline and queues writes/updates/deletes for automatic sync upon reconnection.
- **Auth Actions:** Sign-in, registration, password reset emails, and verification link checks require an active internet connection.

## Firebase Setup (Required Before Cloud Features Work)
1. Go to the [Firebase Console](https://console.firebase.google.com/) and create a project (Spark free plan is sufficient).
2. Add an **Android app** with package name:
   `com.example.readvox`
3. Download **`google-services.json`** and place it at:
   `app/google-services.json`
   *(This file is listed in `.gitignore` and must never be committed.)*
4. Enable **Authentication → Sign-in method → Email/Password**.
5. Create a **Cloud Firestore** database (Production mode).
6. Deploy the security rules and indexes in this repo using the Firebase CLI:
   ```bash
   npm install -g firebase-tools
   firebase login
   firebase use --add
   firebase deploy --only firestore:rules,firestore:indexes
   ```
7. *(Optional)* Run the Firebase Local Emulator Suite to test rules and flows locally:
   ```bash
   firebase emulators:start --only auth,firestore
   ```

> `app/build.gradle.kts` applies the `com.google.gms.google-services` plugin automatically when `app/google-services.json` is present. Without it, the app still builds and runs local PDF/OCR/TTS features, and account/cloud screens explicitly prompt you to finish Firebase setup.

## Technologies Used
- Kotlin `2.2.10`
- Android Studio / AGP `9.5.3` (`minSdk = 24`, `targetSdk = 37`, `compileSdk = 37`)
- Jetpack Compose & Material 3
- Firebase BoM `35.3.0` (`firebase-auth`, `firebase-firestore`)
- Google Services Gradle Plugin `4.6.0`
- Google ML Kit Text Recognition
- PDFBox Android
- Android TextToSpeech

## Build & Run
1. Install Android Studio / Android SDK and ensure `local.properties` points to your SDK (`sdk.dir=...`) or set `ANDROID_HOME`.
2. Add `app/google-services.json` (see Firebase Setup above).
3. Run build, unit tests, and lint:
   ```bash
   bash gradlew assembleDebug testDebugUnitTest lint
   ```
   *(Use `./gradlew` if the executable bit is set on your machine.)*

## Version
1.0.0
