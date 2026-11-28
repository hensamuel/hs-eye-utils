package dev.hs.eyeutils.features;

import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.Minecraft;

/** Session zoom; never changes entity movement, vanilla sensitivity settings or the hotbar. */
public final class ZoomFeature {
    private static boolean keyHeld, wasActive, scrollDirty;
    private static double sessionFactor=1;
    private static final Optics.Transition transition=new Optics.Transition();
    private static final Optics.Motion motion=new Optics.Motion();
    private static double lastMouseTime, lastScrollTime;
    private ZoomFeature() {}
    private static double now(){return System.nanoTime()*1e-9;}
    public static void setKeyHeld(boolean held){keyHeld=ModCompat.POLICY.zoom() && held;}
    public static void onClick(){
        if (!ModCompat.POLICY.zoom()) return;
        var c=ConfigManager.get().zoom;
        if(c.activation==EyeConfig.Activation.TOGGLE){c.active=!c.active;ConfigManager.save();}
    }
    public static boolean active(){
        if (!ModCompat.POLICY.zoom()) return false;
        var mc=Minecraft.getInstance(); var c=ConfigManager.get().zoom;
        return mc.player!=null && mc.level!=null && mc.gui.screen()==null && !mc.player.isScoping()
            && c.enabled && (c.activation==EyeConfig.Activation.HOLD ? (dev.hs.eyeutils.HsEyeUtilsClient.ZOOM!=null ? dev.hs.eyeutils.HsEyeUtilsClient.ZOOM.isDown() : keyHeld) : c.active);
    }
    private static double update(double time){
        if (!ModCompat.POLICY.zoom()) return 1;
        var c=ConfigManager.get().zoom; boolean enabled=active();
        if(enabled && !wasActive) sessionFactor=Optics.clamp(c.factor,c.minFactor,c.maxFactor);
        sessionFactor=Optics.clamp(sessionFactor,c.minFactor,c.maxFactor);
        double target=enabled?sessionFactor:1;
        if(target!=transition.target()){
            double duration=enabled!=wasActive?(enabled?c.fadeInSeconds:c.fadeOutSeconds):c.scrollSeconds;
            transition.retargetTimeline(target,duration,time,enabled!=wasActive?(enabled?c.zoomInTimeline:c.zoomOutTimeline):c.scrollTimeline);
        }
        if(enabled!=wasActive){motion.reset();lastMouseTime=0;}
        wasActive=enabled;
        return transition.sample(time);
    }
    public static boolean scroll(double delta){
        if(!active() || !Double.isFinite(delta) || delta==0)return false;
        double time=now(); update(time); var c=ConfigManager.get().zoom;
        sessionFactor=Optics.wheel(sessionFactor,c.scrollStep,delta,c.minFactor,c.maxFactor);
        if(c.rememberScroll){c.factor=sessionFactor;scrollDirty=true;lastScrollTime=time;} // persist after scrolling stops or zoom ends, not per wheel event
        transition.retargetTimeline(sessionFactor,c.scrollSeconds,time,c.scrollTimeline);
        return true;
    }
    public static void tick(){
        update(now());
        if(scrollDirty&&(!wasActive||now()-lastScrollTime>=.5)){ConfigManager.save();scrollDirty=false;}
    }
    public static double magnification(){return update(now());}
    public static float apply(float fov){return Optics.zoomFov(fov,magnification());}
    public static double[] mouse(double dx,double dy){
        if (!ModCompat.POLICY.zoom()) return new double[]{dx,dy};
        double time=now(), factor=update(time); var c=ConfigManager.get().zoom;
        if(!wasActive && factor<=1.00001){clearMouse();return new double[]{dx,dy};}
        double dt=lastMouseTime==0?1d/60:Optics.clamp(time-lastMouseTime,0,.1);lastMouseTime=time;
        double blend=1-1/factor;
        double gain=(1+(c.cameraSpeed-1)*blend)/factor;
        return motion.apply(dx,dy,gain,c.cameraSmoothing*blend,dt);
    }
    public static void clearMouse(){motion.reset();lastMouseTime=0;}
    public static void resetTransient(){
        if(scrollDirty){ConfigManager.save();scrollDirty=false;}
        keyHeld=wasActive=false;sessionFactor=1;transition.reset();clearMouse();
    }
}
