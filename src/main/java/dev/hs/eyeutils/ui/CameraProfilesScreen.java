package dev.hs.eyeutils.ui;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import static dev.hs.eyeutils.i18n.Lang.tr;

/** Four user-defined slots, saved independently of transient camera activation. */
public final class CameraProfilesScreen extends Screen {
    private final Screen parent;
    public CameraProfilesScreen(Screen parent){super(Component.translatable("heu.camera.profiles"));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().cinematic;int w=Math.min(155,(width-24)/2),x=width/2-w-3,y=24;
        for(int i=1;i<=4;i++){String id=Integer.toString(i);int row=y+(i-1)*22;
            addRenderableWidget(Button.builder(Component.literal(tr("heu.camera.preset_save")+" "+id),b->{c.profiles.put(id,new EyeConfig.CameraProfile(c.distance,c.horizontal,c.vertical,c.yawOffset,c.pitchOffset,c.smoothing,c.clipWalls,c.lookAtPlayer,c.customFov));ConfigManager.save();rebuildWidgets();}).bounds(x,row,w,20).build());
            addRenderableWidget(Button.builder(Component.literal(tr("heu.camera.preset_load")+" "+id),b->{var p=c.profiles.get(id);if(p==null)return;c.preset=EyeConfig.CameraPreset.CUSTOM;c.distance=p.distance();c.horizontal=p.horizontal();c.vertical=p.vertical();c.yawOffset=p.yaw();c.pitchOffset=p.pitch();c.smoothing=p.smoothing();c.clipWalls=p.collision();c.lookAtPlayer=p.lookAtPlayer();c.customFov=p.fov();ConfigManager.save();rebuildWidgets();}).bounds(x+w+6,row,w,20).build()).active=c.profiles.containsKey(id);
        }
        addRenderableWidget(new AbstractSliderButton(x,y+92,w*2+6,20,Component.empty(),c.customFov/170.0){
            {updateMessage();}
            @Override protected void updateMessage(){setMessage(Component.literal("FOV: "+(c.customFov<30?"—":Integer.toString((int)c.customFov))));}
            @Override protected void applyValue(){c.customFov=Math.round(value*170);ConfigManager.save();}
        });
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.done"),b->onClose()).bounds(width/2-60,y+116,120,20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.camera.profiles"),width/2,6,0xFFFFFFFF);}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
