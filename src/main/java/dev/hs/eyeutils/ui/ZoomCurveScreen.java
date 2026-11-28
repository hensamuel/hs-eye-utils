package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import com.mojang.blaze3d.platform.InputConstants;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.Optics;
import dev.hs.eyeutils.features.SpeedCurve;
import dev.hs.eyeutils.features.SpeedCurve.Point;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;

/** Shared speed curve editor. Endpoints retain their time; all speeds remain editable. */
public final class ZoomCurveScreen extends Screen {
    private final Screen parent;
    private int drag=-1,selected=1,left,top,graphW,graphH;
    private ArrayList<Point> points;
    private PointSlider timeSlider,speedSlider;
    private Button add,remove;
    private long previewStart=System.nanoTime();
    public ZoomCurveScreen(Screen parent){
        super(Component.translatable("heu.curve.editor"));
        this.parent=parent;
        points=new ArrayList<>(SpeedCurve.normalize(ConfigManager.get().zoom.speedCurve));
        selected=Math.min(1,points.size()-1);
    }
    @Override protected void init(){
        drag=-1;
        graphW=Math.max(40,Math.min(340,width-24));
        graphH=Math.max(20,Math.min(145,height-157));
        left=(width-graphW)/2;top=50;
        int half=(graphW-4)/2,y=top+graphH+38;
        timeSlider=addRenderableWidget(new PointSlider(left,y,half,true));
        speedSlider=addRenderableWidget(new PointSlider(left+half+4,y,graphW-half-4,false));
        add=addRenderableWidget(Button.builder(Component.translatable("heu.curve.add"),b->insertBetween()).bounds(left,y+23,half,20).build());
        remove=addRenderableWidget(Button.builder(Component.translatable("heu.curve.remove"),b->removeSelected()).bounds(left+half+4,y+23,graphW-half-4,20).build());
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.reset"),b->{points=new ArrayList<>(SpeedCurve.defaults());selected=1;changed();}).bounds(left,y+46,half,20).build());
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.done"),b->onClose()).bounds(left+half+4,y+46,graphW-half-4,20).build());
        sync();
    }
    private final class PointSlider extends AbstractSliderButton {
        private final boolean time;
        PointSlider(int x,int y,int w,boolean time){
            super(x,y,w,20,Component.empty(),time?points.get(selected).time():points.get(selected).speed());
            this.time=time;updateMessage();
        }
        @Override protected void updateMessage(){
            setMessage(Component.literal(tr(time?"heu.curve.point_time":"heu.curve.point_speed")+" "+Math.round(value*100)+"%"));
        }
        @Override protected void applyValue(){
            Point p=points.get(selected);
            edit(selected,time?value:p.time(),time?p.speed():value);
            value=time?points.get(selected).time():points.get(selected).speed();
            updateMessage();save();
        }
        void sync(){value=time?points.get(selected).time():points.get(selected).speed();active=!time||interior(selected);updateMessage();}
    }
    private boolean interior(int i){return i>0&&i<points.size()-1;}
    private void sync(){
        selected=Math.clamp(selected,0,points.size()-1);
        if(timeSlider!=null)timeSlider.sync();
        if(speedSlider!=null)speedSlider.sync();
        if(add!=null)add.active=points.size()<SpeedCurve.MAX_POINTS;
        if(remove!=null)remove.active=interior(selected)&&points.size()>2;
    }
    private void save(){ConfigManager.get().zoom.speedCurve=SpeedCurve.normalize(points);ConfigManager.save();previewStart=System.nanoTime();}
    private void changed(){sync();save();}
    private int px(double x){return left+(int)Math.round(x*graphW);}
    private int py(double y){return top+graphH-(int)Math.round(y*graphH);}
    private void line(GuiGraphicsExtractor g,int x1,int y1,int x2,int y2,int color){
        int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));
        for(int i=0;i<=n;i++){double t=n==0?0:(double)i/n;int x=(int)Math.round(x1+(x2-x1)*t),y=(int)Math.round(y1+(y2-y1)*t);g.fill(x,y,x+1,y+1,color);}
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.curve.editor"),width/2,3,0xFFFFFFFF);
        g.centeredText(font,tr("heu.curve.shared"),width/2,15,0xFFCCCCCC);
        var zoom=ConfigManager.get().zoom;
        String times=tr("heu.curve.in")+" "+Math.round(zoom.fadeInSeconds*1000)+"ms · "+tr("heu.curve.out")+" "+Math.round(zoom.fadeOutSeconds*1000)+"ms · Scroll "+Math.round(zoom.scrollSeconds*1000)+"ms";
        g.centeredText(font,times,width/2,27,0xFFAAAAAA);
        g.centeredText(font,tr("heu.curve.phase_start"),left+graphW/6,39,0xFFE2CCFF);
        g.centeredText(font,tr("heu.curve.phase_middle"),left+graphW/2,39,0xFFE2CCFF);
        g.centeredText(font,tr("heu.curve.phase_end"),left+5*graphW/6,39,0xFFE2CCFF);
        g.fill(left,top,left+graphW+1,top+graphH+1,0xFF181420);
        for(int i=0;i<=4;i++){int x=px(i/4d),y=py(i/4d);g.fill(x,top,x+1,top+graphH+1,0xFF42354F);g.fill(left,y,left+graphW+1,y+1,0xFF42354F);}
        // Purple = speed. Green = normalized accumulated progress (the real easing).
        int prev=py(0);
        for(int x=1;x<=graphW;x++){int y=py(SpeedCurve.progress(points,(double)x/graphW));line(g,left+x-1,prev,left+x,y,0xFF71C89B);prev=y;}
        // Emphasize the segments affected by the selected point.
        for(int i=1;i<points.size();i++){
            Point a=points.get(i-1),b=points.get(i);
            line(g,px(a.time()),py(a.speed()),px(b.time()),py(b.speed()),i==selected||i==selected+1?0xFFFFD36A:0xFFBA72FF);
        }
        for(int i=0;i<points.size();i++){Point p=points.get(i);int x=px(p.time()),y=py(p.speed());g.fill(x-4,y-4,x+5,y+5,i==selected?0xFFFFD36A:0xFFFFFFFF);g.fill(x-2,y-2,x+3,y+3,0xFF6300C2);}
        double t=((System.nanoTime()-previewStart)/1e9%2)/2;
        int marker=px(t),progressY=py(SpeedCurve.progress(points,t));
        g.fill(marker-1,progressY-1,marker+2,progressY+2,0xFFFFFFFF);
        int bottom=top+graphH;
        g.centeredText(font,tr("heu.curve.speed_axis"),left+graphW/4,bottom+3,0xFFBA72FF);
        g.centeredText(font,tr("heu.curve.progress_axis"),left+3*graphW/4,bottom+3,0xFF71C89B);
        Point current=points.get(selected);
        String phase=selected==0?tr("heu.curve.phase_start"):selected==points.size()-1?tr("heu.curve.phase_end"):tr("heu.curve.point")+" "+(selected+1);
        g.centeredText(font,phase+" · "+tr("heu.curve.point_time")+" "+Math.round(current.time()*100)+"% · "+tr("heu.curve.point_speed")+" "+Math.round(current.speed()*100)+"%",width/2,bottom+14,0xFFFFD36A);
        String before=selected>0?segment(points.get(selected-1),current):"";
        String after=selected<points.size()-1?segment(current,points.get(selected+1)):"";
        g.centeredText(font,before+(before.isEmpty()||after.isEmpty()?"":"  |  ")+after,width/2,bottom+25,0xFFFFD36A);
    }
    private String segment(Point a,Point b){
        String change=Math.abs(b.speed()-a.speed())<.0001?tr("heu.curve.constant"):b.speed()>a.speed()?tr("heu.curve.accelerate"):tr("heu.curve.decelerate");
        return Math.round(a.time()*100)+"–"+Math.round(b.time()*100)+"% "+change;
    }
    private void edit(int i,double x,double y){
        if(i==0)x=0;else if(i==points.size()-1)x=1;
        else {double lo=points.get(i-1).time(),hi=points.get(i+1).time(),gap=Math.min(.001,(hi-lo)/3);x=Optics.clamp(x,lo+gap,hi-gap);}
        points.set(i,new Point(x,Optics.clamp(y,0,1)));
    }
    private int insert(double x,double y){
        if(points.size()>=SpeedCurve.MAX_POINTS)return -1;
        x=Optics.clamp(x,.001,.999);int i=1;
        while(i<points.size()-1&&points.get(i).time()<x)i++;
        if(x-points.get(i-1).time()<.001||points.get(i).time()-x<.001)return -1;
        points.add(i,new Point(x,Optics.clamp(y,0,1)));return i;
    }
    private void insertBetween(){
        int i=Math.min(selected,points.size()-2);
        Point a=points.get(i),b=points.get(i+1);
        int n=insert((a.time()+b.time())/2,(a.speed()+b.speed())/2);
        if(n>=0){selected=n;changed();}
    }
    private void removeSelected(){
        if(interior(selected)&&points.size()>2){points.remove(selected);selected=Math.min(selected,points.size()-1);changed();}
    }
    private void move(MouseButtonEvent e){
        if(drag<0||drag>=points.size())return;
        edit(drag,(e.x()-left)/graphW,(top+graphH-e.y())/graphH);sync();
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        if(e.x()<left-6||e.x()>left+graphW+6||e.y()<top-6||e.y()>top+graphH+6)return super.mouseClicked(e,doubleClick);
        int nearest=-1;double best=9;
        for(int i=0;i<points.size();i++){Point p=points.get(i);double d=Math.hypot(e.x()-px(p.time()),e.y()-py(p.speed()));if(d<best){best=d;nearest=i;}}
        if(e.button()==InputConstants.MOUSE_BUTTON_RIGHT){if(nearest>=0){selected=nearest;removeSelected();sync();}return true;}
        if(e.button()!=InputConstants.MOUSE_BUTTON_LEFT)return super.mouseClicked(e,doubleClick);
        if(nearest<0)nearest=insert((e.x()-left)/graphW,(top+graphH-e.y())/graphH);
        if(nearest<0)return true;
        selected=drag=nearest;setDragging(true);sync();return true;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(drag>=0&&e.button()==InputConstants.MOUSE_BUTTON_LEFT){move(e);return true;}
        return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){
        if(drag>=0&&e.button()==InputConstants.MOUSE_BUTTON_LEFT){drag=-1;setDragging(false);changed();return true;}
        return super.mouseReleased(e);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){save();minecraft.gui.setScreen(parent);}
}
