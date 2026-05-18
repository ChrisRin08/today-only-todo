# Today-Only Todo App

## My Overall Approach

This project is an Android internship take-home app for Eulerity. I built it as a simple Today-Only Todo App where the main rule is that the app only cares about today.

The app lets a user add tasks for the current day, mark them complete or incomplete, delete one task, and clear today's visible list with a confirmation dialog. Newest tasks appear first. It also has small UI polish like haptic feedback for meaningful actions, completed-task animation, and basic light/dark mode support by following the system theme.

I kept the app fully offline. There are no accounts, network calls, future dates, backlogs, notification scheduling, or overdue task screens. The main screen only shows tasks that belong to the current day.

The app is built with Kotlin, Jetpack Compose, Material3, Room, Hilt, MVVM, a repository layer, StateFlow, and Coroutines. The basic flow is:

```text
User action -> Compose UI -> TaskViewModel -> TaskRepository -> TaskDao/Room -> Flow/StateFlow -> UI update
```

For testing, I added local ViewModel tests with a fake `ClockProvider`, DAO tests with an in-memory Room database, and instrumented tests that ran on a Pixel_9 AVD. Manual testing also passed.

AI-assisted tools were used during the project for planning, implementation, review, debugging, testing, and documentation. I included a separate `CODEX_TRANSCRIPT.md` with more detail about how AI was used.

## Key Decisions or Tradeoffs

The most important design decision was how to make the app reset each day without background work. Each task stores `createdDateEpochDay: Long`, which represents the day it was created. The DAO only returns tasks where `createdDateEpochDay` matches today.

That means old tasks are not manually deleted just because the day changes. They stay in the local Room database, but they are hidden from the main list. In practice, each new day starts with a clean main list because the query is looking for a different day value. This keeps the today-only behavior simple and avoids background cleanup jobs.

I chose not to use WorkManager, alarms, or scheduled cleanup because the app does not need them for the core requirement. Query filtering is enough for the main today-only behavior, and it keeps the project easier to reason about.

I added `ClockProvider` so the ViewModel does not call `LocalDate.now()` directly. That made date behavior easier to test because the tests can provide a fake date.

Room `Flow` and ViewModel `StateFlow` were used so the UI updates automatically when tasks are inserted, updated, or deleted.

Clear Today is manual and only deletes tasks for today's `createdDateEpochDay`. It does not delete all historical tasks.

For light/dark mode, I kept the app following the system theme instead of adding a settings screen. That matched the requirement to avoid complex settings.

I considered optional features like local notifications and viewing previous expired tasks, but I decided not to add them because they would increase complexity. The final version focuses on the today-only workflow and avoids extra scheduling or navigation.

## What I Would Improve With More Time

With more time, I would improve the visual design and spacing so the app feels more polished. The current UI is clean and functional, but still pretty simple.

I would also consider adding undo for delete actions, since deleting a task is currently immediate. I skipped that for now to keep the app smaller and avoid adding extra state.

I would add more Compose UI tests. The current automated tests cover the DAO and ViewModel behavior, but not the actual screen interactions.

I would also polish the app name and icon. Right now the focus was more on the core behavior and architecture than branding.

## Anything I Got Stuck On and How I Worked Through It

One issue was a Gradle/JDK JVM target mismatch. I worked through it by using JDK 17 and making sure the project targeted JVM 17. I also avoided committing machine-specific JDK paths.

Another thing I had to think through was the "new day starts clean" requirement. My first instinct was to think about cleanup, but that would add background scheduling. The better solution was to keep old tasks stored and only query today's tasks with `createdDateEpochDay`.

Testing also took some thought. DAO tests made the most sense with in-memory Room as instrumented tests, while ViewModel tests could stay as local JVM tests by using a fake `ClockProvider` and fake DAO.

I also had to be careful not to overbuild the app. Optional ideas like notifications or previous-task screens were possible, but they added more risk and complexity. I kept the final app focused on the today-only workflow.
