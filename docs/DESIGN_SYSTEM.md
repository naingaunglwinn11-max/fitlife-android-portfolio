# Forward on Android

The original Forward symbol anchors the header. The app uses a fixed light foundation. Graphite panels keep the clock readable during training. Barlow Condensed carries display headings and Inter handles controls and body copy.

| Token | Hex | Use |
|---|---|---|
| Volt Green | `#D3FC64` | Raised Train action, progress and primary highlights |
| Forest Green | `#34551F` | Active choices and light-surface emphasis |
| Graphite | `#151814` | Headlines and training surfaces |
| Porcelain | `#FCFCFC` | Soft white page background |

## Three decisions visible on the phone

1. [Explore](../assets/screenshots/06-explore.png) pairs monochrome category photography with persistent search and filters. The centred header accommodates side actions. A 56 dp raised action occupies a 74 dp dock slot.
2. [Workout details](../assets/screenshots/09-workout-details.png) combines a dark summary with a single primary action and a Volt arrow tile. [Exercise reference](../assets/screenshots/10-exercise-guide.png) uses a white illustration frame. It shows one position.
3. [Focus](../assets/screenshots/15-focus-mode.png) gives the tabular clock priority over secondary controls. [The empty library](../assets/screenshots/19-my-training-studio.png) offers creation directly instead of filling the page with sample workouts.

## Interaction and access

The host measures the return strip and dock together and hides them when the keyboard opens. Focus entry uses 260 ms and the strip uses 250 ms. Immediate removal avoids stale content. Shared press and entry helpers account for motion scale. A set confirmation can be announced without reading out every timer tick. Large text, reduced motion, keyboard overlap and screen-reader traversal still need dedicated device checks.
