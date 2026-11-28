package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.features.OrbitCameraFeature;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.features.ZoomFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Zoom scales accumulated input before vanilla sensitivity and pitch clamping. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;
    @Unique private float hs$initialYaw, hs$initialPitch;
    @Unique private boolean hs$mouseCaptured,hs$orbitCaptured,hs$fixedWalking;
    @Unique private float hs$oldYaw,hs$oldPitch,hs$headYaw,hs$bodyYaw;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void hs$zoomWheel(long handle, double xoffset, double yoffset, CallbackInfo ci) {
        if (minecraft.player == null || minecraft.gui.screen()!=null)return;
        if(ZoomFeature.scroll(yoffset)){ci.cancel();return;}
        var modifier=dev.hs.eyeutils.HsEyeUtilsClient.CAMERA_DISTANCE;
        if(modifier!=null&&modifier.isDown()&&!minecraft.options.getCameraType().isFirstPerson()&&!dev.hs.eyeutils.features.FreeCameraFeature.active(minecraft)&&!dev.hs.eyeutils.features.CinematicCameraFeature.active(minecraft)){
            var c=dev.hs.eyeutils.config.ConfigManager.get().orbitCamera;
            if(OrbitCameraFeature.active(minecraft))c.distance=dev.hs.eyeutils.features.Optics.wheel(c.distance,.15,yoffset,2,100);
            else {c.thirdPersonDistanceEnabled=true;c.thirdPersonDistance=dev.hs.eyeutils.features.Optics.wheel(c.thirdPersonDistance,.15,yoffset,2,100);}
            dev.hs.eyeutils.config.ConfigManager.save();ci.cancel();
        }
    }
    @Inject(method = "turnPlayer", at = @At("HEAD"))
    private void hs$beforeTurning(double delta, CallbackInfo ci) {
        hs$orbitCaptured=false;
        hs$fixedWalking=false;
        hs$mouseCaptured = minecraft.player != null && minecraft.gui.screen() == null;
        if (!hs$mouseCaptured) { ZoomFeature.clearMouse(); return; }
        if (minecraft.player.isScoping()) ZoomFeature.clearMouse();
        else if (ModCompat.POLICY.zoom()) {
            double[] adjusted = ZoomFeature.mouse(accumulatedDX, accumulatedDY);
            accumulatedDX=adjusted[0]; accumulatedDY=adjusted[1];
        }
        hs$initialYaw = minecraft.player.getYRot();
        hs$initialPitch = minecraft.player.getXRot();
        hs$orbitCaptured=OrbitCameraFeature.active(minecraft);
        hs$fixedWalking=FreeCameraFeature.walking(minecraft);
        if(hs$orbitCaptured){
            hs$oldYaw=minecraft.player.yRotO;hs$oldPitch=minecraft.player.xRotO;
            hs$headYaw=minecraft.player.getYHeadRot();hs$bodyYaw=minecraft.player.yBodyRot;
            // Sample vanilla sensitivity without hitting the entity's pitch limit.
            minecraft.player.setXRot(0);
        }
    }
    @Inject(method = "turnPlayer", at = @At("RETURN"))
    private void hs$afterTurning(double delta, CallbackInfo ci) {
        if (!hs$mouseCaptured || minecraft.player == null) return;
        hs$mouseCaptured = false;
        float dy = minecraft.player.getYRot() - hs$initialYaw;
        float dp = minecraft.player.getXRot() - (hs$orbitCaptured?0:hs$initialPitch);
        if (hs$fixedWalking) {
            // Do not let mouse-look overwrite the keyboard-controlled travel facing.
            minecraft.player.setYRot(hs$initialYaw);
            minecraft.player.setYHeadRot(hs$initialYaw);
            minecraft.player.setYBodyRot(hs$initialYaw);
            hs$fixedWalking=false;
        }
        if (hs$orbitCaptured) {
            OrbitCameraFeature.mouse(dy, dp);
            // Camera movement must not turn the real player in this mode.
            minecraft.player.setYRot(hs$initialYaw);
            minecraft.player.setXRot(hs$initialPitch);
            minecraft.player.yRotO=hs$oldYaw; minecraft.player.xRotO=hs$oldPitch;
            minecraft.player.setYHeadRot(hs$headYaw);minecraft.player.setYBodyRot(hs$bodyYaw);
            hs$orbitCaptured=false;
            OrbitCameraFeature.aimForInteraction(minecraft);
        }
    }
}
