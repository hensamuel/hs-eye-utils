package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.SpeedCurve;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleConsumer;

/** The graph is a read-only preview; all five settings use vanilla sliders. */
public final class ZoomCurveScreen extends Screen {
    private final Screen parent;
    public ZoomCurveScreen(Screen parent){super(Component.translatable("heu.curve.editor"));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().zoom;
        int w=Math.min(340,width-24),x=(width-w)/2,half=(w-4)/2;
        slider(x,26,w,"heu.zoom.press",()->c.fadeInSeconds,v->c.fadeInSeconds=v,3,true);
        slider(x,48,w,"heu.zoom.release",()->c.fadeOutSeconds,v->c.fadeOutSeconds=v,3,true);
        slider(x,70,w,"heu.zoom.scroll",()->c.scrollSeconds,v->c.scrollSeconds=v,1.5,true);
        slider(x,105,half,"heu.zoom.acceleration",()->c.accelerationFraction,v->c.accelerationFraction=v,.5,false);
        slider(x+half+4,105,w-half-4,"heu.zoom.deceleration",()->c.decelerationFraction,v->c.decelerationFraction=v,.5,false);
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.done"),b->onClose()).bounds(width/2-60,height-24,120,20).build());
    }
    private void slider(int x,int y,int w,String key,DoubleSupplier get,DoubleConsumer set,double max,boolean milliseconds){
        addRenderableWidget(new AbstractSliderButton(x,y,w,20,Component.empty(),get.getAsDouble()/max){
            {updateMessage();}
            @Override protected void updateMessage(){
                long n=Math.round(value*max*(milliseconds?1000:100));
                setMessage(Component.literal(tr(key)+": "+n+(milliseconds?" ms":"%")));
            }
            @Override protected void applyValue(){
                double scale=milliseconds?1000:100;
                double next=Math.round(value*max*scale)/scale;
                set.accept(next);ConfigManager.save();updateMessage();
            }
        });
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.curve.editor"),width/2,5,0xFFFFFFFF);
        g.centeredText(font,tr("heu.zoom.duration"),width/2,16,0xFFCCCCCC);
        g.centeredText(font,tr("heu.zoom.phases"),width/2,94,0xFFCCCCCC);
        var c=ConfigManager.get().zoom;
        g.centeredText(font,tr("heu.zoom.steady")+": "+Math.round((1-c.accelerationFraction-c.decelerationFraction)*100)+"%",width/2,129,0xFFCCAAFF);
        g.centeredText(font,tr("heu.zoom.explain_start"),width/2,141,0xFFCCCCCC);
        g.centeredText(font,tr("heu.zoom.explain_end"),width/2,152,0xFFCCCCCC);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
}
