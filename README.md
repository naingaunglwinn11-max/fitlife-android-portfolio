# FitLife 2.0

**Native Android Engineering & Fitness Product Development**

FitLife began as an academic Android fitness application
and evolved into a more comprehensive native training
management system. The enhanced edition combines workout
discovery, personal routines, structured exercise execution,
training schedules and performance records in an offline-first
mobile experience.

![FitLife 2.0 application overview](assets/covers/fitlife-2-hero.png)

**Kotlin · Jetpack Compose · Material 3 · Room · Android SDK**

[Application gallery](docs/visual-showcase.md) ·
[Samsung demonstration](demo/README.md) ·
[Engineering case study](docs/CASE_STUDY.md)

## Project overview and my role

The original FitLife project addressed the challenge of
organising fitness routines, exercise checklists and
personal training schedules within a mobile application.

The subsequent enhancement focused on modernising the
Android architecture, improving the training experience,
preserving workout history and establishing a consistent
native product identity.

My work spans Android application development, interface
design, workout management, local database integration,
training workflows and technical documentation. Later
enhancement and portfolio preparation involved
AI-assisted development and documentation tools.

| Project evidence | Scope |
|---|---|
| Workout catalogue | 54 built-in routines across six muscle groups |
| Exercise catalogue | 85 exercise identities and 344 workout assignments |
| Visual evidence | 34 genuine physical-device screenshots |
| Application demonstration | 1 minute 55 seconds |
| Physical Android device | Samsung Galaxy A16 |
| Technical implementation | Kotlin, Jetpack Compose, Room and Android SDK |
| Applied disciplines | Mobile engineering, UI/UX, data modeling, state management and software evaluation |
| Public portfolio | Engineering documentation and verified application media |

## What the application does

| Functional area | Application capability |
|---|---|
| Discover | Browse workout collections, explore muscle groups, use search and filter controls, and save favourites. |
| Train | Follow Guided or Detailed workout modes, record sets, manage intervals and recovery, and return to an active session. |
| Personalise | Organise personal workouts, exercise selections and training preferences. |
| Plan | View the training calendar, configure schedules and prepare personal programmes. |
| Progress | Review workout history, session activity and individual exercise records. |
| Manage | Organise equipment, profile preferences, fitness expenses and monthly budgets. |

The [feature evidence matrix](docs/FEATURES.md) distinguishes
demonstrated functionality, inspected implementation,
partial coverage and unavailable capabilities.

## Application experience

### Discover your next move

![Workout discovery and routine selection](assets/feature-collections/01-discover-your-next-move.png)

The discovery experience organises prepared workouts
around muscle groups and training requirements.

### Every Rep. Forward.

![FitLife live training experience](assets/feature-collections/02-every-rep-forward.png)

The workout experience connects exercise prescriptions,
set progression, timing, recovery and session continuity.

### See how far you've come

![Training history and performance overview](assets/feature-collections/04-see-how-far-youve-come.png)

Performance views present recorded activity and historical
exercise information. Demonstration records are fictional
and do not represent measured physical exercise.

[Explore all five feature collections and 34 screenshots](docs/visual-showcase.md)

## Application demonstration

[![Watch the Samsung application demonstration](assets/demo/poster.png)](assets/demo/fitlife-2.mp4)

The demonstration follows Chest Basic from workout
discovery into Detailed training, Focus Mode, recovery
and session restoration.

The fictional demonstration account records one set of
four simulated push-up repetitions and finishes the
workout early.

The saved result is a partial session rather than
a fully completed workout.

[Watch the 1:55 demonstration](assets/demo/fitlife-2.mp4) ·
[Demonstration notes](demo/README.md)

## From academic project to FitLife 2.0

The original application used Kotlin activities, XML-based
layouts, local Room persistence and workout planning.

The enhanced implementation introduces a Compose-based
interface, richer session execution and more detailed
historical workout records.

| Engineering area | Original application | Enhanced edition |
|---|---|---|
| User interface | Activities and XML layouts | Jetpack Compose |
| Workout organisation | Catalogue and checklists | Personal routine versions and training records |
| Session execution | Earlier workout workflow | Stateful training and recovery |
| History | Workout history | Set-level recording and prescription context |
| Navigation | Activity-based screens | Shared native application navigation |
| Product identity | Original academic design | Forward design system |

The earlier public implementation remains in Git history.
The current public repository focuses on the enhanced
application's engineering documentation and selected source.

[Project evolution](CHANGELOG.md) ·
[Full engineering case study](docs/CASE_STUDY.md)

## System architecture

![FitLife application architecture](assets/architecture/architecture-overview.png)

Jetpack Compose provides the presentation layer.
Account-scoped application state coordinates navigation
and workout execution, while repository components
manage persistence through Room.

The application keeps workout execution and historical
records connected without requiring a remote fitness
service for its demonstrated workflows.

| Technology | Responsibility |
|---|---|
| Kotlin | Application logic and domain models |
| Jetpack Compose | Declarative native interface |
| Material 3 | Supporting UI components |
| Room | Local relational persistence |
| Android SDK | Native platform integration |
| Gradle | Application build management |

[Architecture documentation](docs/ARCHITECTURE.md) ·
[Data model](docs/DATA_MODEL.md) ·
[Workout execution](docs/TRAINING_ENGINE.md)

## Engineering decisions

### Session continuity

The full workout screen and compact return controller
represent the same active, account-owned training session.

Moving between application destinations does not create
a second independent workout clock.

### State-driven workout execution

Workout timing uses monotonic time calculations.
Guided progression and explicitly entered performance
values remain distinct.

Revision checks and transactional persistence protect
the recorded set and execution position from stale actions.

![Training execution flow](assets/architecture/training-engine.png)

### Historical data integrity

A workout snapshot retains the prescription used when
a session begins. Personal workout versions support
subsequent changes without replacing the historical
context of existing records.

![FitLife data model](assets/architecture/data-model.png)

[Training engine](docs/TRAINING_ENGINE.md) ·
[Data architecture](docs/DATA_MODEL.md)

## Product design system

FitLife uses its original Forward visual identity.

| Design element | Direction |
|---|---|
| Graphite | #151814 |
| Volt Green | #D3FC64 |
| Forest Green | #34551F |
| Porcelain | #FCFCFC |
| Typography | Barlow Condensed and Inter |
| Application imagery | Fitness photography and anatomical exercise illustrations |
| Interaction design | Shared navigation, action controls and training surfaces |

The interface separates routine discovery, active training
and personal performance while preserving a cohesive
native Android experience.

[Design system documentation](docs/DESIGN_SYSTEM.md)

## Testing and evaluation

The selected development candidate was verified against
its archived build evidence on 13 December 2026.

| Verification | Recorded evidence |
|---|---|
| Application variant | Debug |
| Application version | 2.0-foundation |
| Gradle build | Successful foundation debug assembly |
| Installed candidate | Samsung Galaxy A16 |
| APK verification | Local and installed SHA-256 matched |
| Physical demonstration | Selected training and navigation workflows |
| Portfolio evidence | 34 screenshots and a recorded demonstration |
| New automated test execution | Not performed for this portfolio update |

The demonstration establishes selected application
behaviour, not comprehensive production reliability.

One documented inconsistency is that the weekly Progress
view counts a saved partial workout as completed.

Full registration, account isolation, database migrations,
accessibility, notification delivery and restoration
reliability require further verification.

[Testing and evaluation](docs/TESTING.md) ·
[Feature verification matrix](docs/FEATURES.md)

## Engineering documentation and source protection

This repository is a documentation and media portfolio.
The application source, build infrastructure and local
application data are not distributed here. The technical
documents explain the engineering decisions and scope
without providing an independently buildable application.

| Document | Content |
|---|---|
| [Engineering case study](docs/CASE_STUDY.md) | Problem, implementation and engineering trade-offs |
| [Architecture](docs/ARCHITECTURE.md) | Native application organisation |
| [Training engine](docs/TRAINING_ENGINE.md) | Session execution and persistence |
| [Data model](docs/DATA_MODEL.md) | Local relational architecture |
| [Feature evidence](docs/FEATURES.md) | Implementation and demonstration scope |
| [Design system](docs/DESIGN_SYSTEM.md) | Visual and interaction identity |
| [Testing](docs/TESTING.md) | Actual verification evidence |
| [Visual showcase](docs/visual-showcase.md) | Application screenshots and media |
| [Roadmap](docs/ROADMAP.md) | Planned development |

## Scope and provenance

FitLife 2.0 is an enhanced development portfolio
showcase, not an approved production release.

The demonstration uses fictional account information
and simulated training activity. Catalogue coverage,
technique guidance and full device reliability remain
subject to further development and evaluation.

[Current project status](PROJECT_STATUS.md) ·
[Asset credits](docs/ASSET_CREDITS.md) ·
[Development roadmap](docs/ROADMAP.md)

---

**Naing Aung Lwin**

[GitHub developer portfolio](https://github.com/naingaunglwinn11-max)

**FitLife — Every Rep. Forward.**
