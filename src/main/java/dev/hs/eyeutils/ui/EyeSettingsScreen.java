package dev.hs.eyeutils.ui;

import dev.hs.eyeutils.compat.ModCompat;
import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.features.CinematicCameraFeature;
import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.OrbitCameraFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/** Lightweight native vanilla menu: category navigation, sliders, toggles and sub-screens. */
public final class EyeSettingsScreen extends Screen {
    private static final String[] COLORS={"#6300C2","#BB88FF","#00FFFF","#33FFAA","#FFAA00","#FF5555","#FFFFFF"};
    public enum Page { VISION, PETS, ZOOM, CAMERAS, CINEMA, HUD, KEYS, INSPECT }
    private Page page=Page.VISION;
    private boolean advancedZoom, advancedCinema, advancedCameras;
    private final Screen parent;
    private int lw,rx,step,start,w, top, footer;
    private int panelLeft,panelRight,navLeft,navWidth;
    private boolean sidebar;
    public EyeSettingsScreen(Screen parent) { this(parent,Page.VISION); }
    public EyeSettingsScreen(Screen parent,Page page) { super(Component.literal("HS Eye Utils")); this.parent=parent; this.page=page; }

    @Override protected void init() {
        var cfg=ConfigManager.get();
        sidebar=width>=420;
        int total=Math.min(440,width-20);
        navWidth=sidebar?92:0;navLeft=(width-total)/2;
        panelLeft=navLeft+(sidebar?navWidth+8:0);panelRight=navLeft+total;
        w=Math.max(45,(panelRight-panelLeft-18)/2);
        lw=panelLeft+6;rx=lw+w+6;
        int panelW=w*2+6;
        top=Math.max(2,(height-(sidebar?151:182))/2);
        start=top+(sidebar?22:51);step=Math.min(23,Math.max(20,(height-start-25)/5));
        footer=Math.min(height-23,start+5*step+2);
        Page[] pages=Page.values();
        String[] tabs={tr("heu.text.visao_a6ad9"),tr("heu.text.pets_750e9"),"Zoom",tr("heu.text.cameras_3f6f3"),tr("heu.text.cinema_2d365"),"HUD",tr("heu.text.atalhos_63118"),tr("heu.text.inspect_35a9d")};
        for(int i=0;i<pages.length;i++) {
            final Page selected=pages[i];int tabWidth=sidebar?navWidth-8:panelW/4;
            int xx=sidebar?navLeft+4:lw+(i%4)*tabWidth;
            int yy=sidebar?top+17+i*17:top+16+(i/4)*16;
            Button tab=Button.builder(Component.literal(tabs[i]),b->{page=selected;rebuildWidgets();})
                    .bounds(xx,yy,tabWidth-(sidebar?0:2),15).build();
            tab.active=page!=selected;addRenderableWidget(tab);
        }
        switch(page) {
            case VISION -> {
                toggle(0,0,tr("heu.text.visao_noturna_d6cf5"),()->cfg.nightVision.enabled,v->cfg.nightVision.enabled=v);
                toggle(0,1,"Pet Vision",()->cfg.petVision.enabled,v->cfg.petVision.enabled=v);
                toggle(0,2,tr("heu.text.fov_estendido_47953"),()->cfg.fov.enabled,v->cfg.fov.enabled=v);
                slider(0,3,tr("heu.text.campo_de_visao_23abe"),()->cfg.fov.degrees,v->cfg.fov.degrees=(float)v,30,170);
                if (ModCompat.POLICY.zoom()) toggle(1,0,"Zoom",()->cfg.zoom.enabled,v->cfg.zoom.enabled=v);
                else delegated(1,0,ModCompat.POLICY.zoomProvider());
                select(1,1,()->tr("heu.text.pets_b937c")+visibility(cfg.petVision.mode),b->cfg.petVision.mode=EyeConfig.Visibility.values()[(cfg.petVision.mode.ordinal()+1)%3]);
                slider(1,2,tr("heu.text.alcance_pets_987a2"),()->cfg.petVision.maxDistance,v->cfg.petVision.maxDistance=v,4,128);
                addButton(rx,start+3*step,w,tr("heu.text.escolher_pets_individualmente_57702"),b->minecraft.gui.setScreen(new PetSelectionScreen(this)));
                addButton(lw,start+4*step,w*2+6,tr("heu.config.transfer"),b->minecraft.gui.setScreen(new ConfigTransferScreen(this)));
            }
            case PETS -> {
                toggle(0,0,tr("heu.text.lobos_b195e"),()->cfg.petVision.wolves,v->cfg.petVision.wolves=v);
                toggle(0,1,tr("heu.text.gatos_c1c05"),()->cfg.petVision.cats,v->cfg.petVision.cats=v);
                toggle(0,2,tr("heu.text.papagaios_bc519"),()->cfg.petVision.parrots,v->cfg.petVision.parrots=v);
                toggle(0,3,tr("heu.text.montarias_a2f58"),()->cfg.petVision.mounts,v->cfg.petVision.mounts=v);
                toggle(1,0,"Nautilus",()->cfg.petVision.nautiluses,v->cfg.petVision.nautiluses=v);
                toggle(1,1,tr("heu.text.ignorar_vidro_de623"),()->cfg.petVision.ignoreGlass,v->cfg.petVision.ignoreGlass=v);
                toggle(1,2,tr("heu.text.somente_escolhidos_dc710"),()->cfg.petVision.selectedOnly,v->cfg.petVision.selectedOnly=v);
                addButton(lw,start+4*step,w,tr("heu.text.selecionar_pets_8b812"),b->minecraft.gui.setScreen(new PetSelectionScreen(this)));
                addButton(rx,start+3*step,w,tr("heu.text.cor_8adf4")+cfg.petVision.color,b->{
                    String current=cfg.petVision.color;
                    int idx=-1;
                    for(int i=0;i<COLORS.length;i++) if(COLORS[i].equalsIgnoreCase(current)) idx=i;
                    cfg.petVision.color=COLORS[(idx+1)%COLORS.length];
                    ConfigManager.save();rebuildWidgets();
                });
                addButton(rx,start+4*step,w,tr("heu.text.editar_cor_hexadecimal_962e2"),b->minecraft.gui.setScreen(new PetColorScreen(this)));
            }
            case ZOOM -> {
                if (!ModCompat.POLICY.zoom()) { delegated(0,0,ModCompat.POLICY.zoomProvider()); break; }
                if(advancedZoom){
                    toggle(0,0,tr("heu.text.lembrar_scroll_eaf23"),()->cfg.zoom.rememberScroll,v->cfg.zoom.rememberScroll=v);
                    toggle(0,1,tr("heu.text.zoom_na_mao_c8ddd"),()->cfg.zoom.affectHand,v->cfg.zoom.affectHand=v);
                    toggle(0,2,tr("heu.text.sem_balanco_no_zoom_0caab"),()->cfg.zoom.reduceBob,v->cfg.zoom.reduceBob=v);
                    slider(1,0,tr("heu.text.transicao_scroll_s_70d97"),()->cfg.zoom.scrollSeconds,v->cfg.zoom.scrollSeconds=v,0,1.5);
                    addButton(rx,start+step,w,tr("heu.curve.editor"),b->minecraft.gui.setScreen(new ZoomCurveScreen(this)));
                } else {
                toggle(0,0,tr("heu.text.ativar_zoom_c97f2"),()->cfg.zoom.enabled,v->cfg.zoom.enabled=v);
                select(0,1,()->tr("heu.text.tecla_4f254")+act(cfg.zoom.activation),b->{cfg.zoom.activation=other(cfg.zoom.activation);cfg.zoom.active=false;});
                slider(0,2,tr("heu.text.ampliacao_inicial_46546"),()->cfg.zoom.factor,v->cfg.zoom.factor=v,cfg.zoom.minFactor,cfg.zoom.maxFactor);
                slider(0,3,tr("heu.text.minimo_20874"),()->cfg.zoom.minFactor,v->cfg.zoom.minFactor=v,1,Math.max(1.2,cfg.zoom.maxFactor-0.1));
                slider(0,4,tr("heu.text.maximo_f9f41"),()->cfg.zoom.maxFactor,v->cfg.zoom.maxFactor=v,Math.max(1.2,cfg.zoom.minFactor+0.1),64);
                slider(1,0,tr("heu.text.passo_relativo_0_25_25_0e048"),()->cfg.zoom.scrollStep,v->cfg.zoom.scrollStep=v,.05,1);
                slider(1,1,tr("heu.text.velocidade_mouse_893aa"),()->cfg.zoom.cameraSpeed,v->cfg.zoom.cameraSpeed=v,.1,3);
                slider(1,2,tr("heu.text.suavidade_mouse_8f707"),()->cfg.zoom.cameraSmoothing,v->cfg.zoom.cameraSmoothing=v,0,.95);
                slider(1,3,tr("heu.text.fade_in_s_59a51"),()->cfg.zoom.fadeInSeconds,v->cfg.zoom.fadeInSeconds=v,0,3);
                slider(1,4,tr("heu.text.fade_out_s_4520c"),()->cfg.zoom.fadeOutSeconds,v->cfg.zoom.fadeOutSeconds=v,0,3);
                }
            }
            case CAMERAS -> {
                if(advancedCameras){
                    toggle(0,0,tr("heu.orbit.lock"),()->cfg.orbitCamera.lockMovementHeading,v->cfg.orbitCamera.lockMovementHeading=v);
                    if(ModCompat.POLICY.fixed()){toggle(0,1,tr("heu.camera.thirdperson"),()->cfg.orbitCamera.thirdPersonDistanceEnabled,v->cfg.orbitCamera.thirdPersonDistanceEnabled=v);slider(0,2,tr("heu.text.distancia_fbf15"),()->cfg.orbitCamera.thirdPersonDistance,v->cfg.orbitCamera.thirdPersonDistance=v,2,100);}
                }else{
                if (ModCompat.POLICY.fixed()) {
                toggle(0,0,tr("heu.text.camera_fixa_80c60"),()->cfg.freeCamera.enabled,v->FreeCameraFeature.setEnabled(minecraft,v));
                select(0,1,()->tr("heu.text.atalho_c_d4e26")+act(cfg.freeCamera.activation),b->cfg.freeCamera.activation=other(cfg.freeCamera.activation));
                toggle(0,2,tr("heu.text.sem_balanco_6033e"),()->cfg.freeCamera.removeBobbing,v->cfg.freeCamera.removeBobbing=v);
                toggle(0,3,tr("heu.text.sem_dano_visual_93536"),()->cfg.freeCamera.removeHurtShake,v->cfg.freeCamera.removeHurtShake=v);
                } else delegated(0,0,ModCompat.POLICY.fixedProvider());
                toggle(1,0,tr("heu.text.camera_livre_b_23b7a"),()->cfg.orbitCamera.enabled,v->OrbitCameraFeature.setEnabled(minecraft,v));
                select(1,1,()->tr("heu.text.atalho_b_dfb63")+act(cfg.orbitCamera.activation),b->cfg.orbitCamera.activation=other(cfg.orbitCamera.activation));
                toggle(1,2,tr("heu.orbit.face_wasd"),()->cfg.orbitCamera.cameraRelativeMovement,v->cfg.orbitCamera.cameraRelativeMovement=v);
                slider(1,3,tr("heu.text.distancia_fbf15"),()->cfg.orbitCamera.distance,v->cfg.orbitCamera.distance=v,2,100);
                slider(0,4,tr("heu.text.mouse_orbital_b6a13"),()->cfg.orbitCamera.mouseSpeed,v->cfg.orbitCamera.mouseSpeed=v,.1,3);
                slider(1,4,tr("heu.text.suavidade_f2667"),()->cfg.orbitCamera.mouseSmoothing,v->cfg.orbitCamera.mouseSmoothing=v,0,.95);
                }
            }
            case CINEMA -> {
                if(advancedCinema){
                    toggle(0,0,tr("heu.text.enquadrar_player_custom_d1e62"),()->cfg.cinematic.lookAtPlayer,v->cfg.cinematic.lookAtPlayer=v);
                    toggle(0,1,tr("heu.text.visao_estavel_c1f2e"),()->cfg.cinematic.stableView,v->cfg.cinematic.stableView=v);
                    toggle(0,2,tr("heu.cinema.adaptive"),()->cfg.cinematic.adaptiveView,v->cfg.cinematic.adaptiveView=v);
                    addButton(rx,start,w,tr("heu.camera.profiles"),b->minecraft.gui.setScreen(new CameraProfilesScreen(this)));
                } else {
                toggle(0,0,tr("heu.text.camera_cinematografica_c25a8"),()->cfg.cinematic.enabled,v->CinematicCameraFeature.setEnabled(minecraft,v));
                select(0,1,()->tr("heu.text.atalho_g_ab8fb")+act(cfg.cinematic.activation),b->cfg.cinematic.activation=other(cfg.cinematic.activation));
                select(0,2,()->tr("heu.text.perspectiva_ea1e5")+dev.hs.eyeutils.i18n.Lang.enumComponent(cfg.cinematic.preset).getString(),b->{
                    var all=EyeConfig.CameraPreset.values();cfg.cinematic.preset=all[(cfg.cinematic.preset.ordinal()+1)%all.length];
                });
                toggle(0,3,tr("heu.text.colisao_de_camera_cdcc8"),()->cfg.cinematic.clipWalls,v->cfg.cinematic.clipWalls=v);
                slider(0,4,tr("heu.text.suavidade_f2667"),()->cfg.cinematic.smoothing,v->cfg.cinematic.smoothing=v,0,.95);
                slider(1,0,tr("heu.text.distancia_custom_eacb6"),()->cfg.cinematic.distance,v->cfg.cinematic.distance=v,-100,100);
                slider(1,1,tr("heu.text.lateral_custom_e2c0c"),()->cfg.cinematic.horizontal,v->cfg.cinematic.horizontal=v,-12,12);
                slider(1,2,tr("heu.text.altura_custom_829d6"),()->cfg.cinematic.vertical,v->cfg.cinematic.vertical=v,-12,12);
                slider(1,3,tr("heu.text.yaw_custom_049e2"),()->cfg.cinematic.yawOffset,v->cfg.cinematic.yawOffset=v,-180,180);
                slider(1,4,tr("heu.text.pitch_custom_4d856"),()->cfg.cinematic.pitchOffset,v->cfg.cinematic.pitchOffset=v,-80,80);
                }
            }
            case INSPECT -> {
                toggle(0,0,"Eye Inspect",()->cfg.inspector.enabled,v->cfg.inspector.enabled=v);
                toggle(0,1,tr("heu.text.blocos_2478d"),()->cfg.inspector.blocks,v->cfg.inspector.blocks=v);
                toggle(0,2,tr("heu.text.entidades_7c42e"),()->cfg.inspector.entities,v->cfg.inspector.entities=v);
                toggle(0,3,tr("heu.text.nome_do_mod_97de8"),()->cfg.inspector.showMod,v->cfg.inspector.showMod=v);
                toggle(0,4,tr("heu.text.saude_e_armadura_af04d"),()->cfg.inspector.showHealth,v->cfg.inspector.showHealth=v);
                toggle(1,0,tr("heu.text.crescimento_0e984"),()->cfg.inspector.showGrowth,v->cfg.inspector.showGrowth=v);
                toggle(1,1,"Redstone",()->cfg.inspector.showRedstone,v->cfg.inspector.showRedstone=v);
                toggle(1,2,tr("heu.text.ferramenta_3fd77"),()->cfg.inspector.showTool,v->cfg.inspector.showTool=v);
                toggle(1,3,tr("heu.text.ocultar_com_jade_a3bf3"),()->cfg.inspector.hideWithJade,v->cfg.inspector.hideWithJade=v);
                addButton(rx,start+4*step,w,tr("heu.text.aparencia_02a54"),b->minecraft.gui.setScreen(new InspectorLayoutScreen(this)));
            }
            case HUD -> {
                toggle(0,0,tr("heu.text.indicadores_ativos_61b38"),()->cfg.hud.showActiveFeatures,v->cfg.hud.showActiveFeatures=v);
                select(0,1,()->tr("heu.text.estilo_0f267")+(cfg.hud.indicatorStyle==EyeConfig.IndicatorStyle.DOTS?tr("heu.text.bolinhas_15f73"):tr("heu.text.icones_f884c")),b->cfg.hud.indicatorStyle=cfg.hud.indicatorStyle==EyeConfig.IndicatorStyle.DOTS?EyeConfig.IndicatorStyle.ICONS:EyeConfig.IndicatorStyle.DOTS);
                slider(0,2,tr("heu.text.tamanho_px_47583"),()->cfg.hud.indicatorSize,v->cfg.hud.indicatorSize=(int)Math.round(v),4,16);
                toggle(0,3,tr("heu.text.fundo_discreto_f3f2f"),()->cfg.hud.background,v->cfg.hud.background=v);
                addButton(lw,start+4*step,w,tr("heu.text.cores_dos_indicadores_6502d"),b->minecraft.gui.setScreen(new HudColorsScreen(this)));
                if (ModCompat.POLICY.food()) {
                toggle(1,0,tr("heu.text.previa_da_comida_8da33"),()->cfg.hud.showFoodPreview,v->cfg.hud.showFoodPreview=v);
                toggle(1,1,tr("heu.text.saturacao_atual_9fa91"),()->cfg.hud.showCurrentSaturation,v->cfg.hud.showCurrentSaturation=v);
                toggle(1,2,tr("heu.text.previa_pulsante_e2d48"),()->cfg.hud.animateFoodPreview,v->cfg.hud.animateFoodPreview=v);
                toggle(1,3,tr("heu.food.tooltip"),()->cfg.hud.showFoodTooltip,v->cfg.hud.showFoodTooltip=v);
                } else delegated(1,0,ModCompat.POLICY.foodProvider());
                
                toggle(1,4,tr("heu.text.colorir_icones_02020"),()->cfg.hud.tintIcons,v->cfg.hud.tintIcons=v);
            }
            case KEYS -> {
                addButton(0,start,w*2+6,tr("heu.text.abrir_os_atalhos_do_minecraft_72ca7"),b->minecraft.gui.setScreen(new KeyBindsScreen(this,minecraft.options)));
                addButton(0,start+step,w*2+6,tr("heu.text.k_menu_n_noturna_p_pets_z_zoom_91307"),b->minecraft.gui.setScreen(new KeyBindsScreen(this,minecraft.options)));
                addButton(0,start+2*step,w*2+6,tr("heu.text.v_fov_c_fixa_b_livre_g_cinema_0fc31"),b->minecraft.gui.setScreen(new KeyBindsScreen(this,minecraft.options)));
                addButton(0,start+3*step,w*2+6,tr("heu.config.transfer"),b->minecraft.gui.setScreen(new ConfigTransferScreen(this)));
                addButton(0,start+4*step,w*2+6,tr("heu.text.recarregar_configuracoes_c3e7e"),b->{
                    FreeCameraFeature.setEnabled(minecraft,false);
                    OrbitCameraFeature.setEnabled(minecraft,false);
                    CinematicCameraFeature.setEnabled(minecraft,false);
                    ConfigManager.load();rebuildWidgets();
                });
            }
        }
        if((page==Page.ZOOM && ModCompat.POLICY.zoom()) || page==Page.CINEMA || page==Page.CAMERAS){
            boolean advanced=page==Page.ZOOM?advancedZoom:page==Page.CINEMA?advancedCinema:advancedCameras;
            addButton(lw,footer,w,advanced?tr("heu.text.opcoes_principais_72987"):tr("heu.text.mais_opcoes_cddd6"),b->{
                if(page==Page.ZOOM)advancedZoom=!advancedZoom;else if(page==Page.CINEMA)advancedCinema=!advancedCinema;else advancedCameras=!advancedCameras;
                rebuildWidgets();
            });
            addButton(rx,footer,w,tr("heu.text.concluido_e6e4c"),b->onClose());
        } else if(page==Page.HUD){
            addButton(lw,footer,w,tr("heu.text.posicionar_indicadores_fd3c5"),b->minecraft.gui.setScreen(new HudLayoutScreen(this)));
            addButton(rx,footer,w,tr("heu.text.concluido_e6e4c"),b->onClose());
        } else if (page==Page.VISION && SettingsRouter.hasSodium()) {
            addButton(lw,footer,w,tr("heu.menu.open_sodium"),b->{
                ConfigManager.save();
                if (!SettingsRouter.openSodium(minecraft)) {
                    b.setMessage(Component.translatable("heu.menu.sodium_unavailable"));
                    b.active=false;
                }
            });
            addButton(rx,footer,w,tr("heu.text.concluido_e6e4c"),b->onClose());
        } else addButton(width/2-77,footer,154,tr("heu.text.concluido_e6e4c"),b->onClose());
    }
    private void navigate(int d) { Page[] pages=Page.values(); page=pages[Math.floorMod(page.ordinal()+d,pages.length)]; rebuildWidgets(); }
    private static String pageName(Page p) {return switch(p){
        case VISION -> tr("heu.text.visao_geral_ff92e"); case PETS -> "Pet Vision";case ZOOM -> "Zoom";
        case CAMERAS -> tr("heu.text.cameras_3f6f3");case CINEMA -> tr("heu.text.cinematografica_50475");case HUD -> tr("heu.text.indicadores_hud_bce1b");case KEYS -> tr("heu.text.atalhos_63118");case INSPECT -> "Eye Inspect";};}
    private static String visibility(EyeConfig.Visibility v){return switch(v){case ALWAYS->tr("heu.text.sempre_2c0d2");case OCCLUDED_ONLY->tr("heu.text.obstaculos_bff2a");case VISIBLE_ONLY->tr("heu.text.visivel_4d56e");};}
    private static EyeConfig.Activation other(EyeConfig.Activation a){return a==EyeConfig.Activation.HOLD?EyeConfig.Activation.TOGGLE:EyeConfig.Activation.HOLD;}
    private static String act(EyeConfig.Activation a){return a==EyeConfig.Activation.HOLD?tr("heu.text.segurar_9edff"):tr("heu.text.alternar_ef594");}
    private int x(int col){return col==0?lw:rx;}
    private void delegated(int col,int row,String provider) {
        Button status=Button.builder(ModCompat.delegated(provider),b->{}).bounds(x(col),start+row*step,w,20).build();
        status.active=false;addRenderableWidget(status);
    }
    private void toggle(int col,int row,String label,BooleanSupplier get,Consumer<Boolean> set){
        selectAt(x(col),start+row*step,w,()->label+": "+(get.getAsBoolean()?tr("heu.text.ligado_790fe"):tr("heu.text.desligado_9f2f9")),b->set.accept(!get.getAsBoolean()));
    }
    private void select(int col,int row,Supplier<String> label,Consumer<Button> handler){selectAt(x(col),start+row*step,w,label,handler);}
    private void slider(int col,int row,String label,DoubleSupplier get,DoubleConsumer set,double min,double max){
        addRenderableWidget(new EyeSlider(x(col),start+row*step,w,label,get,set,min,max));
    }
    private void selectAt(int xx,int yy,int ww,Supplier<String> label,Consumer<Button> handler){
        addRenderableWidget(Button.builder(Component.literal(label.get()),b->{handler.accept(b);ConfigManager.save();b.setMessage(Component.literal(label.get()));})
                .bounds(xx,yy,ww,20).build());
    }
    private void addButton(int x,int y,int ww,String text,Consumer<Button> action){
        // Zero x is an alias for the left column in HUD and keys pages.
        addRenderableWidget(Button.builder(Component.literal(text),b->action.accept(b))
                .bounds(x==0?lw:x,y,ww,20).build());
    }
    private static final class EyeSlider extends AbstractSliderButton {
        private final String caption;
        private final DoubleSupplier getter;
        private final DoubleConsumer setter;
        private final double min,max;
        EyeSlider(int x,int y,int width,String label,DoubleSupplier get,DoubleConsumer set,double low,double high){
            super(x,y,width,20,Component.literal(label),Math.clamp((get.getAsDouble()-low)/Math.max(.0001,high-low),0,1));
            caption=label;getter=get;setter=set;min=low;max=high;updateMessage();
        }
        @Override protected void updateMessage(){
            if(caption!=null) setMessage(Component.literal(caption+": "+String.format(Locale.ROOT,"%.2f",getter.getAsDouble())));
        }
        @Override protected void applyValue(){
            if(setter!=null){setter.accept(Math.round((min+(max-min)*value)*100.0)/100.0);ConfigManager.save();}
        }
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float delta){
        // Draw framed panels before vanilla widgets; no player preview or external textures.
        frame(g,panelLeft,top+12,panelRight,Math.min(height,footer+23));
        if(sidebar)frame(g,navLeft,top+12,navLeft+navWidth,Math.min(height,top+154));
        super.extractRenderState(g,mouseX,mouseY,delta);
        g.centeredText(font,"HS Eye Utils  •  "+pageName(page),width/2,top+1,0xFFCCAAFF);
    }
    private static void frame(GuiGraphicsExtractor g,int x,int y,int r,int b){
        g.fill(x,y,r,b,0xFF121216);g.fill(x+1,y+1,r-1,b-1,0xFFC4C4CA);
        g.fill(x+3,y+3,r-3,b-3,0xFF55535D);g.fill(x+4,y+4,r-4,b-4,0xEE201B27);
        g.fill(x+4,y+4,r-4,y+5,0xFF8254BD);
    }
    @Override public void onClose(){ConfigManager.save();minecraft.gui.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
