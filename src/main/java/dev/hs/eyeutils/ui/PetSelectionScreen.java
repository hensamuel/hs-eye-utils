package dev.hs.eyeutils.ui;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.PetVisionFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Locally owned pets only. Selection persists by UUID even after a pet unloads. */
public final class PetSelectionScreen extends Screen {
    private final Screen parent;
    private int page;
    private final List<Entity> pets = new ArrayList<>();
    public PetSelectionScreen(Screen parent) {super(Component.literal(tr("heu.text.hs_eye_utils_meus_pets_fc4c2"))); this.parent=parent;}
    @Override protected void init() {
        pets.clear();
        Minecraft mc=Minecraft.getInstance();
        if(mc.player!=null && mc.level!=null) {
            pets.addAll(mc.level.getEntities(mc.player, mc.player.getBoundingBox().inflate(128), e -> PetVisionFeature.isOwnedPet(e, mc)));
            pets.sort(Comparator.comparing(e -> e.getName().getString()));
        }
        page = Math.clamp(page, 0, Math.max(0, (pets.size() - 1) / 5));
        var selection=ConfigManager.get().petVision.selectedPets;
        int top=Math.max(35,height/2-92), cx=width/2;
        addRenderableWidget(Button.builder(Component.literal(ConfigManager.get().petVision.selectedOnly ? tr("heu.text.filtro_apenas_selecionados_cbdab") : tr("heu.text.filtro_todos_os_meus_pets_94f7a")),b->{
            ConfigManager.get().petVision.selectedOnly=!ConfigManager.get().petVision.selectedOnly;
            ConfigManager.save();rebuildWidgets();
        }).bounds(cx-135,top-26,270,20).build());
        int from=page*5;
        for(int i=from;i<Math.min(from+5,pets.size());i++) {
            Entity e=pets.get(i);
            String id=e.getUUID().toString();
            boolean selected=selection.containsKey(id);
            String label=(selected ? "[✓] ": "[ ] ")+e.getName().getString()+"  ("+e.getType().toString()+")";
            addRenderableWidget(Button.builder(Component.literal(label),b->{
                if(selection.containsKey(id)) selection.remove(id);
                else selection.put(id,e.getName().getString());
                ConfigManager.save();rebuildWidgets();
            }).bounds(cx-135,top+(i-from)*24,270,20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("◀"),b->{page=Math.max(0,page-1);rebuildWidgets();})
                .bounds(cx-135,top+124,43,20).build());
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.atualizar_e0520")),b->rebuildWidgets())
                .bounds(cx-87,top+124,85,20).build());
        addRenderableWidget(Button.builder(Component.literal("▶"),b->{page=Math.min(Math.max(0,(pets.size()-1)/5),page+1);rebuildWidgets();})
                .bounds(cx+4,top+124,43,20).build());
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.limpar_selecao_65cce")),b->{selection.clear();ConfigManager.save();rebuildWidgets();})
                .bounds(cx+53,top+124,82,20).build());
        addRenderableWidget(Button.builder(Component.literal(tr("heu.text.voltar_04b2b")),b->onClose())
                .bounds(cx-78,top+150,156,20).build());
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float delta) {
        super.extractRenderState(g,mouseX,mouseY,delta);
        g.centeredText(font,tr("heu.text.pets_carregados_eda10")+pets.size()+" | Marcados: "+ConfigManager.get().petVision.selectedPets.size(),width/2,9,0xFF6300C2);
        if (pets.isEmpty()) g.centeredText(font,tr("heu.text.nenhum_pet_proprio_carregado_por_perto_7bd91"),width/2,height/2,0xFFDDDDEE);
    }
    @Override public void onClose() {ConfigManager.save();minecraft.gui.setScreen(parent);}
}
