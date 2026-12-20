# Android architecture

![Application layers and dependencies](../assets/architecture/architecture-overview.png)

## Module boundary

The Gradle project includes `:app` (earlier implementation) and `:foundation` (selected enhanced application). The latter targets and compiles against Android API 36 with a minimum of 26. It uses Kotlin, AndroidX Activity Compose, Compose BOM 2025.02.00, Material 3, Lifecycle ViewModel and Room 2.7.2. Build infrastructure and application source are not distributed in this portfolio.

## From launch to a set

1. `FoundationActivity` is the manifest launcher. `FoundationViewModel` coordinates load and account state. Local authentication and the session store determine access.
2. `AuthenticatedMain` renders the signed-in experience. Compose state controls destinations and nested surfaces. The central Train action opens training choices. The four surrounding destinations are Dashboard, Explore, Planner and Progress.
3. `WorkoutExecutionHost` coordinates the full session and the compact controller. Editors and account surfaces have separate layouts. Opening a workout does not require reconstructing it from the visible card.
4. `AuthenticatedTrainingScope` ties training work to an account. `SessionRepository` reads exercise snapshots and writes records. `FlowTraining` handles timing, sequencing and transition checks. `PlanningRepository` owns dates and occurrences. `PersonalWorkoutRepository` handles versions.
5. DAOs query `FoundationDatabase`. Owner keys restrict record selection. Shared exercise definitions remain separate from individual logs. `TrainingAnalytics` derives views from history.

## Platform boundary and trade-offs

`WorkoutReminderReceiver` handles reminder broadcasts. `LiveSignals` integrates speech and notifications. The manifest requests notification permission and declares speech service discovery. Neither establishes reliable delivery after process loss. Storage is local. Account predicates protect normal application flows, without providing a separate encrypted vault per member.

The host and database extensions coordinate several responsibilities. Serialised live state keeps transient fields out of the relational schema but requires explicit compatibility handling. A future refactor could isolate transition decisions from Android clock reads and transaction code for repeatable failure scenarios.
