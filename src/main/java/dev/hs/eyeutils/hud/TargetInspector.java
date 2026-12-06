package dev.hs.eyeutils.hud;

import dev.hs.eyeutils.platform.PlatformServices;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.inspect.InspectClient;
import dev.hs.eyeutils.inspect.InspectMath;
import dev.hs.eyeutils.inspect.MachineReading;
import dev.hs.eyeutils.inspect.LocalInspectProviders;
import dev.hs.eyeutils.inspect.ResourceInspection;
import dev.hs.eyeutils.mixin.MiningProgressAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Read-only target HUD. Server-only machine details are consumed through InspectClient. */
public final class TargetInspector {
    private TargetInspector() {}
    private static boolean jadePresent(){return PlatformServices.get().isModLoaded("jade");}
    private static final System.Logger LOGGER=System.getLogger(TargetInspector.class.getName());
    private static long lastFailureLog;
    private static ItemStack lastItem=ItemStack.EMPTY;
    private static Object itemWorld;
    private static long lastItemTime;
    private static boolean queryingItem;
    private static List<MachineReading> lastItemLines=List.of();
    private static final int PURPLE=0xFF6300C2, SOURCE=0xFFD1ABFF;
    public record Line(String text,int color,float fraction,ItemStack icon) {
        public Line(String text,int color){this(text,color,-1,ItemStack.EMPTY);}
        public Line(MachineReading reading){this(readingText(reading),reading.color(),reading.fraction(),ItemStack.EMPTY);}
        int height(){return !icon.isEmpty()?18:fraction>=0?15:11;}
    }
    public record Panel(String title,ItemStack icon,List<Line> lines,String mod,float hp,float maxHp,float absorption,int armor,float mining) {}
    private static List<MachineReading> itemDetails(ItemStack stack){
        if(queryingItem)return List.of();
        var mc=Minecraft.getInstance(); long now=System.nanoTime();
        if(itemWorld!=mc.level||now-lastItemTime>250_000_000L||!ItemStack.matches(lastItem,stack)){
            itemWorld=mc.level;lastItem=stack.copy();lastItemTime=now;
            queryingItem=true;
            try{lastItemLines=ResourceInspection.item(stack);}
            finally{queryingItem=false;}
        }
        return lastItemLines;
    }
    public static void draw(GuiGraphicsExtractor g){
        var mc=Minecraft.getInstance();var cfg=ConfigManager.get();var c=cfg.inspector;
        if(!c.enabled||jadePresent()||mc.player==null||mc.level==null||mc.gui.hud.isHidden()||mc.gui.screen()!=null)return;
        if((dev.hs.eyeutils.compat.ModCompat.POLICY.fixed()&&cfg.freeCamera.enabled)||cfg.orbitCamera.enabled||cfg.cinematic.enabled)return;
        Panel panel;
        try { panel=read(mc,c); } catch (RuntimeException | LinkageError failure) {
            long now=System.nanoTime();
            if(lastFailureLog==0||now-lastFailureLog>10_000_000_000L){lastFailureLog=now;LOGGER.log(System.Logger.Level.WARNING,"Eye Inspect: falha ao ler alvo",failure);}
            return;
        }
        if(panel==null)return;
        var inventory=dev.hs.eyeutils.inspect.ContainerReading.NONE;
        if(c.showContainers&&(!c.containersOnShift||mc.options.keyShift.isDown())){
            if(mc.hitResult instanceof BlockHitResult b)inventory=InspectClient.inventory(mc,b.getBlockPos());
            else if(mc.hitResult instanceof EntityHitResult e)inventory=InspectClient.inventory(mc,e.getEntity());
        }
        int columns=Math.min(9,Math.max(1,(g.guiWidth()-12)/18));
        int gridHeight=inventory.size()>0?14+18*((inventory.size()+columns-1)/columns):0;
        panel=trim(panel,Math.max(34,g.guiHeight()-gridHeight));
        g.nextStratum();
        if(gridHeight>0&&gridHeight+panelHeight(panel)<=g.guiHeight())renderInventory(g,panel,c,inventory,columns,gridHeight);
        else render(g,panel,c);
    }
    private static Panel read(Minecraft mc,EyeConfig.Inspector c){
        HitResult hit=mc.hitResult;
        if(c.blocks&&c.showWorldFluids&&(hit==null||hit.getType()==HitResult.Type.MISS||hit.getType()==HitResult.Type.BLOCK)){
            var eye=mc.player.getEyePosition();
            var fluidHit=mc.level.clip(new net.minecraft.world.level.ClipContext(eye,eye.add(mc.player.getViewVector(1).scale(mc.player.blockInteractionRange())),net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.ANY,mc.player));
            if(fluidHit.getType()==HitResult.Type.BLOCK&&(hit==null||hit.getType()==HitResult.Type.MISS||eye.distanceToSqr(fluidHit.getLocation())+0.00001<eye.distanceToSqr(hit.getLocation()))){
                var fluid=mc.level.getFluidState(fluidHit.getBlockPos());
                if(!fluid.isEmpty()){
                    var fluidId=BuiltInRegistries.FLUID.getKey(fluid.getType());
                    var block=mc.level.getBlockState(fluidHit.getBlockPos()).getBlock();
                    // Only actual free fluids; do not replace the name of a waterlogged solid block.
                    if(block instanceof net.minecraft.world.level.block.LiquidBlock){
                        var name=block.getName().getString();
                        ItemStack bucket=fluid.getType().getBucket()==Items.AIR?ItemStack.EMPTY:new ItemStack(fluid.getType().getBucket());
                        return new Panel(name,bucket,List.of(new Line(fluid.isSource()?tr("heu.text.fonte_a24eb"):tr("heu.text.fluindo_63bcb"),0xFF72C6FF)),c.showMod?modName(fluidId):"",-1,0,0,0,-1);
                    }
                }
            }
        }
        if(hit==null||hit.getType()==HitResult.Type.MISS)return null;
        boolean detailed=!c.detailsOnShift||mc.options.keyShift.isDown();
        List<Line> lines=new ArrayList<>();String title;Identifier id;ItemStack icon=ItemStack.EMPTY;
        float hp=-1,maxHp=0,absorption=0,mining=-1;int armor=0;
        if(hit instanceof BlockHitResult b&&c.blocks){
            var pos=b.getBlockPos();var state=mc.level.getBlockState(pos);if(state.isAir())return null;
            var block=state.getBlock();title=block.getName().getString();id=BuiltInRegistries.BLOCK.getKey(block);
            if(c.showIcon&&block.asItem()!=Items.AIR)icon=new ItemStack(block.asItem());
            LocalInspectProviders.block(mc,pos,state,c,detailed,lines);
            if(c.showMiningProgress&&mc.gameMode!=null&&mc.gameMode.isDestroying()&&(Object)mc.gameMode instanceof MiningProgressAccessor access
                &&pos.equals(access.heu$destroyBlockPos())){
                float base=access.heu$destroyProgress();
                float step=state.getDestroyProgress(mc.player,mc.level,pos);
                float part=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
                mining=InspectMath.mining(base,step,part);
            }
            if(c.showMachineData)for(MachineReading reading:InspectClient.details(mc,pos)){
                if(reading.kind()==MachineReading.Kind.ITEM){if(detailed)lines.add(itemLine(reading));}
                else lines.add(new Line(reading));
            }
        }else if(hit instanceof EntityHitResult e&&c.entities){
            var entity=e.getEntity();if(entity.isRemoved()||entity.isInvisible())return null;
            title=entity.getName().getString();id=BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            if(entity instanceof ItemEntity item){
                title=item.getItem().getHoverName().getString();id=BuiltInRegistries.ITEM.getKey(item.getItem().getItem());
                if(c.showIcon)icon=item.getItem();lines.add(new Line(tr("heu.text.quantidade_f07c5")+item.getItem().getCount(),0xFFDDDDDD));
                if(c.showItemResources)for(MachineReading reading:itemDetails(item.getItem()))lines.add(new Line(reading));
            }
            if(c.showIcon&&icon.isEmpty()&&!(entity instanceof net.minecraft.world.entity.player.Player)){
                try { ItemStack picked=entity.getPickResult();if(picked!=null&&!picked.isEmpty())icon=picked; } catch (RuntimeException | LinkageError ignored) { }
            }
            try { LocalInspectProviders.entity(mc,entity,c,detailed,lines); } catch (RuntimeException | LinkageError ignored) { }
            if(c.showHealth&&entity instanceof LivingEntity living){
                float max=living.getMaxHealth(),health=living.getHealth();
                if(Float.isFinite(max)&&Float.isFinite(health)&&max>0){maxHp=max;hp=Math.clamp(health,0f,max);}
                // Absorption may not be synchronized for remote entities; never infer it.
                if(entity==mc.player&&Float.isFinite(living.getAbsorptionAmount()))absorption=Math.max(0,living.getAbsorptionAmount());
                armor=Math.max(0,living.getArmorValue());
            }
        }else return null;
        if(c.showDistance)lines.add(new Line(tr("heu.text.distancia_1f_m_02b06",String.format(Locale.ROOT,"%.1f",mc.player.getEyePosition().distanceTo(hit.getLocation()))),0xFFCCCCCC));
        boolean itemTarget=hit instanceof EntityHitResult er && er.getEntity() instanceof ItemEntity;
        String mod=c.showMod&&(!itemTarget||c.showItemMod)?modName(id):"";
        if(c.detailsOnShift&&!detailed&&((hit instanceof BlockHitResult&&c.showBlockStates)||(hit instanceof EntityHitResult&&c.showEntityDetails)))lines.add(new Line(tr("heu.text.agache_para_mais_detalhes_f0e8d"),0xFFAAAAAA));
        return new Panel(title,icon,List.copyOf(lines),mod,hp,maxHp,absorption,armor,mining);
    }
    private static Line itemLine(MachineReading r){
        Identifier id=Identifier.tryParse(r.value());
        var item=id==null?Items.AIR:BuiltInRegistries.ITEM.getValue(id);
        if(item==null||item==Items.AIR)return new Line(readingLabel(r)+": "+r.value()+" ×"+r.amount(),r.color());
        var stack=new ItemStack(item);
        return new Line(readingLabel(r)+": "+stack.getHoverName().getString()+" ×"+r.amount(),r.color(),-1,stack);
    }
    private static String readingText(MachineReading r){return readingLabel(r)+": "+(r.value().startsWith("heu.inspect.create.")?tr(r.value()):r.value());}
    private static String readingLabel(MachineReading r){
        if(r.kind()==MachineReading.Kind.FLUID&&!r.label().equals("fluid.empty")){
            var id=Identifier.tryParse(r.label());
            if(id!=null){
                var path=id.getPath().replace('/','.');
                for(String prefix:List.of("fluid.","block.")){
                    var key=prefix+id.getNamespace()+"."+path;
                    String translated=tr(key);
                    if(!key.equals(translated))return translated;
                }
            }
        }
        return switch(r.label()){
            case "process.smelting", "Fundição" -> tr("heu.text.fundicao_46c90");
            case "slot.input", "Entrada" -> tr("heu.text.entrada_3e2b8");
            case "slot.fuel", "Combustível" -> tr("heu.text.combustivel_e118f");
            case "slot.output", "Saída" -> tr("heu.text.saida_df095");
            case "fluid.empty", "Vazio" -> tr("heu.text.vazio_bc0fb");
            case "resource.energy", "Energia" -> tr("heu.text.energia_60dd7");
            default -> r.label().startsWith("heu.inspect.create.")?tr(r.label()):r.label();
        };
    }
    private static String modName(Identifier id){String ns=id.getNamespace();return ns.equals("minecraft")?"Minecraft":PlatformServices.get().modName(ns);}
    private static Panel trim(Panel p,int height){
        var rows=new ArrayList<>(p.lines()); boolean removed=false;
        while(!rows.isEmpty()&&(rows.size()>10||panelHeight(new Panel(p.title(),p.icon(),rows,p.mod(),p.hp(),p.maxHp(),p.absorption(),p.armor(),p.mining()))>height-8)) {rows.removeLast();removed=true;}
        if(removed&&!rows.isEmpty())rows.set(rows.size()-1,new Line("…",0xFFAAAAAA));
        return new Panel(p.title(),p.icon(),List.copyOf(rows),p.mod(),p.hp(),p.maxHp(),p.absorption(),p.armor(),p.mining());
    }
    public static Panel preview(){return new Panel(net.minecraft.world.level.block.Blocks.STONE.getName().getString(),new ItemStack(net.minecraft.world.level.block.Blocks.STONE.asItem()),List.of(new Line(tr("heu.text.ferramenta_adequada_9e734"),0xFF94E6AC)),"Minecraft",-1,0,0,0,.58f);}
    private static String healthText(Panel p){return String.format(Locale.ROOT,"%.1f / %.1f",p.hp(),p.maxHp());}
    private static int hearts(Panel p){return Math.min(11,InspectMath.iconSlots(p.maxHp())+InspectMath.iconSlots(p.absorption()));}
    private static int armorIcons(Panel p){return InspectMath.iconSlots(p.armor());}
    private static boolean compactHealth(Panel p,int available){return hearts(p)>10||hearts(p)*8+1>available;}
    private static boolean compactArmor(Panel p,int available){return armorIcons(p)>10||armorIcons(p)*8+1>available;}
    private static int iconOffset(Panel p,EyeConfig.Inspector c){return c.showIcon&&!p.icon().isEmpty()?22:0;}
    public static int panelWidth(GuiGraphicsExtractor g,Panel p,EyeConfig.Inspector c){
        var font=Minecraft.getInstance().font;int w=font.width(p.title());
        for(Line l:p.lines())w=Math.max(w,font.width(l.text())+(l.icon().isEmpty()?0:20));
        if(!p.mod().isEmpty())w=Math.max(w,font.width(p.mod()));
        if(p.hp()>=0)w=Math.max(w,hearts(p)>10?12+font.width(healthText(p)):hearts(p)*8+1);
        if(p.armor()>0)w=Math.max(w,armorIcons(p)>10?12+font.width(Integer.toString(p.armor())):armorIcons(p)*8+1);
        return Math.min(Math.max(1,g.guiWidth()-8),Math.max(84,(int)Math.round((w+12+iconOffset(p,c))*c.widthFactor)));
    }
    public static int panelHeight(Panel p){return Math.max(26,17+p.lines().stream().mapToInt(Line::height).sum()+(p.hp()>=0?11:0)+(p.armor()>0?11:0)+(!p.mod().isEmpty()?11:0));}
    public static void render(GuiGraphicsExtractor g,Panel p,EyeConfig.Inspector c){render(g,p,c,0);}
    private static void render(GuiGraphicsExtractor g,Panel p,EyeConfig.Inspector c,int reserved){
        var font=Minecraft.getInstance().font;int w=panelWidth(g,p,c),h=panelHeight(p);
        int x=Math.clamp((int)Math.round((g.guiWidth()-w)*c.x),0,Math.max(0,g.guiWidth()-w));
        int y=Math.clamp((int)Math.round((g.guiHeight()-h-reserved)*c.y),0,Math.max(0,g.guiHeight()-h-reserved));
        int alpha=InspectMath.alpha(c.opacity);
        g.fill(x,y,x+w,y+h,(alpha<<24)|rgb(c.backgroundColor));
        int border=(Math.min(255,alpha+35)<<24)|rgb(c.accentColor);
        g.fill(x,y,x+w,y+1,border);g.fill(x,y+h-1,x+w,y+h,border);
        g.fill(x,y+1,x+1,y+h-1,border);g.fill(x+w-1,y+1,x+w,y+h-1,border);
        int offset=iconOffset(p,c),textX=x+6+offset,avail=Math.max(1,w-(textX-x)-5);
        if(offset>0)g.fakeItem(p.icon(),x+5,y+5);
        g.text(font,fit(p.title(),font,avail),textX,y+4,0xFF000000|rgb(c.titleColor),true);
        int lineY=y+15;
        if(p.hp()>=0){drawHealth(g,p,textX,lineY,avail);lineY+=11;}
        if(p.armor()>0){drawArmor(g,p,textX,lineY,avail);lineY+=11;}
        for(Line line:p.lines()){
            int start=textX,remaining=avail;
            if(!line.icon().isEmpty()&&avail>=22){g.fakeItem(line.icon(),textX,lineY);start+=19;remaining-=19;}
            g.text(font,fit(line.text(),font,remaining),start,lineY+(line.icon().isEmpty()?0:4),line.color(),true);
            if(line.fraction()>=0&&avail>=5){int bar=Math.max(0,Math.min(avail,Math.round(avail*line.fraction())));g.fill(textX,lineY+10,textX+avail,lineY+13,0x503E354B);if(bar>0)g.fill(textX,lineY+10,textX+bar,lineY+13,line.color());}
            lineY+=line.height();
        }
        if(!p.mod().isEmpty())g.text(font,Component.literal(fit(p.mod(),font,avail)).withStyle(net.minecraft.ChatFormatting.ITALIC),textX,lineY,0xFF000000|rgb(c.accentColor),true);
        if(p.mining()>=0&&w>2){
            int barW=w-2,fill=Math.round(barW*p.mining());
            g.fill(x+1,y+h-3,x+w-1,y+h-1,0x80432C5C);
            if(fill>0)g.fill(x+1,y+h-3,x+1+fill,y+h-1,0xFF000000|rgb(c.accentColor));
        }
    }
    private static void renderInventory(GuiGraphicsExtractor g,Panel p,EyeConfig.Inspector c,dev.hs.eyeutils.inspect.ContainerReading inventory,int columns,int gridHeight){
        render(g,p,c,gridHeight);
        int w=Math.max(panelWidth(g,p,c),columns*18+8),h=panelHeight(p);w=Math.min(g.guiWidth(),w);
        int x=Math.clamp((int)Math.round((g.guiWidth()-w)*c.x),0,Math.max(0,g.guiWidth()-w));
        int y=Math.clamp((int)Math.round((g.guiHeight()-h-gridHeight)*c.y),0,Math.max(0,g.guiHeight()-h-gridHeight))+h;
        g.fill(x,y,x+w,y+gridHeight,(InspectMath.alpha(c.opacity)<<24)|rgb(c.backgroundColor));
        var font=Minecraft.getInstance().font;g.text(font,fit(tr("heu.container.slots",inventory.slots().size(),inventory.size()),font,w-8),x+4,y+2,0xFFFFFFFF,true);
        for(int i=0;i<inventory.size();i++){int sx=x+4+(i%columns)*18,sy=y+12+(i/columns)*18;g.fill(sx,sy,sx+17,sy+17,0xAA51475D);}
        for(var slot:inventory.slots()){var id=Identifier.tryParse(slot.item());var item=id==null?Items.AIR:BuiltInRegistries.ITEM.getValue(id);if(item==null||item==Items.AIR)continue;int sx=x+4+(slot.index()%columns)*18,sy=y+12+(slot.index()/columns)*18;g.fakeItem(new ItemStack(item),sx,sy);if(slot.count()>1){String n=Integer.toString(slot.count());g.text(font,n,sx+17-font.width(n),sy+8,0xFFFFFFFF,true);}}
    }
    private static void sprite(GuiGraphicsExtractor g,String path,int x,int y){g.blitSprite(RenderPipelines.GUI_TEXTURED,Identifier.withDefaultNamespace(path),x,y,9,9,0xFFFFFFFF);}
    private static void drawHealth(GuiGraphicsExtractor g,Panel p,int x,int y,int avail){
        var font=Minecraft.getInstance().font;
        if(compactHealth(p,avail)){
            sprite(g,"hud/heart/full",x,y);
            String value=healthText(p)+(p.absorption()>0?" +"+String.format(Locale.ROOT,"%.1f",p.absorption()):"");
            g.text(font,fit(value,font,Math.max(1,avail-11)),x+11,y,0xFFFFA0A7,true);return;
        }
        int normal=(int)Math.ceil(p.maxHp()/2.0),gold=(int)Math.ceil(p.absorption()/2.0);
        for(int i=0;i<normal;i++){
            int px=x+i*8;sprite(g,"hud/heart/container",px,y);
            int amount=InspectMath.iconFill(p.hp(),i);if(amount>0)sprite(g,amount==2?"hud/heart/full":"hud/heart/half",px,y);
        }
        for(int i=0;i<gold;i++){
            int px=x+(normal+i)*8;sprite(g,"hud/heart/container",px,y);
            sprite(g,InspectMath.iconFill(p.absorption(),i)==2?"hud/heart/absorbing_full":"hud/heart/absorbing_half",px,y);
        }
    }
    private static void drawArmor(GuiGraphicsExtractor g,Panel p,int x,int y,int avail){
        if(compactArmor(p,avail)){
            sprite(g,"hud/armor_full",x,y);var font=Minecraft.getInstance().font;
            g.text(font,fit(Integer.toString(p.armor()),font,Math.max(1,avail-11)),x+11,y,0xFFCFDFFF,true);return;
        }
        for(int i=0;i<armorIcons(p);i++)sprite(g,InspectMath.iconFill(p.armor(),i)==2?"hud/armor_full":"hud/armor_half",x+i*8,y);
    }
    private static int rgb(String color){return Integer.parseInt(color.substring(1),16);}
    private static String fit(String text,net.minecraft.client.gui.Font font,int width){if(font.width(text)<=width)return text;int end=text.length();while(end>0&&font.width(text.substring(0,end)+"…")>width)end=text.offsetByCodePoints(end,-1);return text.substring(0,end)+"…";}
}
