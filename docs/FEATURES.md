# Feature evidence

**Used** means an action was exercised on Samsung. **Seen** means the interface was visible. **Source** means implementation identified without a fresh demonstration. **Partial** marks limited coverage, **Draft** marks inactive work and **Unavailable** marks an unsupported capability. No row claims a current automated test pass. [Test evidence](TESTING.md) is version-specific.

The catalogue contains 54 workouts, six groups, 85 distinct exercise identities and 344 assignment rows. Static references map to 57 identities. 41 assignment rows lack a mapped reference and 24 carry equipment caveats. Repeated movements explain why assignment and identity counts differ. No technique instruction is counted as professionally approved.

## Account

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| Landing | Opened | FoundationActivity | Entry and account choices |
| Registration | Seen | RegistrationValidation | Account form only, terms left untouched |
| Sign-in | Used | LocalAuthenticationRepository | Returned via debug shortcut, password path untested |
| Local persistence | Source | AuthSessionStore | Stores local session, no reboot check |
| Profile management | Seen | PersonalSpace | Resource links opened, no identity edits |
| Body measurements | Source | ProfileMeasurements | Optional inputs, conversions unverified |

## Discovery

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| Muscle groups | Used | PremiumExplore | Opened Chest, six groups visible |
| Built-in workouts | Used | Catalog | Read Chest Basic, no exhaustive review |
| Search | Seen | PremiumExplore | Search box displayed, queries untested |
| Filters | Seen | DiscoveryComponents | Equipment, duration and level controls, combinations untested |
| Favourites | Used | TrainingStudio | Saved and located Chest Basic |
| Exercise reference | Partial | ExerciseDetailGuide | Viewed Push-Ups, static coverage varies |

## Training

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| Quick Start | Used | WorkoutModeSetup | Entered Core Basics |
| Guided | Used | LiveWorkout | Started Forearm Plank, no final result |
| Detailed | Used | FlowTraining | One push-up set, no added load |
| Set confirmation | Used | FlowTraining | Saved one set before recovery |
| Actual performance | Used | SessionRepository | Four simulated reps visible in history |
| Training Clock | Used | WorkoutExecutionClock | Observed elapsed and countdown displays |
| Automatic recovery | Partial | FlowTraining | Entered self-paced recovery, timed expiry untested |
| Pause and resume | Seen | LiveWorkout | Pause control present, no interruption test |
| Recovery extension | Source | FlowTraining | Eligible timed rest adds 10 or 30 seconds |
| Focus Mode | Used | LiveWorkout | Entered full-screen clock |
| Return controller | Used | WorkoutExecutionHost | Returned from Explore, limited to shell destinations |
| Undo | Seen | FlowTraining | Action appeared during recovery, no rollback attempted |
| Voice cues | Seen | LiveSignals | Settings visible, speech off |
| Active notifications | Seen | LiveSignals | Control visible, delivery unverified |
| Completion summary | Used | SessionRepository | Saved partial outcome, full finish untested |

## Planning

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| Calendar | Used | BlueprintCalendar | Navigated to future date |
| Scheduling | Seen | PlannerPicker | Opened selection, no occurrence saved |
| Custom programmes | Seen | CustomProgrammePlanner | Schedule step opened, no final plan |
| Programme templates | Draft | ExploreProgrammePreview | 18 drafts outside active catalogue |
| Reminders | Source | WorkoutReminders | Scheduling path exists, delivery untested |
| Equipment preparation | Seen | EquipmentPage | Empty plan context, checks unchanged |

## Analytics

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| History | Used | TrainingJournal | Opened partial Chest Basic record |
| Frequency | Seen | TrainingProgressScreen | One session counted as completed despite partial status |
| Elapsed time | Seen | TrainingJournal | 2m 42s including breaks |
| Consistency | Seen | TrainingProgressScreen | One active day, insufficient longitudinal data |
| Exercise performance | Used | TrainingInsights | Push-Ups visible with one recorded set |
| Training balance | Partial | TrainingAnalytics | Depends on approved primary-muscle mappings |
| Comparable trends | Source | TrainingAnalytics | Groups by load or reps, insufficient samples |

## Personal tools

| Feature | Evidence | Kotlin component | Scope and limits |
|---|---|---|---|
| Personal workout editor | Used | PersonalWorkoutLibrary | Opened picker without saving |
| Equipment inventory | Seen | EquipmentPage | Empty inventory displayed |
| Fitness expenses | Seen | ExpensesPage | Monthly ledger, no expense entered |
| Monthly budgets | Seen | LedgerEditors | Opened MMK form without saving |
| Settings | Seen | SpacePreferences | Reviewed training controls without toggling |
| Data export | Source | AccountInformationPages | JSON document path, no export attempted |
| Account deletion | Source | AccountInformationPages | Confirmed deletion path in code only |
| Cloud restore | Unavailable | AccountInformationPages | No validated cloud restore in this candidate |
