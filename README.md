# VEXORA CLIENT 0.0.2 — BETA PATCH 5

Fabric client-side visual/UI mod for Minecraft Java 1.21.11, Java 21.

## PATCH 5 focus
- HUD editor and independent HUD blocks
- Target HUD (Sigma / Modern)
- Initial animation for target visibility and health transitions

## HUD blocks
Watermark + FPS + Ping (one configurable line), Coordinates, Armor, Pearl Cooldown, Potions, Inventory, ArrayList, Keybinds.

Open the vanilla chat with **T** to display HUD edit frames. Drag a frame with the left mouse button and release to save its position. HUD blocks can also be configured in ClickGUI under HUD. Target HUD has its own design and position settings.

## Build
Use GitHub Actions workflow `.github/workflows/build.yml` with Java 21 and Gradle 9.2.1. The repository test harness is `java tools/RunTests.java`.

## Important verification note
The source-level test harness passes 51 checks. A full Gradle build and in-game Minecraft 1.21.11 test have not been performed in the authoring environment; GitHub Actions and in-game testing remain required.

See `PATCH_5_NOTES.md`, `STATUS.md`, and `NEXT_TASKS.md` for exact implementation scope and known limitations.


See `BUILD_STATUS.md` for exact changes and verification status.


## Feature Preview 3
See `CHANGELOG.md` and `STATUS.md` for what is implemented and what remains placeholder. Run `java tools/RunTests.java` for source syntax and core tests; GitHub Actions performs the actual Gradle build.
