# AI Usage Log

## Overview

I used AI tools heavily during this project, but I did not accept changes blindly. I used AI for planning, implementation guidance, debugging, code review, testing, and documentation.

My workflow was step by step. Before making changes, I usually asked AI to inspect the current project and explain a safe plan. After changes, I asked for builds, tests, and self-review before committing. I also pushed back when a suggestion seemed too complex or outside the Eulerity requirements.

## Phase-by-Phase AI Usage

### Phase 1 — Project Setup

AI helped inspect the Android project setup, Gradle files, package name, Compose setup, Hilt setup, and GitHub setup.

I accepted the package rename to `com.christianrincon.todayonlytodo`. I also accepted the setup for Room, Hilt, KSP, Lifecycle, and Coroutines because those matched the architecture I wanted for the app.

One thing I pushed back on was committing a machine-specific JDK path. We also debugged a JDK/JVM target mismatch and fixed it by using JDK 17 and JVM target 17.

### Phase 2 — Room Data Layer

AI helped plan and create the Room data layer:

- `TaskEntity`
- `TaskDao`
- `AppDatabase`
- `TaskRepository`
- `DatabaseModule`

I required the DAO query to filter by `createdDateEpochDay`, because the main app rule is that only today's tasks should show. I also required `Flow<List<TaskEntity>>` so Room could emit updates automatically when data changed.

I clarified that old tasks should not be deleted automatically. I also asked AI to add simple comments where helpful and do a self-review before committing.

### Phase 3 — Domain Logic + ViewModel

AI helped add:

- `ClockProvider`
- `SystemClockProvider`
- `ClockModule`
- `TaskViewModel`

I clarified that the ViewModel should not call `LocalDate.now()` directly. I accepted the `ClockProvider` approach because it makes date logic testable with a fake clock.

AI also helped expose today's tasks as `StateFlow` and implement `addTask()` and `toggleComplete()`.

### Phase 4 — Compose UI

AI helped plan and implement:

- `TaskListScreen`
- `TaskItem`
- `AddTaskDialog`
- `MainActivity` wiring

I required `hiltViewModel()` and `collectAsStateWithLifecycle()` for the screen. I also pushed to keep composables mostly stateless and keep business logic inside the ViewModel.

After implementation, I manually tested app launch, empty state, add task, blank task prevention, checkbox toggle, persistence, and general stability.

### Phase 5 — Delete Actions and UI Polish

AI helped add newest-first ordering, single-task delete, and Clear Today.

I clarified that Clear Today should delete only today's tasks, not all historical tasks. AI helped wire that through the DAO, repository, ViewModel, and UI.

AI also helped add haptic feedback and completed-task animation as small optional polish features.

I decided not to add a manual dark-mode settings toggle because the app already follows the system theme and Eulerity said no complex settings screens.

I considered notifications and viewing previous expired todos, but decided not to implement them. Notifications would add permission and scheduling complexity, and previous expired todos would add more UI/navigation. I wanted to keep the final project focused on the today-only workflow.

### Phase 6 — Automated Testing

AI helped plan DAO tests and ViewModel tests.

The DAO tests use in-memory Room. The ViewModel tests use a fake `ClockProvider`. AI also helped avoid Turbine and keep the tests simple and readable.

The local unit tests, debug build, and connected Android tests all passed.

### Phase 7 — README and Submission Prep

AI helped draft and revise the README and this AI usage log.

I reviewed the wording to keep it honest and student-friendly. AI helped summarize the main decisions, tradeoffs, testing, and debugging steps.

## Examples of Pushback / Clarifications

- I clarified that day reset should happen through query filtering, not WorkManager or cleanup jobs.
- I clarified that `createdDateEpochDay` should not be shown in the UI.
- I clarified that `LocalDate.now()` should stay inside `SystemClockProvider`, not `TaskViewModel`.
- I clarified that Clear Today should delete only today's tasks.
- I decided not to add notifications because of permission and scheduling complexity.
- I decided not to add a dark-mode toggle because the system theme already handles light/dark mode, and a toggle would act like a settings feature.

## Bugs / Issues AI Helped Debug

- Gradle/JDK JVM target mismatch with JDK 25 vs Java/Kotlin target.
- The fix was to use JDK 17 and align the JVM target to 17.
- `.kotlin/` was ignored to avoid committing local generated build artifacts.
- `.idea/` was ignored to avoid committing Android Studio local metadata.

## What I Learned

- Room `Flow` works well with ViewModel `StateFlow` because database changes can automatically update the Compose UI.
- `ClockProvider` makes date logic easier to test because tests can provide a fake date.
- Query filtering is simpler than background cleanup for this today-only app.
- Keeping changes phase by phase makes debugging easier.
- AI suggestions still need review, testing, and pushback. AI helped a lot, but I still had to check the code and make sure it matched the project requirements.

## Final Verification

- Manual testing passed.
- `:app:testDebugUnitTest` passed.
- `:app:assembleDebug` passed.
- `:app:connectedDebugAndroidTest` passed on a Pixel_9 AVD.
- Code was committed and pushed phase by phase.
