package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.features.CinematicCameraFeature;
import dev.hs.eyeutils.features.FovFeature;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.OrbitCameraFeature;
import dev.hs.eyeutils.features.ZoomFeature;
import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setPosition(Vec3 position);
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
    private void hs$applyFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        Minecraft mc=Minecraft.getInstance();
        cir.setReturnValue(FovFeature.adjust(cir.getReturnValue(), mc.player!=null && mc.level!=null, mc.player!=null && mc.player.isScoping(), mc.options.fov().get()));
    }
    @Inject(method = "calculateHudFov", at = @At("RETURN"), cancellable = true)
    private void hs$handFov(float partialTicks, CallbackInfoReturnable<Float> cir) {
        Minecraft mc=Minecraft.getInstance();
        if(dev.hs.eyeutils.compat.ModCompat.POLICY.zoom() && ConfigManager.get().zoom.affectHand && mc.player!=null && mc.level!=null && !mc.player.isScoping())
            cir.setReturnValue(ZoomFeature.apply(cir.getReturnValue()));
    }
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void hs$customCamera(float partialTicks, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (FreeCameraFeature.active(mc)) {
            FreeCameraFeature.apply(mc, (Camera)(Object)this, this::setPosition, this::setRotation);
        } else if (OrbitCameraFeature.active(mc)) {
            setPosition(OrbitCameraFeature.position(mc, partialTicks));
            setRotation(OrbitCameraFeature.yaw(), OrbitCameraFeature.pitch());
        } else if (CinematicCameraFeature.active(mc)) {
            var pose = CinematicCameraFeature.pose(mc, partialTicks);
            if (pose != null) { setPosition(pose.location()); setRotation(pose.yaw(), pose.pitch()); }
        } else if(dev.hs.eyeutils.compat.ModCompat.POLICY.fixed()&&mc.player!=null&&mc.level!=null&&!mc.options.getCameraType().isFirstPerson()&&ConfigManager.get().orbitCamera.thirdPersonDistanceEnabled){
            Camera camera=(Camera)(Object)this;Vec3 eye=mc.player.getEyePosition(partialTicks);double yaw=Math.toRadians(camera.yRot()),pitch=Math.toRadians(camera.xRot());
            Vec3 offset=new Vec3(Math.sin(yaw)*Math.cos(pitch),Math.sin(pitch),-Math.cos(yaw)*Math.cos(pitch)).scale(ConfigManager.get().orbitCamera.thirdPersonDistance);
            setPosition(CinematicCameraFeature.clip(mc,eye,eye.add(offset)));
        }
    }
}
