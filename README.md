# FitLife Android Application

FitLife is a native Android fitness planner developed for the University of Sunderland Android Mobile Development module. It combines workout discovery, schedule planning and exercise checklists with on-device Room storage.

## Application structure

| Area | Implementation in the reviewed source |
| --- | --- |
| Workout discovery | Built-in catalog with filtering by body part, training level and search text |
| Planning | Custom workouts, scheduled workouts and equipment checklists |
| Records | Workout completion history, local profiles and a separate expense tracker |
| Storage | Room repositories for workouts and checklist state, plus local account handling |

The project uses Kotlin, Android activities and XML layouts. The reviewed GitHub revision uses local storage. An earlier archive declared a Google Services build plugin, which does not establish that a Firebase backend was used in the reviewed revision.

## Verified build and launch

The original Gradle wrapper pointed at a missing machine-local ZIP. The isolated verification copy uses the official Gradle 8.13 distribution and Android Gradle Plugin 8.11.1 for compile SDK 36. Kotlin stayed on 2.1.0 and the app's JVM target stayed on 11. The build used Java 21 and Android SDK 36. [Android compatibility table](https://developer.android.com/build/releases/agp-8-11-0-release-notes)

| Check | Result |
| --- | --- |
| Standalone workout-logic JUnit run | 9 passed with Kotlin 2.0.21 and extracted model declarations |
| `./gradlew testDebugUnitTest assembleDebug` | Successful with 10 passing unit tests, including all 9 workout-logic tests |
| Debug APK on a fresh Android API 35 emulator | Installed and cold-launched `MainActivity`, which became the resumed activity |

The emulator check covered installation and startup. Sign-up, scheduled notifications, Room persistence across restarts, and full workout flows remain unverified on a device.

## Portfolio scope

This is a public technical case study. The original source, report, video, artwork and repository history remain private pending asset and coursework clearance.
