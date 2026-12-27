# VEXORA BETA 0.0.2 — FIX 2

## Why this fix exists
The previous runtime log showed a Mixin injection failure while applying `ScreenMixin` to the chat screen mouse-click handler. That failure stopped Minecraft during Fabric initialization.

## Changes
- Removed the custom `ScreenMixin` and its Mixin configuration from the mod metadata.
- Replaced chat-screen mouse handling with Fabric Screen API events (`ScreenEvents` / `ScreenMouseEvents`) for left-click, drag, and release.
- Kept the HUD and Target HUD editor callbacks; this path no longer depends on a manually specified Minecraft method descriptor.
- Changed the mod version and archive name to `0.0.2-fix2` / `VEXORA-CLIENT-FIX2` so the new Artifact is distinguishable from older builds.
- Changed CI to run `clean build` and upload only the uniquely named FIX 2 JAR after a successful build.

## Verification status
- Source and JSON structure updated.
- The project's lightweight syntax/core tests are run in CI.
- A full Gradle build and launch in Minecraft have NOT been performed in this environment. GitHub Actions and an actual Minecraft launch are still required before calling this fix verified.
