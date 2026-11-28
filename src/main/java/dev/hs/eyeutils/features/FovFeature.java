package dev.hs.eyeutils.features;

import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.compat.ModCompat;

/** Projection only. Never changes player speed, movement input, attributes or effects. */
public final class FovFeature {
    private FovFeature() {}
    public static float adjust(float vanilla, boolean inWorld, boolean scoping, float baseline) {
        if(!inWorld || scoping)return vanilla;
        var cfg=ConfigManager.get().fov;
        var cinema=ConfigManager.get().cinematic;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(CinematicCameraFeature.active(mc)&&cinema.preset==dev.hs.eyeutils.config.EyeConfig.CameraPreset.CUSTOM&&cinema.customFov>=30){
            return ModCompat.POLICY.zoom()?ZoomFeature.apply((float)cinema.customFov):Optics.rescaleFov(vanilla,(float)cinema.customFov,baseline);
        }
        // Absolute angle when HEU owns zoom; relative optical scaling when an external mod owns it.
        if (!ModCompat.POLICY.zoom()) {
            return cfg.enabled ? Optics.rescaleFov(vanilla,cfg.degrees,baseline) : vanilla;
        }
        return ZoomFeature.apply(cfg.enabled?cfg.degrees:vanilla);
    }
}
