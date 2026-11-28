package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Lightmap;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fullbright via the client lightmap's night-vision channel; no MobEffect is added. */
@Mixin(Lightmap.class)
public abstract class LightmapMixin {
    private boolean hs$nightVisionWasActive;

    @Inject(method = "render", at = @At("HEAD"))
    private void hs$nightVision(LightmapRenderState state, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        boolean enabled = ConfigManager.get().nightVision.enabled && mc.player != null && mc.level != null;
        if (enabled) {
            state.nightVisionEffectIntensity = Math.max(1.0f, state.nightVisionEffectIntensity);
            state.needsUpdate = true;
        } else if (hs$nightVisionWasActive) {
            // Make sure the client rebuilds the lightmap when turned off.
            state.needsUpdate = true;
        }
        hs$nightVisionWasActive = enabled;
    }
}
