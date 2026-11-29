package dev.hs.eyeutils.compat;

import dev.hs.eyeutils.platform.PlatformServices;

import net.minecraft.network.chat.Component;

/** Client-side, immutable for this launch. No external mod classes are linked. */
public final class ModCompat {
    private ModCompat() {}
    public static final CompatibilityPolicy POLICY = CompatibilityPolicy.detect(PlatformServices.get()::isModLoaded);
    public static Component delegated(String provider) {
        return Component.translatable("heu.compat.delegated", provider);
    }
    public static Component label(Component original, String provider) {
        return provider == null ? original : Component.translatable("heu.compat.option", original, provider);
    }
    public static void log() {
        if (!POLICY.zoom()) System.out.println("[HS Eye Utils] Zoom delegated to " + POLICY.zoomProvider());
        if (!POLICY.food()) System.out.println("[HS Eye Utils] Food HUD delegated to " + POLICY.foodProvider());
        if (!POLICY.fixed()) System.out.println("[HS Eye Utils] Fixed camera delegated to " + POLICY.fixedProvider());
    }
}
