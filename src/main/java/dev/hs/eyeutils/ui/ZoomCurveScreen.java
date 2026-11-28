package dev.hs.eyeutils.ui;
import static dev.hs.eyeutils.i18n.Lang.tr;
import com.mojang.blaze3d.platform.InputConstants;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.ZoomSections;
import dev.hs.eyeutils.features.ZoomSections.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

/** Three fixed anchors. The selected section has only a duration slider; a selected fader only a strength slider. */
public final class ZoomCurveScreen extends Screen {
    private final Screen parent;
    private final Plan[] plans=new Plan[2];
    private int phase=0,section=0,fader=-1,divider=-1,left,w,lineY=50;
    private int dragging=-1; // 0 divider, 1 fader
    public ZoomCurveScreen(Screen parent){
        super(Component.translatable("heu.timeline.title"));this.parent=parent;
        var c=ConfigManager.get().zoom;
        plans[0]=c.zoomInSections==null?ZoomSections.fromTimeline(c.zoomInTimeline,c.fadeInSeconds):ZoomSections.normalize(c.zoomInSections);
        plans[1]=c.zoomOutSections==null?ZoomSections.fromTimeline(c.zoomOutTimeline,c.fadeOutSeconds):ZoomSections.normalize(c.zoomOutSections);
    }
    private Plan plan(){return plans[phase];}
    private void save(Plan p){
        plans[phase]=ZoomSections.normalize(p);
        var c=ConfigManager.get().zoom;
        if(phase==0)c.zoomInSections=plan();else c.zoomOutSections=plan();
        ConfigManager.save();
    }
    private int px(int phase,double pos){return left+5+(int)Math.round((w-10)*(phase+pos)/2);}
    private double position(double x){return Math.clamp((x-px(phase,0))/(px(phase,1)-px(phase,0)),.001,.999);}
    private double start(int index){return index==0?0:plan().dividers().get(index-1).position();}
    private double end(int index){return index==plan().dividers().size()?1:plan().dividers().get(index).position();}
    private double seconds(){return section==plan().dividers().size()?plan().tailSeconds():plan().dividers().get(section).seconds();}
    private void seconds(double value){
        var d=new ArrayList<>(plan().dividers());
        if(section==d.size())save(new Plan(d,plan().faders(),value));
        else{var old=d.get(section);d.set(section,new Divider(old.position(),value));save(new Plan(d,plan().faders(),plan().tailSeconds()));}
    }
    private void strength(double value){
        var fs=new ArrayList<>(plan().faders());var old=fs.get(fader);fs.set(fader,new Fader(old.position(),value));save(new Plan(plan().dividers(),fs,plan().tailSeconds()));
    }
    private void addDivider(){
        var p=plan();if(p.dividers().size()>=ZoomSections.MAX_MARKERS)return;
        double lo=start(section),hi=end(section);if(hi-lo<.004)return;
        double at=(lo+hi)/2,old=seconds();var ds=new ArrayList<>(p.dividers());
        if(section==ds.size()){ds.add(new Divider(at,old/2));save(new Plan(ds,p.faders(),old/2));}
        else{ds.set(section,new Divider(hi,old/2));ds.add(section,new Divider(at,old/2));save(new Plan(ds,p.faders(),p.tailSeconds()));}
        divider=section;fader=-1;rebuildWidgets();
    }
    private void addFader(){
        var p=plan();if(p.faders().size()>=ZoomSections.MAX_MARKERS)return;
        double at=(start(section)+end(section))/2;
        if(p.faders().stream().anyMatch(f->Math.abs(f.position()-at)<.001))return;
        var fs=new ArrayList<>(p.faders());fs.add(new Fader(at,1));save(new Plan(p.dividers(),fs,p.tailSeconds()));
        fader=0;for(int i=0;i<plan().faders().size();i++)if(plan().faders().get(i).position()==at)fader=i;
        divider=-1;rebuildWidgets();
    }
    private void remove(){
        var p=plan();var ds=new ArrayList<>(p.dividers());var fs=new ArrayList<>(p.faders());double tail=p.tailSeconds();
        if(fader>=0)fs.remove(fader);
        else if(divider>=0){double removed=ds.remove(divider).seconds();
            if(divider==ds.size())tail=Math.min(3,tail+removed);
            else{var n=ds.get(divider);ds.set(divider,new Divider(n.position(),Math.min(3,n.seconds()+removed)));}}
        else return;
        save(new Plan(ds,fs,tail));section=Math.min(section,plan().dividers().size());fader=divider=-1;rebuildWidgets();
    }
    @Override protected void init(){
        w=Math.min(420,width-20);left=(width-w)/2;lineY=48;
        int half=(w-4)/2;
        button(left,90,half,"heu.timeline.divider",this::addDivider);
        button(left+half+4,90,w-half-4,"heu.timeline.fader",this::addFader);
        boolean fade=fader>=0;double max=fade?1:3;
        addRenderableWidget(new AbstractSliderButton(left,114,w,20,Component.empty(),(fade?plan().faders().get(fader).strength():seconds())/max){
            {updateMessage();}
            @Override protected void updateMessage(){setMessage(Component.literal(tr(fade?"heu.timeline.fade":"heu.timeline.section_time")+": "+Math.round(value*max*(fade?100:1000))+(fade?"%":" ms")));}
            @Override protected void applyValue(){double v=Math.round(value*max*(fade?100:1000))/(fade?100d:1000d);if(fade)strength(v);else seconds(v);updateMessage();}
        });
        Button remove=button(left,height-24,half,"heu.curve.remove",this::remove);remove.active=fader>=0||divider>=0;
        button(left+half+4,height-24,w-half-4,"heu.curve.done",this::onClose);
    }
    private Button button(int x,int y,int width,String key,Runnable action){return addRenderableWidget(Button.builder(Component.translatable(key),b->action.run()).bounds(x,y,width,20).build());}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){
        if(e.button()==InputConstants.MOUSE_BUTTON_LEFT&&Math.abs(e.y()-lineY)<=14&&e.x()>=left&&e.x()<=left+w){
            phase=e.x()<=px(0,1)?0:1;double pos=position(e.x());fader=divider=-1;dragging=-1;section=0;
            while(section<plan().dividers().size()&&pos>plan().dividers().get(section).position())section++;
            double best=8;
            // Faders sit below the line, dividers above it, so even overlapping times are selectable.
            if(e.y()>=lineY)for(int i=0;i<plan().faders().size();i++){double d=Math.abs(e.x()-px(phase,plan().faders().get(i).position()));if(d<best){best=d;fader=i;}}
            if(fader<0&&e.y()<=lineY)for(int i=0;i<plan().dividers().size();i++){double d=Math.abs(e.x()-px(phase,plan().dividers().get(i).position()));if(d<best){best=d;divider=i;section=i;}}
            if(fader>=0)dragging=1;else if(divider>=0)dragging=0;
            rebuildWidgets();if(dragging>=0)setDragging(true);return true;
        }return super.mouseClicked(e,dbl);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(dragging>=0&&e.button()==InputConstants.MOUSE_BUTTON_LEFT){
            double x=position(e.x());var p=plan();
            if(dragging==0&&divider>=0){
                var ds=new ArrayList<>(p.dividers());double lo=divider==0?0:ds.get(divider-1).position(),hi=divider+1==ds.size()?1:ds.get(divider+1).position();
                double gap=Math.min(.001,(hi-lo)/3);x=Math.clamp(x,lo+gap,hi-gap);ds.set(divider,new Divider(x,ds.get(divider).seconds()));save(new Plan(ds,p.faders(),p.tailSeconds()));
            }else if(dragging==1&&fader>=0){
                var fs=new ArrayList<>(p.faders());double lo=fader==0?0:fs.get(fader-1).position(),hi=fader+1==fs.size()?1:fs.get(fader+1).position();
                double gap=Math.min(.001,(hi-lo)/3);x=Math.clamp(x,lo+gap,hi-gap);fs.set(fader,new Fader(x,fs.get(fader).strength()));save(new Plan(p.dividers(),fs,p.tailSeconds()));
            }return true;
        }return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){if(dragging>=0){dragging=-1;setDragging(false);rebuildWidgets();return true;}return super.mouseReleased(e);}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.timeline.title"),width/2,4,0xFFCCAAFF);
        g.centeredText(font,tr("heu.timeline.start"),left+font.width(tr("heu.timeline.start"))/2,18,0xFFFFFFFF);
        g.centeredText(font,tr("heu.timeline.target"),width/2,18,0xFFFFFFFF);
        String last=tr("heu.timeline.end");g.centeredText(font,last,left+w-font.width(last)/2,18,0xFFFFFFFF);
        for(int ph=0;ph<2;ph++){
            var p=plans[ph];double prev=0;
            for(int i=0;i<=p.dividers().size();i++){
                double end=i==p.dividers().size()?1:p.dividers().get(i).position(),sec=i==p.dividers().size()?p.tailSeconds():p.dividers().get(i).seconds();
                int x=px(ph,prev),r=px(ph,end);g.fill(x,lineY-2,r,lineY+3,ph==phase&&i==section&&fader<0?0xFFFFD36A:0xFF9264BF);
                String ms=Math.round(sec*1000)+" ms";if(r-x>font.width(ms)+3)g.centeredText(font,ms,(x+r)/2,lineY+15,0xFFDDDDDD);prev=end;
            }
            for(int i=0;i<p.dividers().size();i++){int x=px(ph,p.dividers().get(i).position());g.fill(x-2,lineY-9,x+3,lineY+3,ph==phase&&i==divider?0xFFFFD36A:0xFFEEEEEE);}
            for(int i=0;i<p.faders().size();i++){int x=px(ph,p.faders().get(i).position());g.fill(x-4,lineY+3,x+5,lineY+10,ph==phase&&i==fader?0xFFFFD36A:0xFF71C89B);}
        }
        for(int i=0;i<3;i++){int x=px(0,i);g.fill(x-3,lineY-5,x+4,lineY+6,0xFFCCAAFF);}
        g.centeredText(font,tr("heu.timeline.drag_hint"),width/2,76,0xFFCCCCCC);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(parent);}
}
