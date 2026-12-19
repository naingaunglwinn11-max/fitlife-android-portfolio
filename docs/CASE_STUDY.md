# What counts as a workout?

## Background and problem

FitLife began as an academic Android planner. The previous public application connected a catalogue, schedules and exercise checklists. A checked item can tell a member what to do next. It cannot by itself answer how many repetitions were performed, whether the workout ended early or how much time included breaks.

## Objective and design

The enhanced version keeps a routine usable through three interruptions common to a training session. Someone may check the next exercise, leave the workout during recovery or finish before the last movement. Each interruption needs a different outcome. Opening a guide changes the view, minimising preserves the session and finishing early closes it with an incomplete record.

![Application journey](../assets/architecture/application-journey.png)

## Architecture and persistence

The Compose host can render the full exercise or a compact return strip. Both refer to an account-owned session. A workout snapshot captures the target before recording starts. Versioned personal workouts let someone edit future prescriptions while retaining a stable reference for a plan. Room transactions keep a new set and the next exercise position together.

## Execution and personalisation

Consider a target of three sets of twelve push-ups. A member following Guided mode can confirm progress without inventing a measured twelve. In Detailed mode the person enters actual repetitions. A timer can reach zero while the set still awaits confirmation. Equipment availability, workout preferences and self-paced recovery influence the experience without changing historical results.

## Two failure modes

**A second tap arrives late.** Two controls may display the same revision. The transition reloads that revision inside a transaction. After a successful first write the second command sees a mismatch and receives the current snapshot. This costs a read and avoids applying an old action to a new position.

**A recovery period outlives the screen.** Rendering a countdown by decrementing a local variable would lose time whenever the view disappeared. The clock compares a monotonic deadline to the current reading. A reboot invalidates that time base, so restoration needs a boot check. Platform alerts remain best effort.

## Samsung evidence

The [saved summary](../assets/screenshots/18-workout-completion.png) records four simulated repetitions, one actual set, zero of four exercises completed and 2m 42s including breaks. The [history entry](../assets/screenshots/28-workout-history.png) labels the result partial. The [weekly view](../assets/screenshots/27-progress.png) reports one completed workout.

This exposes a vocabulary problem. A closed session is useful evidence of activity, but it does not necessarily mean a completed prescription. The next iteration should show sessions logged alongside routines completed and keep the partial label visible in Planner.

## Limits and next work

One bodyweight set provides no evidence for a load trend. More varied fixtures are needed for comparable loads, interrupted writes and scheduled partial finishes. The demonstration establishes a route through the UI. [Verification notes](TESTING.md) distinguish that evidence from untested reliability claims.
