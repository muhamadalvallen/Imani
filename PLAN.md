# Īmānī — Product & Development Plan

> **Purpose:** This is the single source of truth for the MVP scope, product decisions, architecture, milestones, and acceptance criteria. Read this before making product or code changes.
>
> **Project status:** Starter scaffold / UI prototype. The screens are currently demo-driven; Room persistence and cloud synchronization are not yet wired end-to-end.
>
> **Last updated:** 2026-12-03

## 1. Product vision

**Īmānī (إيماني)** is a personal Islamic companion that helps its user:

1. **Practice** — maintain personal worship habits and record activities.
2. **Understand** — learn Islam through curated, referenced learning materials.
3. **Improve** — reflect privately and review personal development over time.

The product should feel calm, trustworthy, private, and useful in everyday life. It must support learning and habit-building without judging the user's faith or assigning a spiritual score.

### Product principles

- **Personal-first:** Build for one primary user and their real daily workflow. Do not add social/community features to the MVP.
- **Local-first:** Core features must work without an internet connection. Room is the source of truth for app screens.
- **User-controlled:** Worship activities, targets, reminders, and cloud sync are under the user's control.
- **Source-aware:** Religious learning content must show traceable references. Do not fabricate citations, hadith wording, authenticity grades, scholarly opinions, or rulings.
- **Private by default:** Journal content is private. Cloud sync must be opt-in and clearly explained.
- **Simple before clever:** Prefer a working, testable implementation over abstraction or feature breadth.

## 2. Locked product decisions

| Area | Decision |
|---|---|
| Name | Īmānī (إيماني) |
| Primary user | Personal use / myself first |
| Product direction | Hybrid: worship companion + Islamic learning + reflection |
| Platform | Android first; native Android app |
| Visual direction | Modern Islamic: modern, minimal, calm, subtle Islamic identity |
| Storage | Hybrid, local-first with optional cloud synchronization |
| Learning experience | Both structured learning paths and free exploration |
| Worship tracking | Custom activities and configurable tracking types |
| Learning content | Curated content with sources and review metadata |

Treat these decisions as stable. Do not change them without the user's explicit approval.

## 3. MVP scope

The MVP consists of the following six deliverables:

### 3.1 Home dashboard

- Show a friendly greeting and date.
- Show a daily inspiration card only when verified content is available; otherwise show a neutral placeholder state.
- Show a concise worship summary from local records.
- Show the user's continue-learning item / latest learning progress.
- Provide an entry point to today's reflection.
- Never invent today's prayer status or learning progress.

### 3.2 Worship tracker

- Include a built-in five-daily-prayer tracking section.
- Allow the user to create, view, edit, archive, and delete custom activities.
- Support tracking types: `CHECKLIST`, `COUNTER`, `QUANTITY`, `DURATION`, and `NOTE`.
- Allow category, unit, optional target, frequency, and optional reminder configuration.
- Store dated activity logs and display a history view.
- Distinguish **not recorded** from **not performed**. Do not infer that an activity was missed just because no log exists.
- Allow logs to be edited or removed.

### 3.3 Learning library

- Provide categories such as Aqidah, Fiqih, Akhlak, Al-Qur'an, Hadis, and Sirah.
- Support both learning paths (ordered lessons) and free exploration (browse/search/filter).
- Provide a lesson detail page with title, category, body, reading progress, bookmarks, notes, and references.
- Each published lesson must have source metadata. Demo content must be clearly labelled as sample content and must not be presented as verified religious guidance.
- Do not add AI-generated religious answers or a fatwa/chatbot feature to the MVP.

### 3.4 Reflection journal

- Create, view, edit, and delete journal entries.
- Support free-form writing and optional reflection prompts.
- Support entry date and optional link to a learning lesson.
- Keep journal content private and out of analytics/logcat/crash messages.
- Do not make journaling mandatory or attach a spiritual score to entries.

### 3.5 Local database

- Use Room as the source of truth for persistent feature data.
- Use DataStore for small preferences (theme, reminders, user preferences).
- Use stable UUIDs for records that may sync.
- Include Room schema export and explicit migrations for released schema changes.
- Use repositories between ViewModels and data sources; UI code must not access DAOs directly.

### 3.6 Cloud sync

- Use Firebase Authentication and Cloud Firestore after local features are working.
- Cloud sync is optional and must be initiated/confirmed by the user.
- Sync only the user's own records under a UID-scoped path, e.g. `/users/{uid}/...`.
- Room remains the source of truth for UI; Firestore is the remote copy.
- Use an outbox/sync-queue pattern and WorkManager for retryable background work.
- Handle create, update, delete, sign-out, offline operation, retry, and conflict cases.
- Include a way to disconnect sync and delete cloud data/account data where supported.
- Do not claim sync is complete until Security Rules and multi-state sync tests pass.

## 4. Explicitly out of scope for MVP

Do not implement these unless the user approves a scope change:

- Social feed, friends, community, messaging, leaderboards, or public profiles.
- AI religious assistant, generated fatwas, or unsupervised AI interpretation of Qur'an/hadith.
- Automatic prayer-time calculation, Qibla compass, full Qur'an reader, audio recitation, or live streaming.
- Subscription, ads, payment, or monetization.
- Multi-platform iOS/web clients.
- Complex admin CMS. Curated lessons may initially be bundled as local JSON/content files.
- Streak pressure, shame-based notifications, faith scores, or ranking users by worship activity.

## 5. UX and visual direction

### Brand direction

- Primary: Deep Forest Green `#183F33`
- Background: Warm Ivory `#F5F1E7`
- Secondary: Sage Green `#A9BCA9`
- Accent: Muted Gold `#C7AA75`
- Text: Charcoal `#29312D`

Use semantic colors for success, warning, and error states. Do not use accent colors as decoration everywhere.

### Navigation

Five top-level destinations:

1. Home
2. Worship
3. Learn
4. Reflect
5. More

Keep bottom navigation consistent. Use clear page titles, accessible touch targets, readable contrast, and comfortable spacing. Support system light/dark preference or an explicit theme setting when scheduled in the backlog.

### UX rules

- Show loading, empty, error, and offline states intentionally.
- Confirm destructive operations such as deleting journal entries or activities.
- Keep common worship logging actions quick.
- Do not show fake progress, sample user data, or hard-coded dates in production UI.
- Use Indonesian as the initial UI language unless the user later decides otherwise. Arabic text must use an Arabic-capable font and correct text direction.

## 6. Technical baseline

Use the versions already pinned in `gradle/libs.versions.toml`. Do not casually upgrade dependencies as part of an unrelated feature.

| Concern | Current choice |
|---|---|
| Language | Kotlin |
| Android UI | Jetpack Compose + Material 3 |
| Navigation | Navigation Compose |
| Architecture | MVVM + Repository Pattern; unidirectional UI state |
| Local database | Room / SQLite |
| Preferences | Preferences DataStore |
| Background work | WorkManager |
| Cloud | Firebase Authentication + Cloud Firestore |
| DI | Start with simple constructor/provider wiring; add Hilt only if complexity justifies it |
| Tests | JUnit, AndroidX test, Compose UI tests |

Current project baseline (as scaffolded):

- Application ID / namespace: `id.imani.app`
- `minSdk`: 26
- `compileSdk` / `targetSdk`: 37
- JDK: 17
- Android Gradle Plugin: 9.5.3
- Gradle wrapper: 9.6.0
- Kotlin: 2.4.10
- Compose BOM: 2026.11.01
- Room: 2.8.5
- Navigation Compose: 2.10.2
- DataStore: 1.3.0
- WorkManager: 2.12.0
- Firebase BoM: 35.2.0

If Gradle sync/build fails, capture the exact error first. Do not fix it by randomly upgrading several plugins or libraries. Verify compatibility and change only what is necessary.

## 7. Architecture and data flow

Expected direction:

`Compose Screen → ViewModel → Use Case (when useful) → Repository → Room / Firebase`

Rules:

- A screen observes UI state from its ViewModel (typically `StateFlow`).
- ViewModels must not depend directly on Room DAO or Firebase SDK classes.
- Repositories coordinate local and remote sources.
- Room is authoritative for app UI state.
- Firebase must not be read directly by composables.
- Keep domain rules out of composables.
- Prefer immutable UI state and explicit user actions.
- Avoid premature abstractions; introduce a use case when it clarifies reusable business logic.

### Initial data model

Expected entities (adjust fields only when justified by implementation):

- `Activity`: user-defined activity metadata, tracking type, unit, target, schedule/frequency, timestamps, archive/delete state.
- `ActivityLog`: activity ID, recorded date/time, value, optional note, timestamps, sync metadata.
- `Lesson`: content ID, title, category, body, content version, publication/review state.
- `LearningPath`: path metadata and ordering of lessons.
- `LessonProgress`: lesson ID, read/completion state, updated time.
- `SourceReference`: lesson ID, source type, title, reference locator, URL/edition where applicable, reviewer/review metadata.
- `Bookmark`: content type and content ID, created time.
- `Reflection`: entry ID, date, title, body, optional linked lesson ID, timestamps.
- `SyncQueue`: record type/ID, operation, payload or payload reference, retry state, timestamps.

All user-owned synced entities need a stable UUID and owner UID association at the sync boundary. Avoid storing secrets or authentication tokens in Room or sync payloads.

### Sync design requirements

Before implementing sync, write down and test:

- How the outbox records create/update/delete operations.
- How records are marked synced and how failed operations retry.
- How delete tombstones prevent deleted records from reappearing.
- How duplicate delivery is made idempotent.
- How conflicts are resolved when the local and remote record both changed.
- How sign-out stops user-scoped sync and prevents data leakage between accounts.
- How sync opt-in, disconnect, export, and deletion are communicated to the user.

Do not implement a simplistic sync loop that can overwrite newer data without a documented rule.

## 8. Milestones and task checklist

Work one small task at a time. Keep this checklist updated after each completed milestone. Do not mark a task complete unless its acceptance criteria are met.

### M0 — Repository and build baseline

- [ ] Open the project in Android Studio and complete Gradle sync.
- [ ] Run `:app:assembleDebug` successfully.
- [ ] Run available unit tests.
- [ ] Record Android Studio, JDK, SDK, and build results in README.
- [ ] Fix compile/build issues before adding new features.

**Acceptance:** A clean debug build can be produced from a fresh checkout using the documented setup steps.

### M1 — UI prototype and navigation

- [ ] Verify five destinations and back/navigation behavior.
- [ ] Replace hard-coded dates with current device date/time and locale-aware formatting.
- [ ] Add intentional empty/loading/error states.
- [ ] Verify small-screen scrolling and system insets.
- [ ] Verify text contrast, touch target sizes, and Arabic rendering.
- [ ] Keep demo content clearly identifiable as placeholder content.

**Acceptance:** All five screens can be navigated on an emulator; no key content is clipped; sample data is not mistaken for real user data.

### M2 — Worship tracker persistence

- [ ] Add repository and ViewModel for activities.
- [ ] Implement create/edit/archive/delete custom activities.
- [ ] Implement the five-prayer tracker as a built-in activity group.
- [ ] Implement the five tracking types and input validation.
- [ ] Persist dated logs in Room.
- [ ] Implement log edit/delete and activity history.
- [ ] Add DAO/repository/ViewModel tests for core rules.

**Acceptance:** Data remains after app restart; every tracking type can be recorded and edited; missing logs are displayed as unrecorded, not automatically missed.

### M3 — Learning library

- [ ] Define a versioned local content format (e.g. JSON).
- [ ] Add categories and curated sample lessons with traceable references.
- [ ] Implement learning path list and ordered lesson navigation.
- [ ] Implement explore/search/filter.
- [ ] Implement lesson detail and source display.
- [ ] Implement bookmarks, notes, and reading progress.
- [ ] Add tests for content parsing and progress persistence.

**Acceptance:** Lessons work offline; each published lesson displays its references; sample/demo material is clearly labelled until reviewed.

### M4 — Reflection journal

- [ ] Implement journal list and date grouping.
- [ ] Implement create/edit/delete journal entries.
- [ ] Add optional prompts and optional lesson linking.
- [ ] Add explicit confirmation for destructive actions.
- [ ] Ensure journal text is excluded from logs and analytics.
- [ ] Add repository/ViewModel tests.

**Acceptance:** Journal entries persist locally, can be edited/deleted, and remain private in normal app diagnostics.

### M5 — Home dashboard integration

- [ ] Read worship summary from repositories.
- [ ] Read continue-learning state from repositories.
- [ ] Show only verified daily inspiration or a neutral fallback.
- [ ] Link dashboard cards to relevant screens.
- [ ] Add empty states for a new user with no records.

**Acceptance:** Dashboard reflects actual local records and works offline; no demo values appear as real statistics.

### M6 — Cloud sync and account lifecycle

- [ ] Create Firebase project and configure app registration.
- [ ] Implement opt-in sign-in/authentication flow.
- [ ] Implement Firestore data source and UID-scoped Security Rules.
- [ ] Implement sync outbox and WorkManager worker.
- [ ] Implement idempotent retry and delete tombstones.
- [ ] Define, implement, and test a conflict resolution policy.
- [ ] Handle sign-out, sync pause, disconnect, and cloud deletion.
- [ ] Test airplane mode, reconnect, duplicate jobs, app restart, and account switching.

**Acceptance:** Only the authenticated owner can access their remote data; offline changes eventually sync without duplication or silent data loss; sync is opt-in and its state is visible to the user.

### M7 — MVP quality and release readiness

- [ ] Test fresh install, upgrade, offline launch, and app restart.
- [ ] Test destructive actions and data recovery behavior.
- [ ] Test accessibility, font scaling, contrast, and dark mode if included.
- [ ] Review religious content and references before release.
- [ ] Review privacy copy, cloud opt-in, account deletion, and data deletion.
- [ ] Update README with build, configuration, and limitations.

**Acceptance:** All MVP features work as specified, critical tests pass, content references have been reviewed, and privacy behavior is documented.

## 9. Vibecoding workflow

Use this loop with an AI coding assistant:

1. Ask the assistant to read `AGENTS.md`, `PLAN.md`, `README.md`, and the relevant source files.
2. Give it **one task ID** from the milestone checklist, not the entire roadmap.
3. Ask it to inspect existing code before editing and explain a short implementation plan.
4. Let it implement only that task. It must not silently expand scope or replace the architecture.
5. Ask it to run the narrowest relevant tests/build checks and report exact outcomes.
6. Review the diff yourself, run the app, and decide whether the acceptance criteria are met.
7. Only then mark the task complete in this plan and move to the next task.

### Suggested prompt template

```text
Read AGENTS.md and PLAN.md first. We are working on task [TASK ID] only.
Inspect the existing implementation before changing anything. Summarize the current state,
propose a small implementation plan, then make the smallest coherent code change that
satisfies the task's acceptance criteria. Do not add out-of-scope features or upgrade
unrelated dependencies. Run relevant tests/build checks and report what passed, what failed,
and any manual checks I should perform. Do not mark the task complete unless its acceptance
criteria are actually met. Update PLAN.md only after the implementation and checks are done.
```

## 10. Definition of done for every task

A task is done only when:

- The requested behavior is implemented, not merely represented by static UI.
- Loading, empty, error, and offline behavior are considered where relevant.
- Relevant tests are added or updated.
- The app builds and relevant tests pass, or the exact blocker is documented.
- No unrelated dependencies, architecture, or product scope were changed.
- No real personal data, secrets, credentials, or unverified religious claims are committed.
- The task checklist and README are updated when needed.

## 11. Known current limitations

At the time of this plan:

- Existing screens are a Compose UI prototype with sample/demo data.
- Worship and journal screens are not yet connected to Room persistence.
- Learning content is placeholder/sample content, not a verified knowledge library.
- Firebase dependencies and a sync boundary exist, but Firebase app configuration, authentication, Firestore implementation, Security Rules, and WorkManager sync are not complete.
- A successful local Gradle build has not yet been confirmed in the environment where this starter was generated. M0 must verify this on the user's Android Studio setup.
