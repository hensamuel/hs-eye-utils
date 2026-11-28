package dev.hs.eyeutils.sodium;

import dev.hs.eyeutils.ui.EyeSettingsScreen;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Optional entrypoint: one configuration interface, no duplicate Sodium settings. */
public final class SodiumIntegration implements ConfigEntryPoint {
    @Override public void registerConfigLate(ConfigBuilder b) {
        var options=b.registerOwnModOptions().setColorTheme(b.createColorTheme().setBaseThemeRGB(0x6300C2));
        options.addPage(b.createExternalPage().setName(Component.literal("HS Eye Utils"))
            .setScreenConsumer(screen -> Minecraft.getInstance().gui.setScreen(new EyeSettingsScreen(screen))));
    }
}
