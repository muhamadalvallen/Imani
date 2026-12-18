# Īmānī — Android starter project

Īmānī is a personal Islamic companion app. This repository is the first Android implementation: a navigable Jetpack Compose UI prototype, a Room database foundation, and an interface boundary for future cloud sync.

## AI-assisted development workflow

This project is intended to be developed incrementally with an AI coding assistant (vibecoding). Before making changes, the assistant should read:

- `AGENTS.md` — instructions and guardrails for coding agents.
- `PLAN.md` — product scope, architecture, milestone checklist, and acceptance criteria.

Work on one task ID at a time from `PLAN.md`, review the diff, and verify the app before moving to the next task.

## Current implementation status

### Implemented in this starter
- Five bottom-navigation destinations: Home, Worship, Learn, Reflect, and More.
- Modern Islamic design tokens (forest green, warm ivory, sage, muted gold).
- Responsive, scrollable Compose screens with sample content.
- Learn category filtering and title search in the prototype UI.
- Room entities and DAOs for worship activities/logs, reflections, lessons, bookmarks, source references, and a pending-sync queue.
- Room database singleton and DataStore preferences entry point.
- Cloud sync interface boundary and Firebase dependencies declared for the next phase.

### Not implemented yet
- UI-to-DAO wiring and CRUD persistence. The current screen content is demo data and does not persist.
- Firebase project initialization, sign-in UI, Firestore adapter, Security Rules, or actual synchronization.
- Background worker that drains the sync queue.
- Production Islamic content. Any text currently shown in the UI is placeholder/demo material and needs source review before release.

## Tech stack

| Part | Technology |
|---|---|
| Android build | Android Gradle Plugin 9.5.3, Gradle 9.6.0, JDK 17 |
| Language | Kotlin 2.4.10 (AGP built-in Kotlin support) |
| UI | Jetpack Compose, Material 3, Compose BOM 2026.11.01 |
| Navigation | Navigation Compose 2.10.2 |
| Local database | Room 2.8.5 + KSP 2.3.4 |
| Preferences | Preferences DataStore 1.3.0 |
| Background work | WorkManager 2.12.0 |
| Cloud (planned) | Firebase Auth + Cloud Firestore, Firebase BoM 35.2.0 |

## Open in Android Studio

1. Install Android Studio Rabbit 2 (2026.2.2) or a compatible release that supports AGP 9.5.x, Android SDK Platform 37, and JDK 17.
2. Extract this project folder.
3. In Android Studio, choose **Open** and select the `Imani-Android` folder.
4. Set **Gradle JDK** to JDK 17 under Android Studio settings if it is not selected automatically.
5. Allow Gradle to sync and install Android SDK Platform 37 when prompted.
6. Run the `app` configuration on an emulator or Android device with Android 8.0 (API 26) or newer.

The `gradlew` launchers in this starter bootstrap Gradle 9.6.0 into the local Gradle user cache. They download the official Gradle distribution on first use; a network connection is needed for the first build and dependency resolution.

### Windows

Open PowerShell in the project folder and run:

```powershell
.\gradlew.bat :app:assembleDebug
```

To install on a connected device/emulator:

```powershell
.\gradlew.bat :app:installDebug
```

### macOS / Linux

```bash
chmod +x ./gradlew
./gradlew :app:assembleDebug
```

## Firebase setup (later phase)

Firebase SDK dependencies are declared, but the project does not yet apply the Google Services Gradle plugin or initialize Firebase. This avoids a build failure before a Firebase project is connected.

When cloud sync work begins:
1. Create an Android app in Firebase with package name `id.imani.app`.
2. Download `google-services.json` and place it in `app/` (do not commit it if the repository policy treats it as private configuration).
3. Apply the `com.google.gms.google-services` plugin in `app/build.gradle.kts`.
4. Implement Firebase Authentication and the `CloudSyncDataSource` adapter.
5. Write Firestore Security Rules so every user can access only their own `/users/{uid}/...` data.
6. Add and test a WorkManager worker that sends pending `SyncQueueEntity` records.

Do not upload journal content or other personal records until account isolation, deletion, conflict handling, and opt-in sync behavior have been tested.

## Data and privacy notes

- Room is intended to be the source of truth for app screens; Firestore will be a cloud copy, not a competing UI data source.
- `allowBackup` is set to `false` for this starter so private journal data is not silently included in Android Auto Backup before the backup policy is decided.
- Sync queue payloads must never contain passwords, authentication tokens, or other secrets.
- Add Room migrations and export the generated schema before shipping database updates.
- Curated religious content must include traceable references and should be checked by a qualified reviewer. Demo text in the prototype is not a content library.

## Project structure

```text
Imani-Android/
├── app/
│   └── src/main/java/id/imani/app/
│       ├── data/
│       │   ├── local/       # Room DB, entities, DAOs, DataStore
│       │   ├── remote/      # Cloud sync interface
│       │   └── repository/  # Repository implementations (next phase)
│       ├── sync/            # WorkManager sync worker (next phase)
│       └── ui/
│           ├── components/
│           ├── navigation/
│           ├── screens/
│           └── theme/
├── gradle/libs.versions.toml
├── build.gradle.kts
└── settings.gradle.kts
```
