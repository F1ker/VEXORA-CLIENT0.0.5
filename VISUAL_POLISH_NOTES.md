# VEXORA 0.0.4 Redesign — Visual polish pass

## Changes in this source pass
- Main menu ambient accent field now reacts to cursor position and time using procedural drawing; no external/static background image was added.
- Main menu buttons use capsule-shaped rounded geometry and retain hover animation.
- Target HUD Old avatar badge uses a rounded-square silhouette; New uses a circular silhouette with denser edge sampling.
- Target names are trimmed against the available panel width rather than a fixed width, reducing clipping for longer names.

## Validation
- `java tools/RunTests.java`: syntax check passed for 19 source files; 51 core assertions passed. The runner prints an intentional exception from its deliberately failing-module isolation test.
- ZIP integrity is checked after packaging.
- Full Gradle/Loom build and Minecraft launch were not run: this source bundle has no Gradle wrapper and Gradle is not installed in the environment.

## Remaining work (not claimed complete)
- Text/avatar/panel do not yet share a true GPU transform for proportional scaling at every scale value.
- Actual player skin-face texture sampling is not implemented in this pass; the avatar remains a stylized initial badge.
- Perfect subpixel antialiasing cannot be guaranteed by the current DrawContext fill-based renderer.
- HUD-wide visual redesign and a full Celestial-specific pixel-perfect recreation require in-game reference screenshots and iterative validation.
