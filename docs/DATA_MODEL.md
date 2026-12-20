# Room version 9

![Conceptual relationships](../assets/architecture/data-model.png)

The diagram shows domain relationships. The following inventory comes from the exported Room schema. Parent names represent declared foreign keys only.

| Table | Primary key | Referenced tables |
|---|---|---|
| `users` | userId | — |
| `user_profiles` | userId | users |
| `training_preferences` | userId | users |
| `builtin_routines` | routineId | — |
| `exercise_library` | exerciseId | — |
| `equipment_library` | equipmentId | — |
| `routine_exercises` | routineId, position | builtin_routines, exercise_library |
| `routine_equipment` | routineId, position | builtin_routines, equipment_library |
| `workout_plans` | userId, planId | builtin_routines, personal_workout_versions, users |
| `planned_occurrences` | userId, planId, scheduledDay | workout_plans |
| `weekly_equipment_checks` | userId, weekStartDay, equipmentId | equipment_library, users |
| `workout_sessions` | userId, sessionId | users |
| `session_exercises` | userId, sessionId, position | workout_sessions |
| `session_sets` | userId, sessionId, position, setNumber | session_exercises |
| `expense_transactions` | expenseId | users |
| `monthly_budgets` | userId, currencyCode, monthStartEpochDay | users |
| `legacy_import_records` | userId, legacyUid, kind, sourceId | users |
| `account_credentials` | userId | users |
| `personal_workouts` | userId, workoutId | users |
| `personal_workout_versions` | userId, versionId | users |
| `workout_favourites` | userId, workoutKey | users |
| `account_module_values` | userId, name | users |

## Why the boundaries matter

- **Account.** Profiles, credentials and training preferences share a local owner. Module values hold additional settings and `live:<id>` JSON. The latter requires application-level validation.
- **Catalogue and personal workouts.** Ordered exercises and equipment connect reusable definitions to routines. A personal workout can have many saved versions. Planning can retain the chosen version when the user edits another.
- **Calendar.** A plan groups dated occurrences. Scheduled sessions retain context. Source identifiers in a historical snapshot have a different lifetime from mutable catalogue objects.
- **Execution.** Exercises preserve their position and prescription. Set records hold measured values. Comparing loads requires positive total external load and repetitions. A timed hold or an unknown load should not enter that calculation.
- **Tools.** Weekly equipment checks track preparation. Expenses are individual transactions. A budget applies to a month and currency. Currency selection does not establish an exchange rate.

## Upgrades and privacy

The database builder registers migrations from 1 through 9. Published schema structure alone cannot establish successful upgrades with every historic database. Test representative fixtures and JSON compatibility before distribution. Android backup is disabled in the manifest. A member can export JSON to a selected document. That copy is outside app storage and can survive account deletion. Restore validation, encryption guarantees and cloud synchronisation are outside this demonstration.
