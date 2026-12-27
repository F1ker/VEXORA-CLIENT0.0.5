# VEXORA BETA — PATCH 5 (0.0.2)

## Scope
This patch implements an initial working pass for the HUD family requested from the Puls Visuals reference. The central ClickGUI shown in the reference is not part of the HUD composition target.

## Implemented in source
- Replaced the previous multi-line HUD with a configurable single-line Watermark containing optional logo, client text, FPS and Ping.
- Added independent HUD blocks for Coordinates, Armor item icons, Pearl cooldown, active Potions with duration, Inventory item grid, enabled-module ArrayList and Keybinds list.
- Added persistent position sliders for HUD blocks and a shared scale/color setting.
- Added a chat-screen drag editor: open the vanilla chat with T, drag a visible HUD block by its frame, release to save. This uses a Screen Mixin and may need mapping/API adjustment if the exact 1.21.11 method descriptor differs.
- Added Target HUD module with crosshair player detection, Sigma and Modern layouts, interpolated health display, target name, skin face, and hand/armor item icons in Modern layout.
- Target HUD position is adjustable in ClickGUI and can be dragged while the chat screen is open.
- Added target HUD registration and Mixin config.

## Known limitations / not claimed complete
- No full Minecraft Gradle build was run in this environment (Gradle is not installed here). The GitHub Actions workflow must be used to verify exact 1.21.11 mappings and Mixin descriptors.
- The HUD editor currently provides drag frames for the main blocks; some dynamic block dimensions are approximate.
- Cooldowns show vanilla pearl cooldown progress and the player attack-strength recharge state (Combat). The client does not invent a server-side cooldown or an exact seconds counter when the game API does not expose one.
- Potions currently use the game's effect registry display name; localization polish and icon rendering can be improved.
- Inventory is a read-only 27-slot display, not an interactive inventory screen.
- Target detection is crosshair-based. Sigma/Modern are first-pass layouts; additional polish and exact avatar/armor positioning may be needed after in-game review.
- Target HUD health smoothing and show/hide interpolation are implemented, but not every GUI control has a bespoke animation yet.
- ClickGUI layout displacement/scaling issues reported from PATCH 4 are not fully redesigned in this patch.
- Ambiance and Fog Editor are intentionally excluded.

## Verification
- `java tools/RunTests.java`: 51 core checks passed.
- This is not equivalent to a Minecraft Gradle build or in-game verification.
