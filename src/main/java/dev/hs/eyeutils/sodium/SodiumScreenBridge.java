package dev.hs.eyeutils.sodium;

import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.OptionPage;
import net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen;
import net.minecraft.client.gui.screens.Screen;

/** Isolated version-specific bridge for Sodium 0.9.3; never called without Sodium. */
public final class SodiumScreenBridge {
    private SodiumScreenBridge() {}
    public static Screen create(Screen parent) {
        if (ConfigManager.CONFIG != null) {
            for (var mod : ConfigManager.CONFIG.getModOptions()) {
                if (!"hs_eye_utils".equals(mod.configId())) continue;
                for (var page : mod.pages()) {
                    if (page instanceof OptionPage options) return VideoSettingsScreen.createScreen(parent, options);
                }
            }
        }
        return VideoSettingsScreen.createScreen(parent);
    }
}
