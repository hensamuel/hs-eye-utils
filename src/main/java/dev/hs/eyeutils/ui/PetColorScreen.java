package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Locale;

/** Dedicated color editor, shared by the native settings route and Sodium. */
public final class PetColorScreen extends Screen {
    private final Screen parent;
    private int top;
    public PetColorScreen(Screen parent){super(Component.literal(tr("heu.text.cor_do_pet_vision_cb860")));this.parent=parent;}
    @Override protected void init(){
        int w=Math.min(190,width-16),x=(width-w)/2;top=Math.max(6,(height-112)/2);
        EditBox box=new EditBox(font,x,top+40,w,20,Component.literal(tr("heu.text.cor_hexadecimal_658fb")));
        box.setMaxLength(7);box.setValue(ConfigManager.get().petVision.color);
        box.setResponder(v->{if(EyeConfig.validColor(v)){ConfigManager.get().petVision.color=v.toUpperCase(Locale.ROOT);ConfigManager.save();}});
        addRenderableWidget(box);
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.roxo_padrao_cfac6")),b->{box.setValue("#6300C2");}).bounds(x,top+64,w,20).build());
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.concluido_e6e4c")),b->onClose()).bounds(x,top+88,w,20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);g.centeredText(font,tr("heu.text.cor_do_pet_vision_rrggbb_80fd1"),width/2,top,0xFFDDCCFF);
        g.fill(width/2-34,top+14,width/2+34,top+34,0xFF000000|ConfigManager.get().petRgb());
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
}
