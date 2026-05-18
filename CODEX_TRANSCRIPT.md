# Codex Development Transcript

This is a clean transcript-style summary of how I used Codex while building the Eulerity Today-Only Todo App. It focuses on app development, debugging, implementation, review, and testing.

## 1. Project Context Given to Codex

I gave Codex the requirements for the Eulerity Today-Only Todo App. The main requirements were:

- Build the app in Kotlin.
- Use Jetpack Compose.
- Use minimum SDK API 28.
- Keep the app fully offline.
- Do not add network requests.
- Do not add authentication.
- Do not add future task scheduling.
- Do not add complex settings screens.
- Tasks belong to today only.
- Previous-day tasks should not show on the main screen.
- The daily reset should happen without manual cleanup or background cleanup jobs.

The main product idea I repeated throughout the process was that the app only cares about today.

## 2. Working Rules Given to Codex

I gave Codex a step-by-step workflow so changes stayed controlled:

- Inspect before changing files.
- Explain the issue or implementation plan first.
- Wait for my approval before implementation.
- Modify only necessary files.
- Run Gradle build/tests after changes.
- Self-review before commits.
- Avoid unrelated refactors.
- Keep the app simple and demo-ready.

This helped keep the project from growing beyond the take-home requirements.

## 3. Phase 1 — Project Setup

Codex first inspected the existing Android project setup, including the package name, Gradle files, Compose setup, dependencies, and Hilt setup.

The package was changed to:

```text
com.christianrincon.todayonlytodo
```

The minimum SDK API 28 requirement was confirmed. Room, Hilt, KSP, Lifecycle, and Coroutines dependencies were added. A Hilt `Application` class was also added and registered.

Codex helped initialize the GitHub repo and push the setup work.

During setup, we ran into a JDK/JVM target mismatch. Codex helped debug that problem, and the fix was to use JDK 17 and JVM target 17. I also made sure a machine-specific JDK path was not committed.

## 4. Phase 2 — Room Data Layer

Codex helped implement the Room data layer:

- `TaskEntity`
- `TaskDao`
- `AppDatabase`
- `TaskRepository`
- `DatabaseModule`

The key field added to each task was:

```kotlin
createdDateEpochDay: Long
```

This labels which calendar day a task belongs to. The DAO query filters by `createdDateEpochDay`, so only tasks for the requested day are returned.

The DAO returns `Flow<List<TaskEntity>>` so Room can emit updates automatically when task data changes.

A major design point was that old tasks are hidden by query filtering. They are not automatically deleted when the day changes.

## 5. Phase 3 — Domain Logic + ViewModel

Codex helped add:

- `ClockProvider`
- `SystemClockProvider`
- `ClockModule`
- `TaskViewModel`

The ViewModel uses `ClockProvider` instead of calling `LocalDate.now()` directly. This keeps date logic testable.

The ViewModel exposes today's tasks as `StateFlow`. It also implements:

- `addTask()`, which trims input and ignores blank titles.
- `toggleComplete()`, which updates the completion state.

The today-only behavior is controlled by `todayEpochDay`, which comes from the injected `ClockProvider`.

## 6. Phase 4 — Compose UI

Codex helped add the Compose UI:

- `TaskListScreen`
- `TaskItem`
- `AddTaskDialog`
- `MainActivity` wiring to show `TaskListScreen`

The screen uses `hiltViewModel()` to get the ViewModel and `collectAsStateWithLifecycle()` to observe tasks safely from Compose.

The UI supports:

- Adding tasks.
- Showing an empty state.
- Showing today's task list.
- Checking and unchecking tasks.
- Persisting tasks through Room.

The UI does not show `createdDateEpochDay`. No future dates, settings, authentication, network code, or WorkManager were added.

## 7. Phase 5 — Delete Actions and UI Polish

Codex helped add a few user-controlled improvements:

- Newest tasks show first by ordering tasks with `id DESC`.
- Single-task delete was added.
- Clear Today was added with a confirmation dialog.
- Clear Today deletes only tasks for today's epoch day.

Later, Codex helped add small optional UI polish:

- Haptic feedback for meaningful actions.
- Completed task animation.
- Verification that the app already follows system light/dark mode.

Notifications and previous expired todos were considered, but I decided to skip them. They would add more permission, scheduling, UI, or navigation complexity, and the final app was stronger by staying focused on the today-only workflow.

## 8. Phase 6 — Automated Testing

Codex helped add automated tests for the important behavior.

DAO tests were added with in-memory Room. ViewModel tests were added with a fake `ClockProvider`. A `MainDispatcherRule` was added for coroutine testing.

The tests covered:

- Today filtering.
- Hiding yesterday's tasks.
- Newest-first ordering.
- Updating completion state.
- Deleting one task.
- Clearing today's tasks only.
- Adding a task.
- Rejecting blank task titles.
- Toggling completion.

The local unit tests passed. The debug build passed. The connected Android tests passed on a Pixel_9 AVD.

## 9. Examples of Pushback / Clarifications

- I clarified that day reset should happen through query filtering, not WorkManager or cleanup jobs.
- I clarified that `createdDateEpochDay` should not be shown in the UI.
- I clarified that `LocalDate.now()` should stay inside `SystemClockProvider`, not `TaskViewModel`.
- I clarified that Clear Today should delete only today's tasks.
- I decided not to commit a machine-specific JDK path.
- I decided not to add notifications because of permission and scheduling complexity.
- I decided not to add a dark-mode toggle because the app already follows system theme and Eulerity said no complex settings screens.

## 10. Build/Test Verification

Manual testing passed.

The following Gradle commands passed:

```bash
./gradlew :app:testDebugUnitTest
```

```bash
./gradlew :app:assembleDebug
```

```bash
./gradlew :app:connectedDebugAndroidTest
```

The connected Android tests passed on a Pixel_9 AVD.
