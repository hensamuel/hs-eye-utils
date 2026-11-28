package dev.hs.eyeutils.ui;
import static dev.hs.eyeutils.i18n.Lang.tr;
import com.mojang.blaze3d.platform.InputConstants;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.ZoomTimeline;
import dev.hs.eyeutils.features.ZoomTimeline.Point;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.DoubleSupplier;
import java.util.function.DoubleConsumer;
/** A horizontal keyframe timeline with independently editable entry and exit segments on one fixed timeline. */
public final class ZoomCurveScreen extends Screen {
    private final Screen parent;
    private int mode=0,selected=1,left,w,lineY;
    private ArrayList<Point> points;
    private Button remove,add;
    public ZoomCurveScreen(Screen parent){super(Component.translatable("heu.timeline.title"));this.parent=parent;load();}
    private void load(){var c=ConfigManager.get().zoom;points=new ArrayList<>(ZoomTimeline.normalize(mode==0?c.zoomInTimeline:c.zoomOutTimeline));selected=Math.min(1,points.size()-1);}
    private void save(){var c=ConfigManager.get().zoom;var list=List.copyOf(points);if(mode==0)c.zoomInTimeline=list;else c.zoomOutTimeline=list;ConfigManager.save();}
    private double duration(){var c=ConfigManager.get().zoom;return mode==0?c.fadeInSeconds:c.fadeOutSeconds;}
    private void duration(double v){var c=ConfigManager.get().zoom;if(mode==0)c.fadeInSeconds=v;else c.fadeOutSeconds=v;ConfigManager.save();}
    private void refresh(){save();rebuildWidgets();}
    @Override protected void init(){
        w=Math.min(380,width-24);left=(width-w)/2;lineY=57;
        int half=(w-4)/2;int y=height<188?66:76;
        lineY=height<188?37:43;
        int step=20;
        var c=ConfigManager.get().zoom;
        slider(left,y,half,"heu.zoom.press",()->c.fadeInSeconds,v->{c.fadeInSeconds=v;ConfigManager.save();},3,1000,true);
        slider(left+half+4,y,w-half-4,"heu.zoom.release",()->c.fadeOutSeconds,v->{c.fadeOutSeconds=v;ConfigManager.save();},3,1000,true);
        slider(left,y+step,half,"heu.timeline.time",()->points.get(selected).time(),v->change(v,points.get(selected).progress(),points.get(selected).fade()),1,100,false).active=selected<points.size()-1;
        slider(left+half+4,y+step,w-half-4,"heu.timeline.progress",()->points.get(selected).progress(),v->change(points.get(selected).time(),v,points.get(selected).fade()),1,100,false).active=selected<points.size()-1;
        slider(left,y+2*step,w,"heu.timeline.fade",()->points.get(selected).fade(),v->change(points.get(selected).time(),points.get(selected).progress(),v),1,100,false);
        add=button(left,y+3*step,half,"heu.curve.add",this::insert);add.active=points.size()<ZoomTimeline.MAX_POINTS;
        remove=button(left+half+4,y+3*step,w-half-4,"heu.curve.remove",()->{if(selected<points.size()-1){points.remove(selected);selected=Math.min(selected,points.size()-1);refresh();}});remove.active=selected<points.size()-1;
        button(left,height-23,half,"heu.curve.reset",()->{points=new ArrayList<>(ZoomTimeline.defaults());selected=1;refresh();});
        button(left+half+4,height-23,w-half-4,"heu.curve.done",this::onClose);
    }
    private Button button(int x,int y,int width,String key,Runnable action){return addRenderableWidget(Button.builder(Component.translatable(key),b->action.run()).bounds(x,y,width,20).build());}
    private AbstractSliderButton slider(int x,int y,int width,String key,DoubleSupplier get,DoubleConsumer set,double max,int scale,boolean ms){
        return addRenderableWidget(new AbstractSliderButton(x,y,width,20,Component.empty(),get.getAsDouble()/max){
            {updateMessage();}
            @Override protected void updateMessage(){setMessage(Component.literal(tr(key)+": "+Math.round(get.getAsDouble()*scale)+(ms?" ms":"%")));}
            @Override protected void applyValue(){set.accept(Math.round(value*max*scale)/(double)scale);updateMessage();}
        });
    }
    private void change(double t,double p,double fade){Point a=points.get(selected-1),b=selected<points.size()-1?points.get(selected+1):null;
        if(b==null){t=1;p=1;}else{double gap=Math.min(.001,(b.time()-a.time())/3);t=Math.clamp(t,a.time()+gap,b.time()-gap);p=Math.clamp(p,a.progress(),b.progress());}
        points.set(selected,new Point(t,p,Math.clamp(fade,0,1)));save();
    }
    private void insert(){if(points.size()>=ZoomTimeline.MAX_POINTS)return;Point a=points.get(selected-1),b=points.get(selected);if(b.time()-a.time()<.002)return;
        points.add(selected,new Point((a.time()+b.time())/2,(a.progress()+b.progress())/2,b.fade()));refresh();}
    private int px(int phase,double t){return left+5+(int)Math.round((w-10)*(phase+t)/2);}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){
        if(e.button()==InputConstants.MOUSE_BUTTON_LEFT&&Math.abs(e.y()-lineY)<=10&&e.x()>=left&&e.x()<=left+w){
            int phase=e.x()<=px(0,1)?0:1;
            if(phase!=mode){save();mode=phase;load();}
            int best=1;double dist=Double.MAX_VALUE;for(int i=1;i<points.size();i++){double d=Math.abs(e.x()-px(mode,points.get(i).time()));if(d<dist){best=i;dist=d;}}
            selected=best;rebuildWidgets();return true;}
        return super.mouseClicked(e,dbl);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.timeline.title"),width/2,4,0xFFCCAAFF);
        g.centeredText(font,tr("heu.timeline.start"),left+font.width(tr("heu.timeline.start"))/2,18,0xFFFFFFFF);
        g.centeredText(font,tr("heu.timeline.target"),width/2,18,0xFFFFFFFF);
        String end=tr("heu.timeline.end");g.centeredText(font,end,left+w-font.width(end)/2,18,0xFFFFFFFF);
        var c=ConfigManager.get().zoom;
        for(int phase=0;phase<2;phase++){
            var list=phase==mode?points:ZoomTimeline.normalize(phase==0?c.zoomInTimeline:c.zoomOutTimeline);
            for(int i=1;i<list.size();i++){Point a=list.get(i-1),b=list.get(i);g.fill(px(phase,a.time()),lineY-2,px(phase,b.time())+1,lineY+3,phase==mode&&i==selected?0xFFFFD36A:0xFF9264BF);}
            for(int i=1;i<list.size()-1;i++){int x=px(phase,list.get(i).time());g.fill(x-2,lineY-5,x+3,lineY+6,phase==mode&&i==selected?0xFFFFD36A:0xFFFFFFFF);}
        }
        for(int i=0;i<3;i++){int x=px(0,i);g.fill(x-3,lineY-6,x+4,lineY+7,0xFFCCAAFF);}
        Point a=points.get(selected-1),b=points.get(selected);
        String detail=tr(mode==0?"heu.zoom.press":"heu.zoom.release")+" | "+Math.round(a.time()*duration()*1000)+"–"+Math.round(b.time()*duration()*1000)+" ms  |  "+Math.round(a.progress()*100)+"% → "+Math.round(b.progress()*100)+"%";
        g.centeredText(font,detail,width/2,lineY+9,0xFFFFD36A);
        
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){save();minecraft.gui.setScreen(parent);}
}
