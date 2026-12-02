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

## Build the published source

Use Android Studio or Java 21 with Android SDK 36 and Android Build Tools 35.0.0. Open the repository as a Gradle project, or run:

```sh
./gradlew testDebugUnitTest assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.fitlife.fitlife/.MainActivity
```

Android Studio can configure the SDK path locally. The public source includes the Gradle wrapper, app resources and existing tests. It uses local account and Room storage. Use fictional information to try the prototype.

## Public source and capture

<p><img src="docs/screenshots/onboarding.png" alt="FitLife onboarding on the verification emulator" width="260"></p>

The sanitized edition preserves Kotlin application logic and layouts. It replaces archived workout raster imagery and launcher artwork with newly drawn local vectors. The historical video and private repository history are excluded. After those changes, an offline Gradle build passed all ten tests and produced an APK. The APK installed and opened its onboarding screen on the disposable API 35 emulator. The screenshot is from that edition.

![FitLife architecture diagram](docs/architecture.png)

## Academic report excerpts

The [selected original report pages](docs/academic-report-excerpts.pdf) cover the user interface, workout creation, test strategy and evaluation. They describe an archived Firebase-based coursework snapshot. The linked public Android source uses Room and local account handling.
