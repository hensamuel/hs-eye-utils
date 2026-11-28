package dev.hs.eyeutils.ui;
import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.hud.TargetInspector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Configurable layout, using the exact in-game renderer for the preview. */
public final class InspectorLayoutScreen extends Screen {
    private final Screen parent; private boolean dragging; private int panelW,panelH; private double dx,dy;
    public InspectorLayoutScreen(Screen parent){super(Component.literal("Eye Inspect"));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().inspector;
        int w=Math.min(150,(width-24)/2),x=width/2-w-4,rx=width/2+4,y=Math.max(34,Math.min(height/2-40,height-145));
        option(x,y,w,tr("heu.text.opacidade_c9995")+c.opacity+"%",()->c.opacity=c.opacity>=100?20:Math.min(100,c.opacity+10));
        option(rx,y,w,tr("heu.text.distancia_e4ab7")+yes(c.showDistance),()->c.showDistance=!c.showDistance);
        option(x,y+23,w,tr("heu.text.icone_f0ac6")+yes(c.showIcon),()->c.showIcon=!c.showIcon);
        option(rx,y+23,w,tr("heu.text.mineracao_3e4ee")+yes(c.showMiningProgress),()->c.showMiningProgress=!c.showMiningProgress);
        option(x,y+46,w,tr("heu.text.maquinas_65de0")+yes(c.showMachineData),()->c.showMachineData=!c.showMachineData);
        option(rx,y+46,w,tr("heu.text.recursos_em_itens_6a0b0")+yes(c.showItemResources),()->c.showItemResources=!c.showItemResources);
        option(x,y+69,w,tr("heu.text.repor_posicao_8c19d"),()->{c.x=.5;c.y=.04;});
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.mais_opcoes_cddd6")),b->minecraft.gui.setScreen(new InspectorDetailsScreen(this))).bounds(rx,y+69,w,20).build());
        option(x,y+92,w,tr("heu.inspect.width")+": "+Math.round(c.widthFactor*100)+"%",()->c.widthFactor=c.widthFactor>=1.79?.8:Math.round((c.widthFactor+.1)*10)/10d);
        option(rx,y+92,w,tr("heu.inspect.colors"),()->minecraft.gui.setScreen(new InspectorColorsScreen(this)));
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.concluido_e6e4c")),b->onClose()).bounds(width/2-65,height-25,130,20).build());
    }
    private static String yes(boolean value){return value?tr("heu.text.sim_cbb54"):tr("heu.text.nao_b2319");}
    private void option(int x,int y,int w,String label,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(label),b->{action.run();ConfigManager.save();if(minecraft.gui.screen()==this)rebuildWidgets();}).bounds(x,y,w,20).tooltip(Tooltip.create(Component.literal(label))).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){super.extractRenderState(g,mx,my,dt);var p=TargetInspector.preview();var c=ConfigManager.get().inspector;panelW=TargetInspector.panelWidth(g,p,c);panelH=TargetInspector.panelHeight(p);TargetInspector.render(g,p,c);g.centeredText(font,tr("heu.text.arraste_o_painel_para_reposicionar_b0a1b"),width/2,height-38,0xFFDDCCFF);}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){if(super.mouseClicked(e,dbl))return true;var c=ConfigManager.get().inspector;double x=(width-panelW)*c.x,y=(height-panelH)*c.y;if(e.button()==0&&e.x()>=x&&e.x()<=x+panelW&&e.y()>=y&&e.y()<=y+panelH){dragging=true;dx=e.x()-x;dy=e.y()-y;return true;}return false;}
    @Override public boolean mouseDragged(MouseButtonEvent e,double x,double y){if(dragging){var c=ConfigManager.get().inspector;c.x=Math.clamp((e.x()-dx)/Math.max(1,width-panelW),0,1);c.y=Math.clamp((e.y()-dy)/Math.max(1,height-panelH),0,1);return true;}return super.mouseDragged(e,x,y);}
    @Override public boolean mouseReleased(MouseButtonEvent e){if(dragging){dragging=false;ConfigManager.save();return true;}return super.mouseReleased(e);}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
