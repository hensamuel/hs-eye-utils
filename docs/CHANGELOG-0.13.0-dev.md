# HS Eye Utils 0.13.0-dev

Experimental; build and Minecraft gameplay validation required.

- Native settings expanded with scrolling, arrow navigation and tooltips. Zoom, Cameras and Cinema no longer use separate advanced pages.
- Sodium offers one external page redirect to the native menu.
- Eye Inspect automatically delegates to Jade, including client requests, without overwriting the saved enabled preference.
- Zoom limit 128x; fresh configurations use 37.65x initial, 6x minimum, 64x default maximum, 35% scroll step, 1.30 mouse sensitivity and 0.25 smoothing.
- HUD defaults: 10 px icons, discrete background enabled, original icon colors.
- Inspector: custom accent, background, title colors and panel width, with existing opacity and position settings.
- Cinematic camera: smooth interpolated target/pitch and velocity-based lead for flight and riding. Collision uses actual eye position and does not overwrite the unconstrained smoothed trajectory.
- Schema 15 retains existing settings; new factory defaults apply to new configurations. Exact zoom timeline values from screenshots were not fully specified; existing timelines are preserved.

## Validation

Run `python3 tests/verify_source.py`, `./gradlew clean build`, then `./gradlew runClient`. Test native menu with and without Sodium/Jade, small GUI sizes, zoom up to 128x, inspect inventory and color/width changes, elytra and mount transitions. No completed Gradle or in-game validation was performed in the GitHub editing environment.
