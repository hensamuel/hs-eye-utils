package dev.hs.eyeutils.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.CinematicCameraFeature;
import dev.hs.eyeutils.features.ZoomFeature;
import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suppress world camera walk-bob/hurt-shake only while fixed camera is active. */
@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "bobView", at = @At("HEAD"), cancellable = true)
    private void hs$noWalkBob(CameraRenderState state, PoseStack stack, CallbackInfo ci) {
        if (FreeCameraFeature.skipBob(Minecraft.getInstance()) || CinematicCameraFeature.stableView(Minecraft.getInstance())
                || (ConfigManager.get().zoom.reduceBob && ZoomFeature.active())) ci.cancel();
    }
    @Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
    private void hs$noHurtBob(CameraRenderState state, PoseStack stack, CallbackInfo ci) {
        if (FreeCameraFeature.skipHurtShake(Minecraft.getInstance()) || CinematicCameraFeature.stableView(Minecraft.getInstance())) ci.cancel();
    }
}
