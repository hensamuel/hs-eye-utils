package dev.hs.eyeutils.features;

import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Frozen world-space pose. Player movement and mouse-look still work normally. */
public final class FreeCameraFeature {
    private static Vec3 anchor;
    private static float yaw, pitch;
    private static Object anchoredLevel;
    private static CameraType previousType;
    private static Vec3 remembered;
    private static float rememberedYaw,rememberedPitch;
    private static Object rememberedLevel;

    private FreeCameraFeature() { }

    public static boolean enabled(Minecraft mc) {
        return ModCompat.POLICY.fixed() && mc.player != null && mc.level != null && ConfigManager.get().freeCamera.enabled;
    }
    public static void setEnabled(Minecraft mc, boolean enable) {
        if (!ModCompat.POLICY.fixed()) return;
        if (enable == enabled(mc)) return;
        if (enable) {
            if (mc.player == null || mc.level == null) return;
            OrbitCameraFeature.setEnabled(mc, false);
            CinematicCameraFeature.setEnabled(mc, false);
            previousType = mc.options.getCameraType();
            // Snapshot the actual rendered camera on key press BEFORE switching perspective.
            // This prevents the first following third-person frame from becoming our anchor.
            Camera previousCamera = mc.gameRenderer.mainCamera();
            if (previousCamera.isInitialized()) {
                anchor = previousCamera.position();
                yaw = previousCamera.yRot();
                pitch = previousCamera.xRot();
            } else {
                anchor = mc.player.getEyePosition();
                yaw = mc.player.getYRot();
                pitch = mc.player.getXRot();
            }
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            anchoredLevel = mc.level;
            remembered=anchor;rememberedYaw=yaw;rememberedPitch=pitch;rememberedLevel=anchoredLevel;
            ConfigManager.get().freeCamera.enabled = true;
        } else {
            ConfigManager.get().freeCamera.enabled = false;
            if (previousType != null) mc.options.setCameraType(previousType);
            anchor = null;
            anchoredLevel = null;
            previousType = null;
        }
        ConfigManager.save();
    }
    public static void recall(Minecraft mc){
        if(!ModCompat.POLICY.fixed()||remembered==null||rememberedLevel!=mc.level)return;
        var p=remembered;float y=rememberedYaw,x=rememberedPitch;
        if(!enabled(mc))setEnabled(mc,true);
        if(enabled(mc)){anchor=remembered=p;yaw=rememberedYaw=y;pitch=rememberedPitch=x;rememberedLevel=mc.level;}
    }
    public static void toggle(Minecraft mc) { setEnabled(mc, !enabled(mc)); }
    /** On disconnection, reset active anchor without restoring camera options on another world. */
    public static void reset() {
        remembered=null;rememberedLevel=null;
        anchor = null;
        anchoredLevel = null;
        previousType = null;
        ConfigManager.get().freeCamera.enabled = false;
    }
    public static boolean active(Minecraft mc) {
        if (ConfigManager.get().freeCamera.enabled && anchoredLevel != mc.level) reset();
        return enabled(mc);
    }
    public static void apply(Minecraft mc, Camera cam, java.util.function.Consumer<Vec3> move,
                             java.util.function.BiConsumer<Float,Float> rotate) {
        if (!active(mc)) return;
        if (anchor == null) return;
        move.accept(anchor);
        rotate.accept(yaw, pitch);
    }
    /** Face the direction of travel while keeping the anchored camera completely independent. */
    public static boolean walking(Minecraft mc){
        return active(mc)&&mc.gui.screen()==null&&!mc.player.isPassenger()&&!mc.player.isFallFlying()&&!mc.player.isScoping()
            && ((mc.options.keyUp.isDown()!=mc.options.keyDown.isDown()) || (mc.options.keyLeft.isDown()!=mc.options.keyRight.isDown()))
            && !mc.options.keyAttack.isDown()&&!mc.options.keyUse.isDown();
    }
    public static net.minecraft.world.phys.Vec2 movement(Minecraft mc,net.minecraft.world.phys.Vec2 input){
        if(!active(mc)||mc.gui.screen()!=null||mc.player.isPassenger()||mc.player.isFallFlying()||mc.player.isScoping())return input;
        double length=Math.hypot(input.x,input.y);
        if(length<1e-6)return input;
        double heading=Optics.movementYaw(yaw,input.x,input.y);
        if(!mc.options.keyAttack.isDown()&&!mc.options.keyUse.isDown()){
            float facing=(float)(mc.player.getYRot()+Optics.angleDelta(mc.player.getYRot(),heading));
            mc.player.setYRot(facing);
            mc.player.setYHeadRot(facing);
            mc.player.setYBodyRot(facing);
        }
        double[] relative=Optics.relativeInput(mc.player.getYRot(),heading,Math.min(1,length));
        return new net.minecraft.world.phys.Vec2((float)relative[0],(float)relative[1]);
    }
    public static boolean skipBob(Minecraft mc) {
        return active(mc) && ConfigManager.get().freeCamera.removeBobbing;
    }
    public static boolean skipHurtShake(Minecraft mc) {
        return active(mc) && ConfigManager.get().freeCamera.removeHurtShake;
    }
}
