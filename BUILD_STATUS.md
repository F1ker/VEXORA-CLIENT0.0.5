# VEXORA 0.0.4 Redesign — Fix candidate status

This archive is a source-code fix candidate based on FULL-PREVIEW-2.

## Included
- Existing HUD modules and Target HUD with Old/New labels.
- Existing ClickGUI, theme presets, animation helpers and draggable HUD editor.
- Existing custom title screen and branded splash presentation.
- Restored and visually refined draggable slider controls (no +/- replacement).
- Safer menu click hit-testing using the documented Minecraft 1.21.11 Yarn Click coordinate accessors.

## Verification
- `java tools/RunTests.java`: 51 core tests passed. The test runner deliberately exercises a failing module and prints its expected exception during the test; the final result is `Core tests passed: 51`.
- ZIP archive integrity checked after packaging.
- A full Gradle/Loom build and Minecraft launch were NOT run in this environment because Gradle distribution/dependencies could not be downloaded. Do not treat this archive as a confirmed working JAR until GitHub Actions succeeds.

## Known limitation
The splash screen's percentage is a timed presentation animation, not the actual Minecraft resource reload percentage.
