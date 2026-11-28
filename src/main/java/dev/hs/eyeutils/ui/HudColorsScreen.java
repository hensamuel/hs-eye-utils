package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.hud.EyeHud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.Locale;

/** Individual or unified colors; no external library needed. */
public final class HudColorsScreen extends Screen {
    private final Screen parent;
    private int selected;
    private int top;
    public HudColorsScreen(Screen parent) {super(Component.literal(tr("heu.text.cores_do_hud_4db7a")));this.parent=parent;}
    @Override protected void init() {
        var c=ConfigManager.get().hud; var i=EyeHud.Indicator.values()[selected];
        int w=Math.min(220,width-16), x=(width-w)/2; top=Math.max(6,(height-172)/2);
        button(x,top+40,w,tr("heu.text.modo_4ad6b")+(c.colorMode==EyeConfig.IndicatorColorMode.UNIFIED?tr("heu.text.cor_unica_267d0"):tr("heu.text.por_funcao_39af1")),()->{
            c.colorMode=c.colorMode==EyeConfig.IndicatorColorMode.UNIFIED?EyeConfig.IndicatorColorMode.PER_FEATURE:EyeConfig.IndicatorColorMode.UNIFIED;changed();});
        if(c.colorMode==EyeConfig.IndicatorColorMode.PER_FEATURE)
            button(x,top+64,w,tr("heu.text.funcao_338a8")+i.localizedLabel(),()->{selected=(selected+1)%EyeHud.Indicator.values().length;rebuildWidgets();});
        EditBox hex=new EditBox(font,x,top+88,w,20,Component.literal(tr("heu.text.cor_hexadecimal_rrggbb_509bb")));
        hex.setMaxLength(7);hex.setValue(EyeHud.color(i,c));hex.setResponder(v->{if(EyeConfig.validColor(v)){
            if(c.colorMode==EyeConfig.IndicatorColorMode.UNIFIED)c.indicatorColor=v.toUpperCase(Locale.ROOT);
            else c.featureColors.put(i.id,v.toUpperCase(Locale.ROOT));ConfigManager.save();}});addRenderableWidget(hex);
        button(x,top+112,w,tr("heu.text.restaurar_cor_padrao_5c5ab"),()->{if(c.colorMode==EyeConfig.IndicatorColorMode.UNIFIED)c.indicatorColor="#6300C2";else c.featureColors.remove(i.id);changed();});
        button(x,top+136,w,tr("heu.text.concluido_e6e4c"),this::onClose);
    }
    private void changed(){ConfigManager.save();rebuildWidgets();}
    private void button(int x,int y,int w,String title,Runnable action){addRenderableWidget(Button.builder(Component.literal(title),b->action.run()).bounds(x,y,w,20).build());}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.text.cores_dos_indicadores_rrggbb_dc7f6"),width/2,top+1,0xFFCCAAFF);
        var c=ConfigManager.get().hud;int size=c.indicatorSize;
        EyeHud.drawRow(g,width/2-EyeHud.rowWidth(size,7)/2,top+12,List.of(EyeHud.Indicator.values()));
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
}
