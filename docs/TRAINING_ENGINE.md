# The lifecycle of one set

![Workout transitions](../assets/architecture/training-engine.png)

## Start and resume

The routine can come from the catalogue, a personal version, a repeat action or a scheduled occurrence. Resolve the signed-in account and any active workout before creating another. The session holds its ordered exercise rows and original prescriptions. A scheduled start retains occurrence context. A free start should not be treated as evidence of fulfilling a plan.

`createFlow` resolves equipment and recovery at creation. A rest range requires a member choice within the range. A saved execution can retain its original settings. The serialised live state carries position-related counts, skipped items, timing and a revision alongside relational session records.

## Transition rules

| State | Event and result |
|---|---|
| READY | Repetitions can be confirmed directly. A timed target can start WORK or enter three-second PREP. |
| PREP | Advancing enters WORK with the prescribed duration. |
| WORK | Ending moves to CONFIRM. Elapsed time alone supplies no set record. |
| READY or CONFIRM | Confirm increments the count. Detailed validates repetitions or seconds against the target and appends the numbered record. Guided advances without a measured row. Skip advances without credit. |
| After a set | Another set keeps the position. A final set advances. Explicit zero rest or a skip goes straight to READY. A positive interval selects REST. Open recovery selects SELF. |
| REST or SELF | End returns to READY. Timed rest supports eligible 10 or 30 second extensions. |
| REVIEW | No next movement remains. Finalisation closes the session. Early finish can preserve a partial record. Abandonment discards the active effort from completed results. |

## Clock and error handling

The timer helper uses milliseconds on a monotonic time base. Pause captures remainder and elapsed time. Resume re-anchors both. The host can re-read the same session after minimising. An invalid boot or clock anchor requires a reset instead of trusting an obsolete deadline. A failed refresh can be retried. Process death, background scheduling and lock-screen commands need separate verification.

## Correcting a mistake

The Room transaction checks account, active state and revision. Stale callers get the latest state. Undo is available for at most seven seconds after confirmation into recovery. The transaction validates boot, revision, prior counts and the matching Detailed record timestamp before reversing the latest eligible change. Moving on, skipping, zero rest or finalisation prevents this correction. A failed transaction rolls back its writes.

[See the partial record](../assets/screenshots/29-performance-record.png)
