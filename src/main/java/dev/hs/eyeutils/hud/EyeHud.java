package dev.hs.eyeutils.hud;

import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.features.ZoomFeature;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import java.util.Arrays;
import java.util.List;

/** Compact, asset-ready indicators. Positions and size are expressed in GUI coordinates. */
public final class EyeHud {
    private EyeHud() {}
    private static final Identifier SPYGLASS_TEXTURE=Identifier.withDefaultNamespace("textures/item/spyglass.png");
    public enum Indicator {
        NIGHT("night_vision", "heu.text.visao_noturna_d6cf5", "#71DDFF"), PET("pet_vision", "Pet Vision", "#6300C2"),
        ZOOM("zoom", "Zoom", "#F6D365"), FOV("fov", "FOV+", "#73DFA4"),
        FIXED("free_camera", "heu.text.camera_fixa_80c60", "#FF8B97"), ORBIT("orbit_camera", "heu.text.camera_livre_a2770", "#80A5FF"),
        CINEMA("cinematic_camera", "heu.text.cinematografica_50475", "#F3A0E5");
        public final String id, label, defaultColor;
        Indicator(String id,String label,String defaultColor) {this.id=id;this.label=label;this.defaultColor=defaultColor;}
        public String localizedLabel(){return label.startsWith("heu.")?dev.hs.eyeutils.i18n.Lang.tr(label):label;}
        public boolean active(EyeConfig c) {return switch(this) {
            case NIGHT -> c.nightVision.enabled; case PET -> c.petVision.enabled; case ZOOM -> ZoomFeature.active();
            case FOV -> c.fov.enabled; case FIXED -> ModCompat.POLICY.fixed() && c.freeCamera.enabled; case ORBIT -> c.orbitCamera.enabled;
            case CINEMA -> c.cinematic.enabled;
        };}
    }
    public static void register() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.TITLE_AND_SUBTITLE,
                Identifier.fromNamespaceAndPath("hs_eye_utils", "overlay"), EyeHud::draw);
    }
    public static String color(Indicator i, EyeConfig.Hud c) {
        return c.colorMode == EyeConfig.IndicatorColorMode.UNIFIED ? c.indicatorColor : c.featureColors.getOrDefault(i.id,i.defaultColor);
    }
    public static int rowWidth(int size,int count) {return count==0?0:count*(size+3)-3;}
    public static int x(int width,int count,EyeConfig.Hud c) {return Math.clamp((int)(width*c.activeX),2,Math.max(2,width-rowWidth(c.indicatorSize,count)-2));}
    public static int y(int height,EyeConfig.Hud c) {return Math.clamp((int)(height*c.activeY),2,Math.max(2,height-c.indicatorSize-2));}
    private static void draw(GuiGraphicsExtractor g,DeltaTracker ignored) {
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.gui.hud.isHidden()) return;
        var cfg=ConfigManager.get();
        if(!cfg.hud.showActiveFeatures) return;
        var active=Arrays.stream(Indicator.values()).filter(i->i.active(cfg)).toList();
        if(!active.isEmpty()) drawRow(g,x(g.guiWidth(),active.size(),cfg.hud),y(g.guiHeight(),cfg.hud),active);
    }
    public static void drawRow(GuiGraphicsExtractor g,int x,int y,List<Indicator> indicators) {
        var c=ConfigManager.get().hud; int size=c.indicatorSize;
        if(c.background && !indicators.isEmpty()) g.fill(x-2,y-2,x+rowWidth(size,indicators.size())+2,y+size+2,0x80000000);
        for(var i:indicators) {
            int argb=0xFF000000|Integer.parseInt(color(i,c).substring(1),16);
            String assetId=switch(i){case FIXED -> "fixed_camera";case ORBIT -> "unlocked_camera";default -> i.id;};
            Identifier sprite=Identifier.fromNamespaceAndPath("hs_eye_utils","hud/indicators/"+assetId);
            Identifier file=Identifier.fromNamespaceAndPath("hs_eye_utils","textures/gui/sprites/hud/indicators/"+assetId+".png");
            var resources=Minecraft.getInstance().getResourceManager();
            int tint=c.tintIcons ? argb : 0xFFFFFFFF;
            if(c.indicatorStyle==EyeConfig.IndicatorStyle.ICONS && i==Indicator.ZOOM && resources.getResource(SPYGLASS_TEXTURE).isPresent()) {
                // Sample the entire vanilla item texture, even when the HUD size is below 16.
                g.blit(RenderPipelines.GUI_TEXTURED,SPYGLASS_TEXTURE,x,y,0,0,size,size,16,16,16,16,tint);
            } else if(c.indicatorStyle==EyeConfig.IndicatorStyle.ICONS && i==Indicator.NIGHT) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED,Identifier.withDefaultNamespace("mob_effect/night_vision"),x,y,size,size,tint);
            } else if(c.indicatorStyle==EyeConfig.IndicatorStyle.ICONS && i!=Indicator.ZOOM && resources.getResource(file).isPresent()) {
                g.blitSprite(RenderPipelines.GUI_TEXTURED,sprite,x,y,size,size,tint);
            } else dot(g,x,y,size,argb);
            x+=size+3;
        }
    }
    private static void dot(GuiGraphicsExtractor g,int x,int y,int size,int color) {
        double radius=size/2.0;
        for(int row=0;row<size;row++) {
            double dy=row+.5-radius;
            int inset=(int)Math.ceil(Math.max(0,radius-Math.sqrt(Math.max(0,radius*radius-dy*dy))-.5));
            if(size>2*inset) g.fill(x+inset,y+row,x+size-inset,y+row+1,color);
        }
    }
}
