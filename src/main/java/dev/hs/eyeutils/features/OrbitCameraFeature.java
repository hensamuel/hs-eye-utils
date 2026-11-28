package dev.hs.eyeutils.features;

import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A third-person orbital camera which does not require changing entity rotation for rendering. */
public final class OrbitCameraFeature {
    private static Object currentLevel;
    private static CameraType previousType;
    private static float yaw, pitch;
    private static final Optics.Motion mouseFilter = new Optics.Motion();
    private static long lastMouseNanos;
    private static boolean poseInitialized;
    private static double lastLeft,lastForward,moveHeading;
    private static boolean moving, vanillaControl;

    private OrbitCameraFeature() { }

    public static boolean active(Minecraft mc) {
        return mc.player != null && mc.level != null && ConfigManager.get().orbitCamera.enabled
                && currentLevel==mc.level && poseInitialized && !mc.options.getCameraType().isFirstPerson() && !needsVanillaControl(mc);
    }
    private static boolean needsVanillaControl(Minecraft mc) {
        return mc.player.isPassenger() || mc.player.isFallFlying() || mc.player.isScoping();
    }
    public static void setEnabled(Minecraft mc, boolean enabled) {
        boolean wasEnabled = ConfigManager.get().orbitCamera.enabled;
        if (enabled == wasEnabled) return;
        if (enabled) {
            if (mc.player == null || mc.level == null) return;
            FreeCameraFeature.setEnabled(mc, false);
            CinematicCameraFeature.setEnabled(mc, false);
            previousType = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            currentLevel = mc.level;
            yaw = mc.player.getYRot();
            pitch = mc.player.getXRot();
            resetMouse();
            moving=false;
            vanillaControl=false;
            poseInitialized = true;
            ConfigManager.get().orbitCamera.enabled = true;
        } else {
            ConfigManager.get().orbitCamera.enabled = false;
            if (wasEnabled && previousType != null && mc.level == currentLevel)
                mc.options.setCameraType(previousType);
            previousType = null;
            currentLevel = null;
            poseInitialized = false;
        }
        ConfigManager.save();
    }
    public static void toggle(Minecraft mc) { setEnabled(mc, !ConfigManager.get().orbitCamera.enabled); }
    public static void resetTransient() {
        currentLevel = null;
        previousType = null;
        poseInitialized = false;
        moving=false;
        lastLeft=lastForward=moveHeading=0;
        vanillaControl=false;
        resetMouse();
    }
    public static void initIfNeeded(Minecraft mc) {
        if (mc.player == null || mc.level == null || !ConfigManager.get().orbitCamera.enabled) return;
        if (currentLevel == mc.level && poseInitialized) {
            if (mc.options.getCameraType().isFirstPerson()) {
                // F5 must not be overridden again by the held orbital state.
                ConfigManager.get().orbitCamera.enabled=false;
                resetTransient();ConfigManager.save();return;
            }
            if (needsVanillaControl(mc)) { vanillaControl=true;moving=false;resetMouse();return; }
            if (vanillaControl) {
                yaw=mc.player.getYRot();pitch=mc.player.getXRot();
                resetMouse();vanillaControl=false;moving=false;
            }
            return;
        }
        currentLevel = mc.level;
        previousType = mc.options.getCameraType();
        mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        yaw = mc.player.getYRot();
        pitch = mc.player.getXRot();
        resetMouse();
        moving=false;
        vanillaControl=false;
        poseInitialized = true;
    }
    private static void resetMouse() {mouseFilter.reset();lastMouseNanos=0;}
    public static void mouse(double deltaYaw, double deltaPitch) {
        EyeConfig.OrbitCamera cfg = ConfigManager.get().orbitCamera;
        long now=System.nanoTime();
        double dt=lastMouseNanos==0?1d/60:Optics.clamp((now-lastMouseNanos)/1e9,0,.1);
        lastMouseNanos=now;
        double[] movement=mouseFilter.apply(deltaYaw,deltaPitch,cfg.mouseSpeed,cfg.mouseSmoothing,dt);
        yaw = (float)Optics.angleDelta(0,yaw + movement[0]);
        pitch = Math.clamp(pitch + (float)movement[1], -89.9f, 89.9f);
    }
    public static float yaw() { return yaw; }
    public static float pitch() { return pitch; }

    public static Vec3 position(Minecraft mc, float partialTicks) {
        Vec3 eye = mc.player.getEyePosition(partialTicks);
        float y = (float) Math.toRadians(yaw);
        float p = (float) Math.toRadians(pitch);
        Vec3 forward = new Vec3(-Math.sin(y) * Math.cos(p), -Math.sin(p), Math.cos(y) * Math.cos(p));
        double max = ConfigManager.get().orbitCamera.distance;
        Vec3 desired = eye.subtract(forward.scale(max));
        // Multiple parallel rays keep the camera volume out of corners and thin obstacles.
        double clearance=max;
        double[][] offsets={{0,0,0},{.12,0,0},{-.12,0,0},{0,.12,0},{0,-.12,0},{0,0,.12},{0,0,-.12}};
        for(double[] o:offsets){
            Vec3 start=eye.add(o[0],o[1],o[2]),end=desired.add(o[0],o[1],o[2]);
            var hit=mc.level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mc.player));
            if(hit.getType()==HitResult.Type.BLOCK)
                clearance=Math.min(clearance,Math.max(0,Math.sqrt(start.distanceToSqr(hit.getLocation()))-.12));
        }
        return eye.subtract(forward.scale(clearance));
    }
    /** Align the player to the camera only while vanilla attack/use input is held. */
    public static boolean aimForInteraction(Minecraft mc){
        if(!active(mc)||moving||movementKeysDown(mc)||mc.gui.screen()!=null||!interactionHeld(mc))return false;
        mc.player.setYRot((float)(mc.player.getYRot()+Optics.angleDelta(mc.player.getYRot(),yaw)));
        mc.player.setYHeadRot(mc.player.getYRot());
        mc.player.setYBodyRot(mc.player.getYRot());
        mc.player.setXRot(pitch);
        return true;
    }
    private static boolean interactionHeld(Minecraft mc){
        return mc.options.keyAttack.isDown() || mc.options.keyUse.isDown();
    }
    private static boolean movementKeysDown(Minecraft mc){
        return mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
            || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown();
    }
    /** Called immediately after keyboard input is sampled, before vanilla movement. */
    public static net.minecraft.world.phys.Vec2 movement(Minecraft mc,net.minecraft.world.phys.Vec2 input){
        if(!active(mc)||!ConfigManager.get().orbitCamera.cameraRelativeMovement||mc.gui.screen()!=null
                ||mc.player.isPassenger()||mc.player.isFallFlying()){moving=false;return input;}
        double length=Math.hypot(input.x,input.y);
        if(length<1e-6){moving=false;return input;}
        if(!moving || !ConfigManager.get().orbitCamera.lockMovementHeading || Math.abs(input.x-lastLeft)>1e-4 || Math.abs(input.y-lastForward)>1e-4)
            moveHeading=Optics.movementYaw(yaw,input.x,input.y);
        lastLeft=input.x;lastForward=input.y;moving=true;
        // During interaction, aim at the camera without changing the chosen world-space path.
        // Otherwise face the travel direction. Derive movement from the actual resulting yaw.
        double targetYaw=interactionHeld(mc)?yaw:moveHeading;
        float facing=(float)(mc.player.getYRot()+Optics.angleDelta(mc.player.getYRot(),targetYaw));
        mc.player.setYRot(facing);
        mc.player.setYHeadRot(facing);
        mc.player.setYBodyRot(facing);
        if(interactionHeld(mc)||mc.player.isSwimming())mc.player.setXRot(pitch);
        double[] relative=Optics.relativeInput(mc.player.getYRot(),moveHeading,Math.min(1,length));
        return new net.minecraft.world.phys.Vec2((float)relative[0],(float)relative[1]);
    }
}
