# AetherPvP Mega Update — Module Inventory & Implementation Plan

This document is the source of truth for the 60+ module target. It deliberately separates modules that already exist from candidates that still need implementation. A menu entry is not considered a working module until its runtime behavior, configuration, persistence, lifecycle cleanup, and device testing are complete.

## Existing inbuilt modules (15)

These are already registered in the current launcher code; this list does not claim they are new:
1. Quick Drop
2. Camera Perspective
3. Toggle HUD
4. Auto Sprint
5. Chick Pet
6. Zoom
7. AetherPvP Crosshair
8. FPS Display
9. CPS Display
10. Snaplook
11. Virtual Cursor
12. Gyroscope
13. Pojav Controls
14. More Buttons
15. Hotbar Slot Controls

## Candidate modules (55; not implemented by this inventory)

### HUD and information
16. Coordinates HUD
17. Direction / Facing HUD
18. Biome HUD
19. Clock HUD
20. Stopwatch
21. Session Timer
22. Ping / Latency HUD
23. Memory Usage HUD
24. Battery HUD
25. Device Temperature HUD
26. Keystrokes HUD
27. Combo / Hit Counter (manual or training-only input)
28. Reach Display (local training measurement only)
29. CPS Graph
30. FPS Graph
31. Armor Status HUD
32. Durability HUD
33. Item Count HUD
34. Potion Effects HUD
35. Target Info Panel (visible game-provided data only)

### Visual and accessibility
36. Crosshair Presets
37. Crosshair Color & Opacity
38. Crosshair Dynamic Gap
39. Hit Marker (local visual feedback only)
40. Damage Flash Control
41. Camera Shake Control (where exposed by supported game settings)
42. View Bobbing Toggle (where exposed by supported game settings)
43. Low Fire Overlay
44. Clear Water Visual
45. Fullbright Accessibility Preset (resource-pack based)
46. Night Vision Visual Preset (resource-pack based)
47. Outline Theme Presets
48. Particle Density Presets (resource-pack based)
49. Weather Visual Presets (resource-pack based)
50. Entity Nameplate Scale (where supported by public UI/resource APIs)

### Controls and movement QoL
51. Toggle Sprint
52. Sprint Indicator
53. Sneak Toggle
54. Hold-to-Sneak
55. Tap-to-Use Helper
56. Hotbar Scroll Sensitivity
57. Hotbar Slot Highlight
58. Quick Eat Reminder
59. Offhand / Item Swap Button (only where the game exposes a supported action)
60. Touch Button Opacity Presets
61. Touch Button Scale Presets
62. Touch Layout Profiles
63. One-Handed Touch Layout
64. Left-Handed Layout
65. Safe-Area / Notch Offset
66. Gesture Conflict Guard

### Practice and local-world tools
67. Projectile Trajectory Preview (bow / trident / throwable; client-side estimate, visibly approximate)
68. Projectile Landing Marker (local training worlds only)
69. Aim Practice Overlay (visual practice aid; no automated aiming)
70. Reaction Timer
71. Click Timing Trainer
72. Combo Practice Counter
73. Mace Fall-Distance Trainer (local practice feedback)
74. Elytra Route Marker (user-placed waypoints)
75. Crystal / Combat Practice HUD (local training worlds only)
76. World Waypoints
77. Death Location Marker
78. Screenshot Marker
79. Practice Session Recorder (local events only)
80. Replay Notes / Clip Bookmarks (user-triggered)
81. Dummy / Target Practice Timer (no automated combat)

## Engineering rules

- Keep the launcher and official Minecraft installation intact; changes belong to the AetherPvP fork.
- Prefer public Android APIs, launcher-owned overlays, supported Bedrock resource-pack behavior, and documented native-mod interfaces.
- Do not invent game offsets, assume symbol stability, or call a module "working" until it is verified against the target Bedrock build.
- No anti-cheat bypass, packet manipulation, automated combat, aim assistance, reach extension, or public-server exploit behavior.
- Training-only visual feedback must be explicitly scoped to local/private practice and must not automate player actions.
- Resource-pack visuals must be independently switchable and must not silently alter global packs.
- Every module needs a stable ID, localized name/description, configuration schema, default-off state where appropriate, persisted settings, lifecycle cleanup, and a test.
- Borrowed open-source code must retain its license, copyright notices, and attribution. Do not copy proprietary or unlicensed code.
- Keep feature groups distinct: existing modules, launcher-side overlays, resource-pack presets, and native game-hook modules have different capability and compatibility requirements.

## Definition of done

A module is counted as implemented only after:
1. Its behavior is implemented (not just a toggle or placeholder).
2. Enable/disable and configuration persist across launcher restarts.
3. Overlay/native resources are released on disable, game exit, and process restart.
4. It does not break existing inbuilt or external modules.
5. It builds successfully and has a reproducible test or a clear device-test checklist.
6. Bedrock version limitations are documented.

Target: at least 60 implemented modules. Current verified inventory at the time this document was added: 15 existing modules; 55 candidates are a backlog, not completed features.
