# 0.8.0 (SemVer)
- Independent draggable cubic Bézier curves for zoom entry and exit; presets, persistent values, existing fade duration controls. Scroll retains the prior smooth transition. Curves represent normalized progress in logarithmic magnification, not absolute FOV.
- HOLD zoom reads key state at render time; preserves previous factor and 80/200 ms defaults.
- Adaptive cinematic presets: more direct sight at extreme pitch, blend toward real look in narrow spaces, existing wall collision and custom preset retained. Can disable adaptive view.
- B orbit: transform keyboard input before movement, face travel direction, keep camera rotation independent. Default heading lock retains direction while same movement keys are held; changing direction keys recomputes relative to camera. Optional continuous camera-relative steering. Riding and elytra flight retain vanilla input.
- All new labels in pt_br, en_us, es_es, es_mx. No dependency or license change.

Validation: structural tests and standalone OpticsTest on Java 21. Full Gradle/JDK 25 build and Minecraft integration tests pending. Test diagonals, reversing, walking while orbiting, stairs, swimming, sprinting, third-person transitions, wall collision, high/low pitch, quick press/release of zoom and both settings menus. Existing update is an overlay; local assets and libs are not replaced.
