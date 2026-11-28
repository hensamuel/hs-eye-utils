package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.OrbitCameraFeature;
import dev.hs.eyeutils.features.CinematicCameraFeature;
import dev.hs.eyeutils.features.ZoomFeature;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Portable JSON text field and pretty-printed local file exchange. */
public final class ConfigTransferScreen extends Screen {
    private final Screen parent;
    private EditBox json;
    private String draft,status="";
    private boolean error, applied;
    public ConfigTransferScreen(Screen parent){
        super(Component.translatable("heu.config.transfer"));this.parent=parent;draft=ConfigManager.exportText();
    }
    @Override protected void init(){
        int w=Math.min(380,width-16),x=(width-w)/2,half=(w-4)/2;
        json=new EditBox(font,x,32,w,20,Component.translatable("heu.config.transfer"));
        json.setMaxLength(1024*1024);json.setValue(draft);json.setResponder(v->draft=v);addRenderableWidget(json);
        button(x,56,half,"heu.config.current",()->{json.setValue(ConfigManager.exportText());ok("heu.config.loaded");});
        button(x+half+4,56,w-half-4,"heu.config.apply",()->apply(draft));
        button(x,80,half,"heu.config.export",()->{try{ConfigManager.exportFile();ok("heu.config.exported");}catch(Exception e){fail(e);}});
        button(x+half+4,80,w-half-4,"heu.config.import",()->{try{
            var next=ConfigManager.validateImport(ConfigManager.readShareFile());
            // Normalize external multiline text for the single-line editor, without applying yet.
            json.setValue(new com.google.gson.Gson().toJson(next));ok("heu.config.loaded");
        }catch(Exception e){fail(e);}});
        button(x,104,w,"heu.config.backup",()->{try{
            var next=ConfigManager.validateImport(ConfigManager.readBackupFile());
            json.setValue(new com.google.gson.Gson().toJson(next));ok("heu.config.loaded");
        }catch(Exception e){fail(e);}});
        button(width/2-60,height-24,120,"heu.curve.done",this::onClose);
    }
    private void button(int x,int y,int w,String key,Runnable action){
        addRenderableWidget(Button.builder(Component.translatable(key),b->action.run()).bounds(x,y,w,20).build());
    }
    private void ok(String key){error=false;status=tr(key);}
    private void fail(Exception e){error=true;status=tr("heu.config.invalid");System.err.println("[HS Eye Utils] "+e.getMessage());}
    private void apply(String text){
        try{
            var next=ConfigManager.validateImport(text);
            // Restore vanilla camera state before changing configuration references.
            FreeCameraFeature.setEnabled(minecraft,false);
            OrbitCameraFeature.setEnabled(minecraft,false);
            CinematicCameraFeature.setEnabled(minecraft,false);
            ZoomFeature.resetTransient();
            ConfigManager.applyImport(next);
            json.setValue(ConfigManager.exportText());applied=true;ok("heu.config.applied");
        }catch(Exception e){fail(e);}
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float dt){
        super.extractRenderState(g,mx,my,dt);
        g.centeredText(font,tr("heu.config.transfer"),width/2,5,0xFFCCAAFF);
        g.centeredText(font,tr("heu.config.text_hint"),width/2,18,0xFFCCCCCC);
        g.centeredText(font,"config/hs-eye-utils-share.json",width/2,130,0xFFCCCCCC);
        g.centeredText(font,tr("heu.config.file_hint"),width/2,141,0xFFCCCCCC);
        g.centeredText(font,status,width/2,153,error?0xFFFF6666:0xFF88DD99);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){minecraft.gui.setScreen(applied?new EyeSettingsScreen(null):parent);}
}
