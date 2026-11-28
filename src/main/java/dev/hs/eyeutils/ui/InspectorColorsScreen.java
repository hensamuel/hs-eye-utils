package dev.hs.eyeutils.ui;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.function.Consumer;
import static dev.hs.eyeutils.i18n.Lang.tr;
public final class InspectorColorsScreen extends Screen {
    private final Screen parent;
    public InspectorColorsScreen(Screen parent){super(Component.translatable("heu.inspect.colors"));this.parent=parent;}
    @Override protected void init(){
        var c=ConfigManager.get().inspector;
        int w=Math.min(200,width-24),x=(width-w)/2,y=Math.max(8,(height-155)/2);
        field(x,y,w,"heu.inspect.accent",c.accentColor,v->c.accentColor=v);
        field(x,y+36,w,"heu.inspect.background",c.backgroundColor,v->c.backgroundColor=v);
        field(x,y+72,w,"heu.inspect.title",c.titleColor,v->c.titleColor=v);
        addRenderableWidget(Button.builder(Component.translatable("heu.text.restaurar_cor_padrao_5c5ab"),b->{c.accentColor="#6300C2";c.backgroundColor="#100D16";c.titleColor="#FFFFFF";ConfigManager.save();rebuildWidgets();}).bounds(x,y+106,w,20).build());
        addRenderableWidget(Button.builder(Component.translatable("heu.text.concluido_e6e4c"),b->onClose()).bounds(x,y+130,w,20).build());
    }
    private void field(int x,int y,int w,String key,String value,Consumer<String> setter){
        EditBox box=new EditBox(font,x,y+10,w,20,Component.translatable(key));
        box.setMaxLength(7);box.setValue(value);box.setResponder(v->{if(EyeConfig.validColor(v)){setter.accept(v);ConfigManager.save();}});addRenderableWidget(box);
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);int y=Math.max(8,(height-155)/2);
        g.centeredText(font,tr("heu.inspect.accent"),width/2,y,0xFFFFFFFF);
        g.centeredText(font,tr("heu.inspect.background"),width/2,y+36,0xFFFFFFFF);
        g.centeredText(font,tr("heu.inspect.title"),width/2,y+72,0xFFFFFFFF);
    }
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
