# TravelPlanner

TravelPlanner is an Android app for planning trips, saving favorite destinations, and managing a simple Firebase-backed user profile. The project uses classic Android views and fragments with Firebase Authentication, Firebase Realtime Database, WorkManager, and AndroidX Navigation.

## Features

- Email/password registration and login with email verification
- Password reset flow
- Destination list with add, delete, favorite, and trip-planning actions
- Favorites screen backed by shared ViewModel state
- Profile screen loaded from Firebase Realtime Database
- Notification toggle in Settings with WorkManager-based scheduling

## Tech Stack

- Java
- Android SDK 36
- Gradle Kotlin DSL
- Firebase Authentication
- Firebase Realtime Database
- AndroidX Navigation
- AndroidX Lifecycle ViewModel
- RecyclerView
- WorkManager
- Material Components

## Project Structure

```text
app/
  src/main/java/com/example/travelplanner/
  src/main/res/
  google-services.json   <- local only, not committed by default
```

## Requirements

- Android Studio
- Android SDK Platform 36
- JDK 11 or newer
- A Firebase project if you want auth/database features to work

## Setup

1. Clone the repository.
2. Open the project in Android Studio.
3. Create your own Firebase project.
4. Enable:
   - Firebase Authentication with Email/Password
   - Firebase Realtime Database
5. Place your `google-services.json` file in `app/google-services.json`.
6. Sync Gradle and build the app.

## Build

From PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

If your `C:` drive is tight on space, use a project-local Gradle cache on `E:`:

```powershell
$env:GRADLE_USER_HOME='E:\AndroidProjects\.gradle-user'
.\gradlew.bat assembleDebug
```

## Test

```powershell
.\gradlew.bat testDebugUnitTest
```

## Notes

- The app currently stores destination/favorites state in-memory through a shared `ViewModel`.
- Firebase-related behavior depends on your own Firebase project and `google-services.json`.
- If you publish this repository publicly, keep your own Firebase config file out of source control unless you intentionally want it exposed.

## Verification

This project was verified locally with:

- `assembleDebug`
- `testDebugUnitTest`

## License

Add your preferred license before publishing publicly.
