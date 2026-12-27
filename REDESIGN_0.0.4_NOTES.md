# VEXORA 0.0.4 Redesign

## Changes in this source snapshot
- Bumped project version and artifact name to `0.0.4-redesign` / `VEXORA-CLIENT-0.0.4-REDESIGN`.
- Moved Ambiance into the Visual category.
- Added client-side fog color and atmospheric fog-distance hooks for Minecraft 1.21.11.
- Added preset-driven fog tint selection (Abyss, Aurora, Caustics, Space, Vanilla).
- Reworked New Target HUD into a compact translucent information card with a health ring, hand-item icons and armor item icons for player targets.
- Applied one shared matrix scale/position transform to the whole Target HUD, including text and icons.

## Verification limits
- `java tools/RunTests.java` checks Java syntax and the project's core logic using stubs.
- A full Gradle/Loom build and in-game rendering test are still required. Gradle is not installed in the preparation environment.
- The fog mixins are written against the Yarn 1.21.11+build.6 API signatures. Validate them in CI before installing the JAR.
- The current sky preset selection tints the custom fog. It does not replace the actual skybox texture/color; that requires a separate sky-render integration.
- The circular avatar still uses the existing entity-name fallback rather than sampling a player's skin face. That is not claimed as a completed skin-render implementation.
