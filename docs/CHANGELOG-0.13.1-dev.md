# HS Eye Utils 0.13.1-dev

Release candidate for the first public release. No additional features or configuration schema changes.

## Fixed camera

- Keep world-space position and orientation frozen while active.
- Restore vanilla WASD, including strafing and backward walking.
- Restore normal player mouse-look while walking.
- Restrict camera-relative movement and mouse capture to the orbital camera.
- Preserve fixed-camera recall, perspective restoration, bobbing and hurt-shake settings.
- Leave orbital and cinematic camera behavior unchanged.

## Release validation

Run `python3 tests/verify_source.py`, `./gradlew clean build`, then `./gradlew runClient`. Test C with W/A/S/D, diagonal movement, sprint, sneak, jump and mouse-look while walking; verify the anchor stays unchanged. Test B with relative movement and free mouse orbit, switching between C/B/G and F5, and recall. Verify zoom, HUD and Inspect with and without Sodium/Jade before publishing. Source changes do not constitute a successful Gradle build or gameplay test.
