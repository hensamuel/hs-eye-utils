package dev.hs.eyeutils.compat;

import java.util.function.Predicate;

/** Pure presence-based policy. External mods own only explicitly overlapping features. */
public record CompatibilityPolicy(String zoomProvider, String foodProvider, String fixedProvider) {
    public static CompatibilityPolicy detect(Predicate<String> loaded) {
        boolean cameraUtils = loaded.test("camerautils");
        return new CompatibilityPolicy(loaded.test("zoomify") ? "Zoomify" : cameraUtils ? "Camera Utils" : null,
                loaded.test("appleskin") ? "AppleSkin" : null, cameraUtils ? "Camera Utils" : null);
    }
    public boolean zoom() { return zoomProvider == null; }
    public boolean food() { return foodProvider == null; }
    public boolean fixed() { return fixedProvider == null; }
}
