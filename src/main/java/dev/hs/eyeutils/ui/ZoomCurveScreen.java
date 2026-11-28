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
    private int left,graphW,top,graphH;
    public ZoomCurveScreen(Screen parent){super(Component.translatable("heu.curve.editor"));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().zoom;
        int w=Math.min(340,width-24),x=(width-w)/2,half=(w-4)/2;
        slider(x,26,w,"heu.zoom.press",()->c.fadeInSeconds,v->c.fadeInSeconds=v,3,true);
        slider(x,48,w,"heu.zoom.release",()->c.fadeOutSeconds,v->c.fadeOutSeconds=v,3,true);
        slider(x,70,w,"heu.zoom.scroll",()->c.scrollSeconds,v->c.scrollSeconds=v,1.5,true);
        slider(x,105,half,"heu.zoom.acceleration",()->c.accelerationFraction,v->c.accelerationFraction=v,.5,false);
        slider(x+half+4,105,w-half-4,"heu.zoom.deceleration",()->c.decelerationFraction,v->c.decelerationFraction=v,.5,false);
        left=x+2;graphW=w-4;top=141;graphH=Math.max(0,Math.min(85,height-top-43));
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
    private void line(GuiGraphicsExtractor g,int x1,int y1,int x2,int y2,int color){
        int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));
        for(int i=0;i<=n;i++){double t=n==0?0:(double)i/n;int x=(int)Math.round(x1+(x2-x1)*t),y=(int)Math.round(y1+(y2-y1)*t);g.fill(x,y,x+1,y+1,color);}
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.curve.editor"),width/2,5,0xFFFFFFFF);
        g.centeredText(font,tr("heu.zoom.duration"),width/2,16,0xFFCCCCCC);
        g.centeredText(font,tr("heu.zoom.phases"),width/2,94,0xFFCCCCCC);
        if(graphH<16)return;
        var c=ConfigManager.get().zoom;
        int a=left+(int)Math.round(graphW*c.accelerationFraction);
        int d=left+(int)Math.round(graphW*(1-c.decelerationFraction));
        int bottom=top+graphH;
        g.fill(left,top,a,bottom,0xFF30233C);
        g.fill(a,top,d,bottom,0xFF211A2C);
        g.fill(d,top,left+graphW,bottom,0xFF30233C);
        g.fill(left,bottom,left+graphW,bottom+1,0xFF71627A);
        g.fill(a,top,a+1,bottom,0xFF71627A);
        g.fill(d,top,d+1,bottom,0xFF71627A);
        for(int i=1;i<c.speedCurve.size();i++){
            var p=c.speedCurve.get(i-1);var q=c.speedCurve.get(i);
            line(g,left+(int)Math.round(p.time()*graphW),bottom-(int)Math.round(p.speed()*graphH),
                left+(int)Math.round(q.time()*graphW),bottom-(int)Math.round(q.speed()*graphH),0xFFBA72FF);
        }
        g.centeredText(font,tr("heu.zoom.preview"),width/2,129,0xFFBA72FF);
        g.centeredText(font,tr("heu.curve.phase_start"),left+graphW/6,bottom+3,0xFFCCCCCC);
        g.centeredText(font,tr("heu.zoom.steady"),left+graphW/2,bottom+3,0xFFCCCCCC);
        g.centeredText(font,tr("heu.curve.phase_end"),left+5*graphW/6,bottom+3,0xFFCCCCCC);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
}
