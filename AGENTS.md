# Instructions for AI Coding Agents

Before editing this repository, read `PLAN.md` and `README.md`.

## How to work

- Treat `PLAN.md` as the source of truth for product scope, technical decisions, milestones, and acceptance criteria.
- Work on one milestone task at a time. Do not implement multiple unrelated features in one change.
- Inspect the existing implementation before editing. Preserve existing working behavior unless the task requires changing it.
- Prefer small, reviewable changes over broad rewrites.
- Explain the files you intend to change before making a multi-file or architectural change.
- Do not ask the user to repeat decisions already documented in `PLAN.md`.
- If requirements conflict or a change would expand MVP scope, explain the conflict and ask before proceeding.

## Engineering rules

- Use Kotlin, Jetpack Compose, Material 3, Room, DataStore, and the pinned dependency catalog unless a verified compatibility issue requires a change.
- Keep UI composables focused on rendering and user interaction. Do not put database queries or Firebase calls in composables.
- Use ViewModels for screen state and repositories for data access.
- Register shared database, DataStore, and repositories in `AppContainer` (initialized by `ImaniApplication`) instead of creating per-screen singletons.
- Use one consistent `ViewModelProvider.Factory` pattern reading from `ImaniApplication.container` across screens.
- Room is the source of truth for app UI. Firebase is the optional remote copy.
- Keep data flow predictable and state immutable where practical.
- Use stable IDs for persisted records. For daily `ActivityLogEntity` rows, use `ActivityLogEntity.dailyId(activityId, logDate)` with ISO-8601 `yyyy-MM-dd` dates. Handle date/time and time zones deliberately.
- Add Room migrations and schema updates when changing persistent entities.
- Add tests for business rules, repository behavior, and data transformations.
- Do not add dependencies for functionality that can be implemented cleanly with the current stack.
- Do not upgrade unrelated libraries or Gradle plugins as a side effect of a feature task.
- Never claim a build or test passed unless the command was actually run and its result was successful.

## Product and content guardrails

- Keep MVP personal-first. Do not introduce social feeds, leaderboards, ads, subscriptions, or community features.
- Do not assign a score/rank to the user's faith or shame the user for unrecorded worship.
- Distinguish "not recorded" from "not performed".
- Treat religious content as reference material, not an opportunity to invent rulings.
- Never fabricate Qur'an references, hadith wording, hadith authenticity grades, scholarly quotations, or citations.
- Mark unreviewed material as sample/draft content. A lesson is not publishable as verified content until references and review metadata are present.
- Do not add an AI fatwa or religious-answering feature to the MVP.

## Privacy and sync guardrails

- Journal entries are private user data. Do not print their content to logs, analytics, or crash reports.
- Cloud sync must be opt-in and clearly described to the user.
- Scope remote reads/writes to the authenticated user's UID and enforce this in Firestore Security Rules.
- Never store passwords, tokens, or secrets in Room, source code, or sync payloads.
- Handle sign-out/account switching so one user's data is never shown under another user's session.
- Do not implement destructive remote sync until delete tombstones, idempotency, retries, and conflict behavior are defined and tested.

## Before finishing a task

1. Run relevant tests and the narrowest meaningful build command.
2. Report exact commands and outcomes. Mention anything you could not run.
3. Summarize changed files and behavior.
4. List required manual checks for the user.
5. Update the corresponding checklist in `PLAN.md` only if acceptance criteria have been met.
