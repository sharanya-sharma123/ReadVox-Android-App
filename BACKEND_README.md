# ReadVox – Backend Documentation

## 1. Overview
The ReadVox backend manages user authentication, profiles, scan history, user preferences, local storage and offline functionality.

## 2. Backend Architecture
The backend follows a repository-based architecture.

Main components:
- AuthRepository – Handles registration, login and logout.
- UserDataRepository – Manages user profiles and preferences.
- ScanHistoryRepository – Manages saved document scans.
- LocalScanRepository – Stores scans locally on the device.
- ReadVoxBackendController – Coordinates backend operations and UI state.

## 3. Authentication
Implemented features:
- User registration
- User login
- User logout
- Session management
- Profile creation and updates

## 4. Scan History Management
Implemented operations:
- Save extracted document text.
- Retrieve saved scans.
- Open scan details.
- Update saved document text.
- Delete saved scans.

## 5. Local Storage and Offline Support
- Saves scans locally when the user is signed out.
- Supports local scan retrieval and editing.
- Maintains local user preferences.
- Tracks synchronization status.

## 6. User Preferences
Manages:
- App language
- Speech language
- Speech speed
- Speech pitch

Preferences are stored locally and synchronized with remote storage when available.

## 7. Testing
Backend unit tests cover:
- Registration and login
- Logout and session handling
- Profile updates
- Preference storage and synchronization
- Scan save, open, update and delete
- Local scan storage

Run backend unit tests using:

./gradlew testDebugUnitTest

## 8. Build Verification
Build the Android debug APK using:

./gradlew assembleDebug
