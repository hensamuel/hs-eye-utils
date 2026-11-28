package dev.hs.eyeutils.features;

import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Framing and camera collision run purely on the client, never on the player entity. */
public final class CinematicCameraFeature {
    private static Object level, player;
    private static CameraType previous;
    private static Vec3 smoothed, smoothEye, smoothVelocity;
    private static double smoothPitch;
    private static Object vehicle;
    private static double smoothedYaw, smoothedPitch, heading;
    private static long lastFrame;
    private CinematicCameraFeature() {}

    public static boolean active(Minecraft mc) {
        return mc.player!=null && mc.level!=null && level==mc.level && ConfigManager.get().cinematic.enabled;
    }
    public static void setEnabled(Minecraft mc, boolean enabled) {
        if(ConfigManager.get().cinematic.enabled==enabled)return;
        if(enabled){
            if(mc.player==null||mc.level==null)return;
            FreeCameraFeature.setEnabled(mc,false);OrbitCameraFeature.setEnabled(mc,false);
            previous=mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            level=mc.level;player=null;smoothed=null;lastFrame=0;
        }else{
            if(level==mc.level&&previous!=null)mc.options.setCameraType(previous);
            level=null;player=null;previous=null;smoothed=null;lastFrame=0;
        }
        ConfigManager.get().cinematic.enabled=enabled;ConfigManager.save();
    }
    public static void toggle(Minecraft mc){setEnabled(mc,!ConfigManager.get().cinematic.enabled);}
    public static void reset(){
        ConfigManager.get().cinematic.enabled=false;
        level=null;player=null;previous=null;smoothed=null;lastFrame=0;
    }
    public static void tick(Minecraft mc){
        if(!ConfigManager.get().cinematic.enabled)return;
        if(level!=mc.level){reset();return;}
        // F5 back to first person exits the cinematic mode; don't fight vanilla perspective controls.
        if(mc.options.getCameraType().isFirstPerson()){
            reset();ConfigManager.save();
        }
    }
    public static boolean stableView(Minecraft mc){return active(mc)&&ConfigManager.get().cinematic.stableView;}
    public record Pose(Vec3 location,float yaw,float pitch){}
    public static Pose pose(Minecraft mc,float partialTicks){
        if(!active(mc))return null;
        var c=ConfigManager.get().cinematic;
        Vec3 eye=mc.player.getEyePosition(partialTicks);
        long now=System.nanoTime();
        double dt=lastFrame==0?1d/60:Optics.clamp((now-lastFrame)/1e9,0,.1);lastFrame=now;
        boolean snap=smoothed==null||smoothEye==null||player!=mc.player||smoothEye.distanceToSqr(eye)>1600;
        player=mc.player;
        boolean movingFast=mc.player.isFallFlying()||mc.player.isPassenger();
        double a=snap?1:Optics.follow(dt,movingFast?Math.max(.55,c.smoothing):c.smoothing);
        var currentVehicle=mc.player.getVehicle();
        Vec3 velocity=currentVehicle==null?mc.player.getDeltaMovement():currentVehicle.getDeltaMovement();
        if(snap||vehicle!=currentVehicle||smoothVelocity==null)smoothVelocity=velocity;
        else smoothVelocity=smoothVelocity.add(velocity.subtract(smoothVelocity).scale(Optics.follow(dt,.65)));
        vehicle=currentVehicle;
        Vec3 predicted=eye.add(movingFast?smoothVelocity.scale(.65):Vec3.ZERO);
        smoothEye=snap?predicted:smoothEye.add(predicted.subtract(smoothEye).scale(a));
        // Track the interpolated entity angles, independently of the overridden camera angles.
        double yaw=mc.player.getViewYRot(partialTicks),rawPitch=mc.player.getViewXRot(partialTicks);
        smoothPitch=snap?rawPitch:smoothPitch+(rawPitch-smoothPitch)*a;
        double pitch=smoothPitch;
        heading=snap?yaw:heading+Optics.angleDelta(heading,yaw)*a;
        double distance=c.distance,horizontal=c.horizontal,vertical=c.vertical;
        boolean framePlayer=true; boolean shoulder=false;
        switch(c.preset){
            case SHOULDER_RIGHT -> {distance=3.2;horizontal=.85;vertical=.4;shoulder=true;}
            case SHOULDER_LEFT -> {distance=3.2;horizontal=-.85;vertical=.4;shoulder=true;}
            case SIDE_RIGHT -> {distance=0;horizontal=4.3;vertical=.15;}
            case SIDE_LEFT -> {distance=0;horizontal=-4.3;vertical=.15;}
            case HIGH -> {distance=4.8;horizontal=0;vertical=3.2;}
            case LOW -> {distance=4;horizontal=0;vertical=-.7;}
            case FRONT -> {distance=-4;horizontal=0;vertical=.35;}
            case CUSTOM -> {framePlayer=c.lookAtPlayer;}
        }
        double h=Math.toRadians(heading);
        Vec3 behind=new Vec3(Math.sin(h),0,-Math.cos(h)).scale(distance);
        Vec3 right=new Vec3(-Math.cos(h),0,-Math.sin(h)).scale(horizontal);
        // Shoulder framing tracks yaw and follows pitch by orbiting vertically, not by tilting away.
        if(c.preset!=EyeConfig.CameraPreset.CUSTOM) vertical+=Optics.cinemaElevation(pitch)*(shoulder?1:.55);
        double extreme=c.adaptiveView&&c.preset!=EyeConfig.CameraPreset.CUSTOM?Optics.smoothStep((Math.abs(pitch)-25)/55):0;
        if(extreme>0){
            // Blend framing into a rear orbit along the actual line of sight.
            double pr=Math.toRadians(pitch), radius=Math.max(2.4,Math.hypot(distance,horizontal));
            Vec3 orbit=new Vec3(Math.sin(h)*Math.cos(pr),Math.sin(pr),-Math.cos(h)*Math.cos(pr)).scale(radius);
            Vec3 normal=behind.add(right).add(0,vertical,0);
            Vec3 offset=normal.add(orbit.subtract(normal).scale(extreme));
            behind=offset;right=Vec3.ZERO;vertical=0;
        }
        Vec3 ideal=smoothEye.add(behind).add(right).add(0,vertical,0);
        Vec3 candidate=snap?ideal:smoothed.add(ideal.subtract(smoothed).scale(a));
        // Resolve collision after interpolation so a smoothed position cannot cross a wall.
        smoothed=candidate;
        Vec3 visible=c.clipWalls?clip(mc,eye,candidate):candidate;
        double desiredYaw=heading,desiredPitch=pitch;
        if(framePlayer){
            Vec3 target=smoothEye.add(0,-.38,0);
            if(shoulder){
                // Slight lead into the scene; vertical look is deliberately bounded.
                target=target.add(-Math.sin(h)*1.15,-Optics.cinemaLook(pitch),Math.cos(h)*1.15);
            }
            Vec3 focus=target.subtract(visible);
            double horizontalLength=Math.hypot(focus.x,focus.z);
            if(horizontalLength>1e-5)desiredYaw=Math.toDegrees(Math.atan2(-focus.x,focus.z));
            if(focus.lengthSqr()>1e-8)desiredPitch=-Math.toDegrees(Math.atan2(focus.y,horizontalLength));
        }
        if(c.preset==EyeConfig.CameraPreset.CUSTOM){desiredYaw+=c.yawOffset;desiredPitch+=c.pitchOffset;}
        if(c.adaptiveView&&c.preset!=EyeConfig.CameraPreset.CUSTOM){
            double clearance=Math.sqrt(visible.distanceToSqr(eye));
            double confined=c.clipWalls?1-Optics.smoothStep((clearance-.15)/1.35):0;
            double blend=Math.max(extreme,confined);
            desiredYaw+=Optics.angleDelta(desiredYaw,yaw)*blend;
            desiredPitch+=(pitch-desiredPitch)*blend;
        }
        desiredPitch=Optics.clamp(desiredPitch,-89.9,89.9);
        smoothedYaw=snap?desiredYaw:smoothedYaw+Optics.angleDelta(smoothedYaw,desiredYaw)*a;
        smoothedPitch=snap?desiredPitch:smoothedPitch+(desiredPitch-smoothedPitch)*a;
        return new Pose(visible,(float)smoothedYaw,(float)smoothedPitch);
    }
    public static Vec3 clip(Minecraft mc,Vec3 eye,Vec3 destination){
        Vec3 path=destination.subtract(eye);
        double length=Math.sqrt(path.lengthSqr());
        if(length<1e-5)return eye;
        double allowed=length;
        // A small bundle of parallel rays provides clearance near corners and thin blocks.
        double[][] offsets={{0,0,0},{.12,0,0},{-.12,0,0},{0,.12,0},{0,-.12,0},{0,0,.12},{0,0,-.12}};
        for(double[] o:offsets){
            Vec3 start=eye.add(o[0],o[1],o[2]),end=destination.add(o[0],o[1],o[2]);
            var hit=mc.level.clip(new ClipContext(start,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mc.player));
            if(hit.getType()==HitResult.Type.BLOCK)allowed=Math.min(allowed,Math.max(0,Math.sqrt(start.distanceToSqr(hit.getLocation()))-.12));
        }
        return eye.add(path.scale(allowed/length));
    }
}
