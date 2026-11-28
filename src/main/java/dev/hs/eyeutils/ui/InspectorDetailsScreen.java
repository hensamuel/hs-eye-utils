package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The same detail preferences are accessible from the vanilla and Sodium menus. */
public final class InspectorDetailsScreen extends Screen {
    private final Screen parent;
    public InspectorDetailsScreen(Screen parent){super(Component.literal(tr("heu.text.eye_inspect_detalhes_a590f")));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().inspector;int w=Math.min(220,width-20),x=(width-w)/2,y=Math.max(25,(height-182)/2);
        toggle(x,y,w,tr("heu.text.estados_de_blocos_6cf61"),c.showBlockStates,()->c.showBlockStates=!c.showBlockStates);
        toggle(x,y+22,w,tr("heu.text.detalhes_de_entidades_5a9d6"),c.showEntityDetails,()->c.showEntityDetails=!c.showEntityDetails);
        toggle(x,y+44,w,tr("heu.text.origem_de_itens_46304"),c.showItemMod,()->c.showItemMod=!c.showItemMod);
        toggle(x,y+66,w,tr("heu.text.detalhes_ao_agachar_91db9"),c.detailsOnShift,()->c.detailsOnShift=!c.detailsOnShift);
        toggle(x,y+88,w,tr("heu.text.liquidos_no_mundo_d426d"),c.showWorldFluids,()->c.showWorldFluids=!c.showWorldFluids);
        toggle(x,y+110,w,tr("heu.container.preview"),c.showContainers,()->c.showContainers=!c.showContainers);
        toggle(x,y+132,w,tr("heu.container.shift"),c.containersOnShift,()->c.containersOnShift=!c.containersOnShift);
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.concluido_e6e4c")),b->onClose()).bounds(x,y+154,w,20).build());
    }
    private void toggle(int x,int y,int w,String name,boolean value,Runnable change){addRenderableWidget(Button.builder(Component.literal(name+": "+(value?tr("heu.text.sim_cbb54"):tr("heu.text.nao_b2319"))),b->{change.run();ConfigManager.save();rebuildWidgets();}).bounds(x,y,w,20).build());}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.text.eye_inspect_detalhes_a590f"),width/2,8,0xFFDDCCFF);}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
