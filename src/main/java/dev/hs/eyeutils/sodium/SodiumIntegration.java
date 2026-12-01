package dev.hs.eyeutils.sodium;

import dev.hs.eyeutils.ui.EyeSettingsScreen;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Uses only the public Sodium config API, resolved when Sodium calls us. */
public final class SodiumIntegration {
    private SodiumIntegration() {}
    public static void register(Object builder, Class<?> api) {
        try {
            String prefix = "net.caffeinemc.mods.sodium.api.config.structure.";
            ClassLoader loader = api.getClassLoader();
            Class<?> optionsApi = Class.forName(prefix + "ModOptionsBuilder", false, loader);
            Class<?> pageApi = Class.forName(prefix + "ExternalPageBuilder", false, loader);
            Class<?> basePageApi = Class.forName(prefix + "PageBuilder", false, loader);
            Class<?> colorApi = Class.forName(prefix + "ColorThemeBuilder", false, loader);
            // Resolve all required methods before modifying the builder.
            var register = api.getMethod("registerOwnModOptions");
            var createColor = api.getMethod("createColorTheme");
            var createPage = api.getMethod("createExternalPage");
            var setColor = colorApi.getMethod("setBaseThemeRGB", int.class);
            var setTheme = optionsApi.getMethod("setColorTheme", colorApi);
            var setName = pageApi.getMethod("setName", Component.class);
            var setConsumer = pageApi.getMethod("setScreenConsumer", Consumer.class);
            var addPage = optionsApi.getMethod("addPage", basePageApi);
            Object page = createPage.invoke(builder);
            setName.invoke(page, Component.literal("HS Eye Utils"));
            Consumer<Screen> open = screen -> Minecraft.getInstance().gui.setScreen(new EyeSettingsScreen(screen));
            setConsumer.invoke(page, open);
            Object color = createColor.invoke(builder);
            setColor.invoke(color, 0x6300C2);
            Object options = register.invoke(builder);
            addPage.invoke(options, page);
            setTheme.invoke(options, color);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            System.getLogger(SodiumIntegration.class.getName()).log(System.Logger.Level.WARNING,
                "Integração opcional do Sodium indisponível; use o menu nativo (K).", failure);
        }
    }
}
