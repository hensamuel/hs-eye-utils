package dev.hs.eyeutils;

import dev.hs.eyeutils.compat.ModCompat;
import static dev.hs.eyeutils.i18n.Lang.tr;
import com.mojang.blaze3d.platform.InputConstants;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.features.CinematicCameraFeature;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.OrbitCameraFeature;
import dev.hs.eyeutils.features.ZoomFeature;
import dev.hs.eyeutils.ui.SettingsRouter;
import dev.hs.eyeutils.hud.EyeHud;
import dev.hs.eyeutils.hud.TargetInspector;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Available key mappings are registered with vanilla Controls; delegated features register none. */
public final class HsEyeUtilsClient implements ClientModInitializer {
    public static final String MOD_ID = "hs_eye_utils";
    public static KeyMapping ZOOM;
    public static KeyMapping CAMERA_DISTANCE;
    private static KeyMapping recallCamera;
    private static KeyMapping settings, nightVision, petVision, freeCamera, orbitCamera, cinematic, fov, inspector;
    private static boolean fixedHoldPrevious, orbitHoldPrevious, cinematicHoldPrevious;

    @Override
    public void onInitializeClient() {
        ModCompat.log();
        ConfigManager.load();
        FreeCameraFeature.reset(); // camera anchors are world-specific, never restored from JSON
        CinematicCameraFeature.reset();
        ConfigManager.save();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
        settings = key("config", InputConstants.KEY_K, category);
        nightVision = key("night_vision", InputConstants.KEY_N, category);
        petVision = key("pet_vision", InputConstants.KEY_P, category);
        ZOOM = ModCompat.POLICY.zoom() ? key("zoom", InputConstants.KEY_Z, category) : null;
        freeCamera = ModCompat.POLICY.fixed() ? key("free_camera", InputConstants.KEY_C, category) : null;
        CAMERA_DISTANCE=ModCompat.POLICY.fixed()?key("camera_distance_modifier",InputConstants.getKey("key.keyboard.left.alt").getValue(),category):null;
        recallCamera=ModCompat.POLICY.fixed()?key("camera_recall",-1,category):null;
        orbitCamera = key("orbit_camera", InputConstants.KEY_B, category);
        cinematic = key("cinematic_camera", InputConstants.KEY_G, category);
        fov = key("fov", InputConstants.KEY_V, category);
        ClientTickEvents.END_CLIENT_TICK.register(HsEyeUtilsClient::tick);
        EyeHud.register();
        TargetInspector.register();
        dev.hs.eyeutils.inspect.InspectClient.register();
        inspector = key("inspector", InputConstants.KEY_I, category);
    }
    private static KeyMapping key(String id, int key, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key." + MOD_ID + "." + id, InputConstants.Type.KEYBOARD, key, category));
    }
    private static void tick(Minecraft mc) {
        dev.hs.eyeutils.inspect.InspectClient.tick(mc);
        while (settings.consumeClick()) {
            if (mc.gui.screen() == null) SettingsRouter.open(mc);
        }
        if (mc.player == null || mc.level == null) {
            while (inspector.consumeClick()) { }
            FreeCameraFeature.reset();
            OrbitCameraFeature.resetTransient();
            CinematicCameraFeature.reset();
            ZoomFeature.resetTransient();
            fixedHoldPrevious = orbitHoldPrevious = cinematicHoldPrevious = false;
            return;
        }
        while (nightVision.consumeClick()) {
            if (mc.gui.screen() != null) continue;
            ConfigManager.get().nightVision.enabled = !ConfigManager.get().nightVision.enabled;
            ConfigManager.save();
            notifyPlayer(mc, tr("heu.text.visao_noturna_d6cf5"), ConfigManager.get().nightVision.enabled);
        }
        while (petVision.consumeClick()) {
            if (mc.gui.screen() != null) continue;
            ConfigManager.get().petVision.enabled = !ConfigManager.get().petVision.enabled;
            ConfigManager.save();
            notifyPlayer(mc, "Pet Vision", ConfigManager.get().petVision.enabled);
        }
        while (fov.consumeClick()) {
            if (mc.gui.screen() != null) continue;
            ConfigManager.get().fov.enabled = !ConfigManager.get().fov.enabled;
            ConfigManager.save();
            notifyPlayer(mc, "FOV+", ConfigManager.get().fov.enabled);
        }
        boolean playing = mc.gui.screen() == null;
        while (inspector.consumeClick()) if (playing) {
            ConfigManager.get().inspector.enabled = !ConfigManager.get().inspector.enabled;
            ConfigManager.save();
            notifyPlayer(mc,"Eye Inspect",ConfigManager.get().inspector.enabled);
        }
        if (ZOOM != null) {
            ZoomFeature.setKeyHeld(playing && ZOOM.isDown());
            while (ZOOM.consumeClick()) if (playing) ZoomFeature.onClick();
            ZoomFeature.tick();
        }

        EyeConfig cfg = ConfigManager.get();
        if(recallCamera!=null)while(recallCamera.consumeClick())if(playing)FreeCameraFeature.recall(mc);
        if (freeCamera != null && cfg.freeCamera.activation == EyeConfig.Activation.TOGGLE) {
            while (freeCamera.consumeClick()) if (playing) FreeCameraFeature.toggle(mc);
        } else if (freeCamera != null) {
            // Consume click bookkeeping even in hold mode.
            while (freeCamera.consumeClick()) { }
            boolean down = playing && freeCamera.isDown();
            if (down != fixedHoldPrevious) FreeCameraFeature.setEnabled(mc, down);
            fixedHoldPrevious = down;
        }
        if (cfg.orbitCamera.activation == EyeConfig.Activation.TOGGLE) {
            while (orbitCamera.consumeClick()) if (playing) OrbitCameraFeature.toggle(mc);
        } else {
            while (orbitCamera.consumeClick()) { }
            boolean down = playing && orbitCamera.isDown();
            if (down != orbitHoldPrevious) OrbitCameraFeature.setEnabled(mc, down);
            orbitHoldPrevious = down;
        }
        if (cfg.cinematic.activation == EyeConfig.Activation.TOGGLE) {
            while (cinematic.consumeClick()) if (playing) CinematicCameraFeature.toggle(mc);
        } else {
            while (cinematic.consumeClick()) { }
            boolean down = playing && cinematic.isDown();
            if (down != cinematicHoldPrevious) CinematicCameraFeature.setEnabled(mc, down);
            cinematicHoldPrevious = down;
        }
        CinematicCameraFeature.tick(mc);
        OrbitCameraFeature.initIfNeeded(mc);

    }
    private static void notifyPlayer(Minecraft mc, String label, boolean enabled) {
        mc.player.sendOverlayMessage(Component.literal("HS Eye Utils | " + label + ": "
                + (enabled ? tr("heu.text.ativado_b511a") : tr("heu.text.desativado_11a5b"))));
    }
}
