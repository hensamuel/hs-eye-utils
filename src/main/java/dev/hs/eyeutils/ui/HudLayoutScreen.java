package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.hud.EyeHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.List;

/** Drag exactly the same row used in gameplay. Food stays anchored to vanilla hunger. */
public final class HudLayoutScreen extends Screen {
    private final Screen parent;
    private boolean dragging;
    private double offsetX,offsetY;
    private static final List<EyeHud.Indicator> ALL=List.of(EyeHud.Indicator.values());
    public HudLayoutScreen(Screen parent){super(Component.literal(tr("heu.text.posicionar_indicadores_3c4bb")));this.parent=parent;}
    @Override protected void init(){
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.salvar_posicao_8af01")),b->onClose()).bounds(width/2-76, height-29,152,20).build());
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.restaurar_fa0eb")),b->{var c=ConfigManager.get().hud;c.activeX=.015;c.activeY=.96;ConfigManager.save();}).bounds(width/2-50,42,100,20).build());
    }
    private int x(){return EyeHud.x(width,ALL.size(),ConfigManager.get().hud);}
    private int y(){return EyeHud.y(height,ConfigManager.get().hud);}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.text.arraste_as_bolinhas_ou_icones_75d59"),width/2,10,0xFFDDCCFF);
        g.centeredText(font,tr("heu.text.a_alimentacao_fica_na_barra_de_fome_074eb"),width/2,24,0xFFCCCCCC);
        var c=ConfigManager.get().hud;int px=x(),py=y(),w=EyeHud.rowWidth(c.indicatorSize,ALL.size());
        g.fill(px-2,py-2,px+w+2,py+c.indicatorSize+2,0x70442A67);
        EyeHud.drawRow(g,px,py,ALL);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        var c=ConfigManager.get().hud;
        if(e.button()==0 && e.x()>=x()-3 && e.x()<=x()+EyeHud.rowWidth(c.indicatorSize,ALL.size())+3 && e.y()>=y()-3 && e.y()<=y()+c.indicatorSize+3){
            dragging=true;offsetX=e.x()-x();offsetY=e.y()-y();return true;
        }return super.mouseClicked(e,doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(dragging){var c=ConfigManager.get().hud;
            c.activeX=Math.clamp((e.x()-offsetX)/Math.max(1,width),0,1);
            c.activeY=Math.clamp((e.y()-offsetY)/Math.max(1,height),0,1);return true;}
        return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){if(dragging){dragging=false;ConfigManager.save();return true;}return super.mouseReleased(e);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
}
