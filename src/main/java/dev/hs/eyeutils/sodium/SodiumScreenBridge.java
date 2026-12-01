package dev.hs.eyeutils.sodium;

import net.minecraft.client.gui.screens.Screen;

/** Optional reverse route; no Sodium class is linked during compilation. */
public final class SodiumScreenBridge {
    private SodiumScreenBridge() {}
    public static Screen create(Screen parent) {
        try {
            Class<?> screen = Class.forName("net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen");
            return Screen.class.cast(screen.getMethod("createScreen", Screen.class).invoke(null, parent));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Menu Sodium indisponível", failure);
        }
    }
}
