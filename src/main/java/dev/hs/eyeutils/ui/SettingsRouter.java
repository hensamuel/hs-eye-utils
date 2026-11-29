package dev.hs.eyeutils.ui;

import dev.hs.eyeutils.platform.PlatformServices;

import net.minecraft.client.Minecraft;

/** The native menu is always available. Sodium is an independent, optional route. */
public final class SettingsRouter {
    private SettingsRouter() {}

    public static boolean hasSodium() {
        return PlatformServices.get().isModLoaded("sodium");
    }

    public static void open(Minecraft mc) {
        mc.gui.setScreen(new EyeSettingsScreen(mc.gui.screen()));
    }

    /** Only resolve Sodium classes when the player explicitly selects the Sodium route. */
    public static boolean openSodium(Minecraft mc) {
        if (!hasSodium()) return false;
        try {
            mc.gui.setScreen(dev.hs.eyeutils.sodium.SodiumScreenBridge.create(mc.gui.screen()));
            return true;
        } catch (LinkageError | RuntimeException failure) {
            System.err.println("[HS Eye Utils] Sodium settings unavailable: " + failure);
            return false;
        }
    }
}
