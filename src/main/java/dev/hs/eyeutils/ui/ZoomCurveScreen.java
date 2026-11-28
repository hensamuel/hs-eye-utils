package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.Optics;
import dev.hs.eyeutils.features.SpeedCurve;
import dev.hs.eyeutils.features.SpeedCurve.Point;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;

/** Shared speed graph: drag handles, click empty space to insert, right-click to remove. */
public final class ZoomCurveScreen extends Screen {
    private final Screen parent;
    private int drag=-1,left,top,graphW,graphH;
    private ArrayList<Point> points;
    public ZoomCurveScreen(Screen parent){super(Component.translatable("heu.curve.editor"));this.parent=parent;points=new ArrayList<>(ConfigManager.get().zoom.speedCurve);}
    @Override protected void init(){
        graphW=Math.max(16,Math.min(300,width-36));graphH=Math.max(24,Math.min(150,height-92));left=(width-graphW)/2;top=30;
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.reset"),b->{points=new ArrayList<>(SpeedCurve.defaults());save();}).bounds(left,top+graphH+20,Math.max(30,graphW/2-2),20).build());
        addRenderableWidget(Button.builder(Component.translatable("heu.curve.done"),b->onClose()).bounds(left+graphW/2,top+graphH+20,Math.max(30,graphW/2),20).build());
    }
    private void save(){ConfigManager.get().zoom.speedCurve=java.util.List.copyOf(points);ConfigManager.save();}
    private int px(double x){return left+(int)Math.round(x*graphW);}
    private int py(double y){return top+graphH-(int)Math.round(y*graphH);}
    private void line(GuiGraphicsExtractor g,int x1,int y1,int x2,int y2,int color){int n=Math.max(Math.abs(x2-x1),Math.abs(y2-y1));for(int i=0;i<=n;i++){double t=n==0?0:(double)i/n;int x=(int)Math.round(x1+(x2-x1)*t),y=(int)Math.round(y1+(y2-y1)*t);g.fill(x,y,x+1,y+1,color);}}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.curve.editor"),width/2,3,0xFFFFFFFF);g.centeredText(font,tr("heu.curve.speedhint"),width/2,15,0xFFCCCCCC);
        g.fill(left,top,left+graphW+1,top+graphH+1,0xE0181420);
        for(int i=0;i<=4;i++){int x=px(i/4d),y=py(i/4d);g.fill(x,top,x+1,top+graphH+1,0xFF42354F);g.fill(left,y,left+graphW+1,y+1,0xFF42354F);}
        for(int i=1;i<points.size();i++){var a=points.get(i-1);var b=points.get(i);line(g,px(a.time()),py(a.speed()),px(b.time()),py(b.speed()),0xFFBA72FF);}
        for(Point p:points){int x=px(p.time()),y=py(p.speed());g.fill(x-3,y-3,x+4,y+4,0xFFFFFFFF);g.fill(x-2,y-2,x+3,y+3,0xFF6300C2);}
        g.centeredText(font,tr("heu.curve.time")+" • "+tr("heu.curve.speed"),width/2,top+graphH+5,0xFFCCCCCC);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        if(e.x()<left-6||e.x()>left+graphW+6||e.y()<top-6||e.y()>top+graphH+6)return super.mouseClicked(e,doubleClick);
        int nearest=-1;double best=7;
        for(int i=0;i<points.size();i++){var p=points.get(i);double d=Math.hypot(e.x()-px(p.time()),e.y()-py(p.speed()));if(d<best){best=d;nearest=i;}}
        if(e.button()==3){if(nearest>0&&nearest<points.size()-1&&points.size()>2){points.remove(nearest);save();}return true;}
        if(e.button()!=1)return false;
        if(nearest<0){if(points.size()>=SpeedCurve.MAX_POINTS)return true;double x=Optics.clamp((e.x()-left)/graphW,.001,.999);nearest=1;while(nearest<points.size()-1&&points.get(nearest).time()<x)nearest++;if(x-points.get(nearest-1).time()<.001||points.get(nearest).time()-x<.001)return true;points.add(nearest,new Point(x,.5));}
        drag=nearest;setDragging(true);move(e);return true;
    }
    private void move(MouseButtonEvent e){double x=Optics.clamp((e.x()-left)/graphW,0,1),y=Optics.clamp((top+graphH-e.y())/graphH,0,1);if(drag==0)x=0;else if(drag==points.size()-1)x=1;else x=Optics.clamp(x,points.get(drag-1).time()+.001,points.get(drag+1).time()-.001);points.set(drag,new Point(x,y));}
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){if(drag>=0){move(e);return true;}return super.mouseDragged(e,dx,dy);}
    @Override public boolean mouseReleased(MouseButtonEvent e){if(drag>=0){drag=-1;setDragging(false);save();return true;}return super.mouseReleased(e);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){save();minecraft.gui.setScreen(parent);}
}
