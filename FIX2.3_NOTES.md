# VEXORA Beta — V5 Fix 2.3

Changes prepared from the user's in-game feedback:

- Target HUD supports living entities: player and mob display toggles are separate.
- Target HUD now draws a sample preview while the Minecraft chat is open, so its position can be found and dragged even when no target is selected.
- Player avatar uses the face UV region and hat overlay rather than the full skin texture.
- Modern layout shows held items for players and equipment slots for living entities.
- Target HUD size setting controls the overall panel dimensions.
- Armor HUD shows durability bars for damageable armor and neutral placeholders for empty armor slots.
- FullBright no longer applies Night Vision; it raises the vanilla gamma option to 1.0 and restores the previous value when disabled. This is limited to Minecraft's vanilla gamma range and is not a custom lightmap renderer.

## Verification status

The source archive was edited and its ZIP structure will be checked. A full Gradle build and an in-game run have not been performed in this environment. GitHub Actions remains the authoritative build check.
