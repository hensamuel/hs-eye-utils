package dev.hs.eyeutils.ui;

import dev.hs.eyeutils.platform.PlatformServices;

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
import net.minecraft.client.gui.components.Tooltip;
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
    private int scrollRow,visibleRows,maxRows,contentTop;
    private boolean content=true;
    private final Screen parent;
    private int lw,rx,step,start,w, top, footer;
    private int panelLeft,panelRight,navLeft,navWidth;
    private boolean sidebar;
    public EyeSettingsScreen(Screen parent) { this(parent,Page.VISION); }
    public EyeSettingsScreen(Screen parent,Page page) { super(Component.literal("HS Eye Utils")); this.parent=parent; this.page=page; }

    @Override protected void init() {
        var cfg=ConfigManager.get();
        sidebar=width>=420;
        int total=Math.min(580,width-20);
        navWidth=sidebar?92:0;navLeft=(width-total)/2;
        panelLeft=navLeft+(sidebar?navWidth+8:0);panelRight=navLeft+total;
        w=Math.max(45,(panelRight-panelLeft-18)/2);
        lw=panelLeft+6;rx=lw+w+6;
        int panelW=w*2+6;
        top=4;step=23;contentTop=top+(sidebar?22:51);footer=height-26;
        maxRows=switch(page){case ZOOM,CAMERAS,CINEMA -> 8;case HUD -> 6;default -> 5;};
        visibleRows=Math.max(1,(footer-contentTop-3)/step);
        scrollRow=Math.clamp(scrollRow,0,Math.max(0,maxRows-visibleRows));start=contentTop-scrollRow*step;content=false;
        Page[] pages=Page.values();
        String[] tabs={tr("heu.text.visao_a6ad9"),tr("heu.text.pets_750e9"),"Zoom",tr("heu.text.cameras_3f6f3"),tr("heu.text.cinema_2d365"),"HUD",tr("heu.text.atalhos_63118"),tr("heu.text.inspect_35a9d")};
        for(int i=0;i<pages.length;i++) {
            final Page selected=pages[i];int tabWidth=sidebar?navWidth-8:panelW/4;
            int xx=sidebar?navLeft+4:lw+(i%4)*tabWidth;
            int yy=sidebar?top+17+i*17:top+16+(i/4)*16;
            Button tab=Button.builder(Component.literal(tabs[i]),b->{page=selected;scrollRow=0;rebuildWidgets();})
                    .bounds(xx,yy,tabWidth-(sidebar?0:2),15).tooltip(Tooltip.create(Component.translatable("heu.tip.tab",tabs[i]))).build();
            tab.active=page!=selected;addRenderableWidget(tab);
        }
        content=true;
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

                    toggle(0,5,tr("heu.text.lembrar_scroll_eaf23"),()->cfg.zoom.rememberScroll,v->cfg.zoom.rememberScroll=v);
                    toggle(0,6,tr("heu.text.zoom_na_mao_c8ddd"),()->cfg.zoom.affectHand,v->cfg.zoom.affectHand=v);
                    toggle(0,7,tr("heu.text.sem_balanco_no_zoom_0caab"),()->cfg.zoom.reduceBob,v->cfg.zoom.reduceBob=v);
                    slider(1,5,tr("heu.text.transicao_scroll_s_70d97"),()->cfg.zoom.scrollSeconds,v->cfg.zoom.scrollSeconds=v,0,1.5);

                toggle(0,0,tr("heu.text.ativar_zoom_c97f2"),()->cfg.zoom.enabled,v->cfg.zoom.enabled=v);
                select(0,1,()->tr("heu.text.tecla_4f254")+act(cfg.zoom.activation),b->{cfg.zoom.activation=other(cfg.zoom.activation);cfg.zoom.active=false;});
                slider(0,2,tr("heu.text.ampliacao_inicial_46546"),()->cfg.zoom.factor,v->cfg.zoom.factor=v,cfg.zoom.minFactor,cfg.zoom.maxFactor);
                slider(0,3,tr("heu.text.minimo_20874"),()->cfg.zoom.minFactor,v->cfg.zoom.minFactor=v,1,Math.max(1.2,cfg.zoom.maxFactor-0.1));
                slider(0,4,tr("heu.text.maximo_f9f41"),()->cfg.zoom.maxFactor,v->cfg.zoom.maxFactor=v,Math.max(1.2,cfg.zoom.minFactor+0.1),128);
                slider(1,0,tr("heu.text.passo_relativo_0_25_25_0e048"),()->cfg.zoom.scrollStep,v->cfg.zoom.scrollStep=v,.05,1);
                slider(1,1,tr("heu.text.velocidade_mouse_893aa"),()->cfg.zoom.cameraSpeed,v->cfg.zoom.cameraSpeed=v,.1,3);
                slider(1,2,tr("heu.text.suavidade_mouse_8f707"),()->cfg.zoom.cameraSmoothing,v->cfg.zoom.cameraSmoothing=v,0,.95);
                addButton(rx,start+3*step,w,tr("heu.curve.editor"),b->minecraft.gui.setScreen(new ZoomCurveScreen(this)));
            }
            case CAMERAS -> {

                    toggle(0,5,tr("heu.orbit.lock"),()->cfg.orbitCamera.lockMovementHeading,v->cfg.orbitCamera.lockMovementHeading=v);
                    if(ModCompat.POLICY.fixed()){toggle(0,6,tr("heu.camera.thirdperson"),()->cfg.orbitCamera.thirdPersonDistanceEnabled,v->cfg.orbitCamera.thirdPersonDistanceEnabled=v);slider(0,7,tr("heu.text.distancia_fbf15"),()->cfg.orbitCamera.thirdPersonDistance,v->cfg.orbitCamera.thirdPersonDistance=v,2,100);}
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
            case CINEMA -> {

                    toggle(0,5,tr("heu.text.enquadrar_player_custom_d1e62"),()->cfg.cinematic.lookAtPlayer,v->cfg.cinematic.lookAtPlayer=v);
                    toggle(0,6,tr("heu.text.visao_estavel_c1f2e"),()->cfg.cinematic.stableView,v->cfg.cinematic.stableView=v);
                    toggle(0,7,tr("heu.cinema.adaptive"),()->cfg.cinematic.adaptiveView,v->cfg.cinematic.adaptiveView=v);
                    addButton(rx,start+5*step,w,tr("heu.camera.profiles"),b->minecraft.gui.setScreen(new CameraProfilesScreen(this)));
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
            case INSPECT -> {
                if (PlatformServices.get().isModLoaded("jade")) { delegated(0,0,"Jade"); break; }
                toggle(0,0,"Eye Inspect",()->cfg.inspector.enabled,v->cfg.inspector.enabled=v);
                toggle(0,1,tr("heu.text.blocos_2478d"),()->cfg.inspector.blocks,v->cfg.inspector.blocks=v);
                toggle(0,2,tr("heu.text.entidades_7c42e"),()->cfg.inspector.entities,v->cfg.inspector.entities=v);
                toggle(0,3,tr("heu.text.nome_do_mod_97de8"),()->cfg.inspector.showMod,v->cfg.inspector.showMod=v);
                toggle(0,4,tr("heu.text.saude_e_armadura_af04d"),()->cfg.inspector.showHealth,v->cfg.inspector.showHealth=v);
                toggle(1,0,tr("heu.text.crescimento_0e984"),()->cfg.inspector.showGrowth,v->cfg.inspector.showGrowth=v);
                toggle(1,1,"Redstone",()->cfg.inspector.showRedstone,v->cfg.inspector.showRedstone=v);
                toggle(1,2,tr("heu.text.ferramenta_3fd77"),()->cfg.inspector.showTool,v->cfg.inspector.showTool=v);
                addButton(rx,start+3*step,w,tr("heu.text.aparencia_02a54"),b->minecraft.gui.setScreen(new InspectorLayoutScreen(this)));
                addButton(rx,start+4*step,w,tr("heu.text.detalhes_eye_inspect_b6763"),b->minecraft.gui.setScreen(new InspectorDetailsScreen(this)));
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


                addButton(0,start+3*step,w*2+6,tr("heu.config.transfer"),b->minecraft.gui.setScreen(new ConfigTransferScreen(this)));
                addButton(0,start+4*step,w*2+6,tr("heu.text.recarregar_configuracoes_c3e7e"),b->{
                    FreeCameraFeature.setEnabled(minecraft,false);
                    OrbitCameraFeature.setEnabled(minecraft,false);
                    CinematicCameraFeature.setEnabled(minecraft,false);
                    ConfigManager.load();rebuildWidgets();
                });
            }
        }
        if(page==Page.HUD)addButton(lw,start+5*step,w,tr("heu.text.posicionar_indicadores_fd3c5"),b->minecraft.gui.setScreen(new HudLayoutScreen(this)));
        content=false;
        addButton(lw,footer,w,tr("heu.text.concluido_e6e4c"),b->onClose());
        if(maxRows>visibleRows){
            addButton(rx,footer,w/2-2,"▲",b->scroll(-1));
            addButton(rx+w/2,footer,w-w/2,"▼",b->scroll(1));
        }
    }
    private void navigate(int d) { Page[] pages=Page.values(); page=pages[Math.floorMod(page.ordinal()+d,pages.length)]; scrollRow=0; rebuildWidgets(); }
    private static String pageName(Page p) {return switch(p){
        case VISION -> tr("heu.text.visao_geral_ff92e"); case PETS -> "Pet Vision";case ZOOM -> "Zoom";
        case CAMERAS -> tr("heu.text.cameras_3f6f3");case CINEMA -> tr("heu.text.cinematografica_50475");case HUD -> tr("heu.text.indicadores_hud_bce1b");case KEYS -> tr("heu.text.atalhos_63118");case INSPECT -> "Eye Inspect";};}
    private static String visibility(EyeConfig.Visibility v){return switch(v){case ALWAYS->tr("heu.text.sempre_2c0d2");case OCCLUDED_ONLY->tr("heu.text.obstaculos_bff2a");case VISIBLE_ONLY->tr("heu.text.visivel_4d56e");};}
    private static EyeConfig.Activation other(EyeConfig.Activation a){return a==EyeConfig.Activation.HOLD?EyeConfig.Activation.TOGGLE:EyeConfig.Activation.HOLD;}
    private static String act(EyeConfig.Activation a){return a==EyeConfig.Activation.HOLD?tr("heu.text.segurar_9edff"):tr("heu.text.alternar_ef594");}
    private boolean visible(int y){return !content||(y>=contentTop&&y+20<=footer);}
    private void scroll(int amount){int next=Math.clamp(scrollRow+amount,0,Math.max(0,maxRows-visibleRows));if(next!=scrollRow){scrollRow=next;rebuildWidgets();}}
    @Override public boolean mouseScrolled(double mx,double my,double sx,double sy){if(sy!=0&&mx>=panelLeft&&mx<=panelRight){scroll(sy>0?-1:1);return true;}return super.mouseScrolled(mx,my,sx,sy);}
    private int x(int col){return col==0?lw:rx;}
    private void delegated(int col,int row,String provider) {
        if(!visible(start+row*step))return;
        Button status=Button.builder(ModCompat.delegated(provider),b->{}).bounds(x(col),start+row*step,w,20).tooltip(Tooltip.create(ModCompat.delegated(provider))).build();
        status.active=false;addRenderableWidget(status);
    }
    private void toggle(int col,int row,String label,BooleanSupplier get,Consumer<Boolean> set){
        selectAt(x(col),start+row*step,w,()->label+": "+(get.getAsBoolean()?tr("heu.text.ligado_790fe"):tr("heu.text.desligado_9f2f9")),b->set.accept(!get.getAsBoolean()));
    }
    private void select(int col,int row,Supplier<String> label,Consumer<Button> handler){selectAt(x(col),start+row*step,w,label,handler);}
    private void slider(int col,int row,String label,DoubleSupplier get,DoubleConsumer set,double min,double max){
        if(!visible(start+row*step))return;
        var widget=new EyeSlider(x(col),start+row*step,w,label,get,set,min,max);widget.setTooltip(tip(label));addRenderableWidget(widget);
    }
    private void selectAt(int xx,int yy,int ww,Supplier<String> label,Consumer<Button> handler){
        if(!visible(yy))return;
        addRenderableWidget(Button.builder(Component.literal(label.get()),b->{handler.accept(b);ConfigManager.save();b.setMessage(Component.literal(label.get()));})
                .bounds(xx,yy,ww,20).tooltip(tip(label.get())).build());
    }
    private void addButton(int x,int y,int ww,String text,Consumer<Button> action){
        if(!visible(y))return;
        // Zero x is an alias for the left column in HUD and keys pages.
        addRenderableWidget(Button.builder(Component.literal(text),b->action.accept(b))
                .bounds(x==0?lw:x,y,ww,20).tooltip(tip(text)).build());
    }
    private static Tooltip tip(String label){
        if(label.startsWith(tr("heu.text.visao_noturna_d6cf5")))return Tooltip.create(Component.translatable("heu.text.aumenta_a_visibilidade_no_escuro_sem_adicionar_efeitos_de_pocao_a7afe"));
        if(label.startsWith(tr("heu.text.fov_estendido_47953")))return Tooltip.create(Component.translatable("heu.text.altera_somente_a_projecao_nao_modifica_velocidade_nem_atributos_42688"));
        if(label.startsWith(tr("heu.text.aparecer_quando_2a36f")))return Tooltip.create(Component.translatable("heu.text.escolhe_se_o_contorno_aparece_sempre_atras_de_obstaculos_ou_com_o_animal_visivel_0a579"));
        if(label.startsWith(tr("heu.text.ignorar_vidro_de623")))return Tooltip.create(Component.translatable("heu.text.vidro_nao_conta_como_obstaculo_quando_o_modo_condicional_esta_ativo_84ead"));
        if(label.startsWith(tr("heu.text.apenas_pets_marcados_564fc")))return Tooltip.create(Component.translatable("heu.text.limita_o_contorno_aos_pets_escolhidos_pela_lista_de_uuids_44c83"));
        if(label.startsWith(tr("heu.text.zoom_segurar_alternar_bd348")))return Tooltip.create(Component.translatable("heu.text.selecione_o_modo_de_funcionamento_c7b5c"));
        if(label.startsWith(tr("heu.text.ampliacao_inicial_46546")))return Tooltip.create(Component.translatable("heu.text.ampliacao_inicial_respeita_os_limites_minimo_e_maximo_6ef23"));
        if(label.startsWith(tr("heu.text.ampliacao_minima_e342a")))return Tooltip.create(Component.translatable("heu.text.limite_inferior_da_ampliacao_45bdf"));
        if(label.startsWith(tr("heu.text.ampliacao_maxima_5de64")))return Tooltip.create(Component.translatable("heu.text.limite_superior_da_ampliacao_43df5"));
        if(label.startsWith(tr("heu.text.lembrar_ampliacao_do_scroll_37a17")))return Tooltip.create(Component.translatable("heu.text.mantem_o_ultimo_nivel_ao_iniciar_outro_zoom_1069f"));
        if(label.startsWith(tr("heu.text.zoom_na_mao_c8ddd")))return Tooltip.create(Component.translatable("heu.text.aplica_a_ampliacao_tambem_a_mao_e_ao_item_segurado_5c1cd"));
        if(label.startsWith(tr("heu.text.sem_balanco_durante_zoom_08e5b")))return Tooltip.create(Component.translatable("heu.text.estabiliza_a_imagem_ao_caminhar_19a3a"));
        if(label.startsWith(tr("heu.text.transicao_do_scroll_s_5c0c0")))return Tooltip.create(Component.translatable("heu.text.duracao_de_cada_ajuste_de_ampliacao_6c0d3"));
        if(label.startsWith(tr("heu.text.camera_fixa_c_c345a")))return Tooltip.create(Component.translatable("heu.text.congela_a_posicao_da_camera_no_mundo_8a4b8"));
        if(label.startsWith(tr("heu.text.fixa_ativacao_ccce2")))return Tooltip.create(Component.translatable("heu.text.selecione_o_modo_de_funcionamento_c7b5c"));
        if(label.startsWith(tr("heu.text.camera_livre_b_23b7a")))return Tooltip.create(Component.translatable("heu.text.gira_a_camera_independentemente_do_jogador_em_terceira_pessoa_e03cc"));
        if(label.startsWith(tr("heu.text.livre_ativacao_64b27")))return Tooltip.create(Component.translatable("heu.text.selecione_o_modo_de_funcionamento_c7b5c"));
        if(label.startsWith(tr("heu.orbit.face_wasd")))return Tooltip.create(Component.translatable("heu.orbit.face_wasd.tip"));
        if(label.startsWith(tr("heu.orbit.lock")))return Tooltip.create(Component.translatable("heu.orbit.lock.tip"));
        if(label.startsWith(tr("heu.text.camera_cinematografica_g_1323a")))return Tooltip.create(Component.translatable("heu.text.ativar_ou_desativar_a_camera_neste_mundo_2353c"));
        if(label.startsWith(tr("heu.text.ativacao_g_e1055")))return Tooltip.create(Component.translatable("heu.text.selecione_o_modo_de_funcionamento_c7b5c"));
        if(label.startsWith(tr("heu.text.posicao_da_camera_e8909")))return Tooltip.create(Component.translatable("heu.text.selecione_o_modo_de_funcionamento_c7b5c"));
        if(label.startsWith(tr("heu.text.enquadrar_jogador_custom_a1375")))return Tooltip.create(Component.translatable("heu.text.orienta_a_camera_personalizada_para_o_jogador_antes_dos_offsets_f80d5"));
        if(label.startsWith(tr("heu.cinema.adaptive")))return Tooltip.create(Component.translatable("heu.cinema.adaptive.tip"));
        if(label.startsWith(tr("heu.text.visao_estavel_c1f2e")))return Tooltip.create(Component.translatable("heu.text.remove_balanco_da_caminhada_e_tremor_por_dano_56206"));
        if(label.startsWith(tr("heu.text.indicadores_de_funcoes_ativas_d9142")))return Tooltip.create(Component.translatable("heu.text.mostra_apenas_os_indicadores_das_funcoes_atualmente_ativas_9dae8"));
        if(label.startsWith(tr("heu.text.estilo_dos_indicadores_01648")))return Tooltip.create(Component.translatable("heu.text.icones_personalizados_ou_bolinhas_sem_asset_usa_bolinha_e895f"));
        if(label.startsWith(tr("heu.text.tamanho_dos_indicadores_d5d94")))return Tooltip.create(Component.translatable("heu.text.diametro_ou_tamanho_do_sprite_em_pixels_da_interface_60e52"));
        if(label.startsWith(tr("heu.text.cores_dos_indicadores_b1360")))return Tooltip.create(Component.translatable("heu.text.cor_unica_ou_uma_cor_por_funcao_personalize_na_pagina_de_cores_aeb9f"));
        if(label.startsWith(tr("heu.text.colorir_icones_02020")))return Tooltip.create(Component.translatable("heu.text.aplica_as_cores_configuradas_aos_sprites_em_vez_das_cores_originais_5a8ef"));
        if(label.startsWith(tr("heu.text.fundo_discreto_f3f2f")))return Tooltip.create(Component.translatable("heu.text.adiciona_um_fundo_escuro_atras_dos_indicadores_c19be"));
        if(label.startsWith(tr("heu.text.previa_da_comida_8da33")))return Tooltip.create(Component.translatable("heu.text.mostra_quanto_a_comida_na_mao_restaurara_na_barra_de_fome_03968"));
        if(label.startsWith(tr("heu.text.saturacao_atual_9fa91")))return Tooltip.create(Component.translatable("heu.text.marcas_douradas_na_barra_de_fome_depende_dos_valores_conhecidos_pelo_cliente_e6708"));
        if(label.startsWith(tr("heu.text.animar_previa_3b254")))return Tooltip.create(Component.translatable("heu.text.pisca_suavemente_a_fome_e_a_saturacao_que_seriam_recuperadas_96563"));
        if(label.startsWith(tr("heu.camera.thirdperson")))return Tooltip.create(Component.translatable("heu.camera.distance_modifier"));
        if(label.startsWith(tr("heu.text.distancia_fbf15")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_distancia_141dd"));
        if(label.startsWith(tr("heu.text.ativar_eye_inspect_2f7a9")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_ativar_eye_inspect_cf62d"));
        if(label.startsWith(tr("heu.text.blocos_2478d")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_blocos_a13fe"));
        if(label.startsWith(tr("heu.text.entidades_7c42e")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_entidades_724b0"));
        if(label.startsWith(tr("heu.text.nome_do_mod_97de8")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_nome_do_mod_051bc"));
        if(label.startsWith(tr("heu.text.saude_e_armadura_af04d")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_saude_e_armadura_3cf9a"));
        if(label.startsWith(tr("heu.text.crescimento_0e984")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_crescimento_a80cd"));
        if(label.startsWith(tr("heu.text.ferramenta_3fd77")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_ferramenta_628bd"));
        if(label.startsWith(tr("heu.text.icone_do_alvo_d7d22")))return Tooltip.create(Component.translatable("heu.text.eye_inspect_icone_do_alvo_d654e"));
        if(label.startsWith(tr("heu.text.lembrar_scroll_eaf23")))return Tooltip.create(Component.translatable("heu.text.mantem_o_ultimo_nivel_ao_iniciar_outro_zoom_1069f"));
        if(label.startsWith(tr("heu.text.sem_balanco_no_zoom_0caab")))return Tooltip.create(Component.translatable("heu.text.estabiliza_a_imagem_ao_caminhar_19a3a"));
        if(label.startsWith(tr("heu.text.transicao_scroll_s_70d97")))return Tooltip.create(Component.translatable("heu.text.duracao_de_cada_ajuste_de_ampliacao_6c0d3"));
        if(label.startsWith(tr("heu.text.camera_fixa_80c60")))return Tooltip.create(Component.translatable("heu.text.congela_a_posicao_da_camera_no_mundo_8a4b8"));
        if(label.startsWith(tr("heu.text.camera_cinematografica_c25a8")))return Tooltip.create(Component.translatable("heu.text.ativar_ou_desativar_a_camera_neste_mundo_2353c"));
        if(label.startsWith(tr("heu.text.minimo_20874")))return Tooltip.create(Component.translatable("heu.text.limite_inferior_da_ampliacao_45bdf"));
        if(label.startsWith(tr("heu.text.maximo_f9f41")))return Tooltip.create(Component.translatable("heu.text.limite_superior_da_ampliacao_43df5"));
        if(label.startsWith(tr("heu.text.indicadores_ativos_61b38")))return Tooltip.create(Component.translatable("heu.text.mostra_apenas_os_indicadores_das_funcoes_atualmente_ativas_9dae8"));
        if(label.startsWith(tr("heu.text.estilo_0f267")))return Tooltip.create(Component.translatable("heu.text.icones_personalizados_ou_bolinhas_sem_asset_usa_bolinha_e895f"));
        if(label.startsWith(tr("heu.text.tamanho_px_47583")))return Tooltip.create(Component.translatable("heu.text.diametro_ou_tamanho_do_sprite_em_pixels_da_interface_60e52"));
        if(label.startsWith(tr("heu.text.previa_pulsante_e2d48")))return Tooltip.create(Component.translatable("heu.text.pisca_suavemente_a_fome_e_a_saturacao_que_seriam_recuperadas_96563"));
        if(label.startsWith(tr("heu.text.velocidade_mouse_893aa")))return Tooltip.create(Component.translatable("heu.tip.mouse"));
        if(label.startsWith(tr("heu.text.suavidade_mouse_8f707")))return Tooltip.create(Component.translatable("heu.tip.smoothing"));
        if(label.startsWith(tr("heu.text.passo_relativo_0_25_25_0e048")))return Tooltip.create(Component.translatable("heu.tip.scroll"));
        if(label.startsWith(tr("heu.curve.editor")))return Tooltip.create(Component.translatable("heu.tip.timeline"));
        if(label.startsWith(tr("heu.text.concluido_e6e4c")))return Tooltip.create(Component.translatable("heu.tip.done"));
        if(label.startsWith(tr("heu.text.aparencia_02a54")))return Tooltip.create(Component.translatable("heu.tip.appearance"));
        if(label.startsWith(tr("heu.text.detalhes_eye_inspect_b6763")))return Tooltip.create(Component.translatable("heu.tip.details"));
        return Tooltip.create(Component.translatable("heu.tip.option",label));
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
