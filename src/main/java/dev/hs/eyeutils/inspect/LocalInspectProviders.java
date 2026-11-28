package dev.hs.eyeutils.inspect;

import static dev.hs.eyeutils.i18n.Lang.tr;
import dev.hs.eyeutils.config.EyeConfig;
import dev.hs.eyeutils.hud.TargetInspector.Line;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** Independent local readers. Values come from the current client snapshot, never arbitrary NBT. */
public final class LocalInspectProviders {
    private LocalInspectProviders() {}
    private static final int INFO=0xFFDDDDDD, GOOD=0xFF94E6AC, BAD=0xFFFF9292;
    private record BlockContext(Minecraft mc, BlockPos pos, BlockState state, EyeConfig.Inspector cfg, boolean detailed) {}
    @FunctionalInterface private interface BlockReader { void read(BlockContext c,List<Line> out); }
    private static final System.Logger LOGGER = System.getLogger(LocalInspectProviders.class.getName());
    private static final java.util.Set<BlockReader> REPORTED_FAILURES = new java.util.HashSet<>();
    private static final List<BlockReader> BLOCK_READERS=List.of(LocalInspectProviders::tool, LocalInspectProviders::growth, LocalInspectProviders::redstone, LocalInspectProviders::states);
    public static void block(Minecraft mc,BlockPos pos,BlockState state,EyeConfig.Inspector cfg,boolean detailed,List<Line> out){
        var context=new BlockContext(mc,pos,state,cfg,detailed);
        for (var reader : BLOCK_READERS) {
            // A third-party block may throw from a property or tool hook. Keep the other providers usable.
            var lines = new java.util.ArrayList<Line>();
            try {
                reader.read(context,lines);
                out.addAll(lines);
            } catch (RuntimeException | LinkageError failure) {
                if (REPORTED_FAILURES.add(reader)) LOGGER.log(System.Logger.Level.WARNING,
                        "Eye Inspect block provider failed; continuing with other providers", failure);
            }
        }
    }
    private static void tool(BlockContext c,List<Line> out){
        if(!c.cfg.showTool)return;
        var s=c.state; var held=c.mc.player.getMainHandItem();
        boolean toolTagged=s.is(BlockTags.MINEABLE_WITH_PICKAXE)||s.is(BlockTags.MINEABLE_WITH_AXE)||s.is(BlockTags.MINEABLE_WITH_SHOVEL)||s.is(BlockTags.MINEABLE_WITH_HOE);
        if(!s.requiresCorrectToolForDrops()&&!toolTagged)return;
        boolean harvest=!s.requiresCorrectToolForDrops()||held.isCorrectToolForDrops(s);
        boolean suitable=harvest && (s.requiresCorrectToolForDrops() || held.getDestroySpeed(s)>1);
        out.add(new Line(suitable?tr("heu.text.ferramenta_adequada_9e734"):tr("heu.text.ferramenta_inadequada_1d55e"),suitable?GOOD:BAD));
    }
    private static void growth(BlockContext c,List<Line> out){
        if(!c.cfg.showGrowth)return;
        var block=c.state.getBlock();
        if(block instanceof CropBlock crop && crop.getMaxAge()>0){growthLine(out,crop.getAge(c.state),crop.getMaxAge());return;}
        if(!(block instanceof NetherWartBlock||block instanceof BonemealableBlock))return;
        for(var property:c.state.getProperties())if(property.getName().equals("age") && c.state.getValue(property) instanceof Integer age){
            int max=property.getPossibleValues().stream().filter(Integer.class::isInstance).mapToInt(v->(Integer)v).max().orElse(0);
            if(max>0)growthLine(out,age,max);return;
        }
    }
    private static void growthLine(List<Line> out,int age,int max){
        float f=Math.max(0,Math.min(1,(float)age/max));out.add(new Line(f>=1?tr("heu.text.crescimento_maduro_ff315"):tr("heu.text.crescimento_52004")+Math.round(f*100)+"%",GOOD,f,ItemStack.EMPTY));
    }
    private static void redstone(BlockContext c,List<Line> out){
        if(!c.cfg.showRedstone)return;
        for(var property:c.state.getProperties()){
            String name=property.getName();Object value=c.state.getValue(property);
            if(name.equals("power")&&value instanceof Integer power)out.add(new Line("Redstone: "+power+"/15",0xFFFF987F,Math.max(0,Math.min(1,power/15f)),ItemStack.EMPTY));
            if(name.equals("powered"))out.add(new Line(tr("heu.text.sinal_02d0e")+(Boolean.TRUE.equals(value)?tr("heu.text.ligado_ca7dc"):tr("heu.text.desligado_ceee4")),0xFFFF987F));
            if(name.equals("lit"))out.add(new Line(Boolean.TRUE.equals(value)?tr("heu.text.aceso_805ae"):tr("heu.text.apagado_46079"),0xFFFFD597));
            if(name.equals("delay")&&c.detailed)out.add(new Line(tr("heu.text.atraso_2f6fe")+value,INFO));
        }
    }
    private static void states(BlockContext c,List<Line> out){
        if(!c.cfg.showBlockStates)return;
        for(var p:c.state.getProperties()){
            Object value=c.state.getValue(p);String name=p.getName();
            switch(name){
                case "open" -> out.add(new Line(Boolean.TRUE.equals(value)?tr("heu.text.aberto_b4925"):tr("heu.text.fechado_61f2a"),INFO));
                case "waterlogged" -> {if(Boolean.TRUE.equals(value))out.add(new Line(tr("heu.text.encharcado_175e1"),0xFF72C6FF));}
                case "honey_level" -> out.add(new Line(tr("heu.text.mel_e1b30")+value+"/5",0xFFFFC45A));
                case "moisture" -> out.add(new Line(tr("heu.text.umidade_5881e")+value+"/7",0xFF72C6FF));
                case "layers" -> {if(c.detailed)out.add(new Line(tr("heu.text.camadas_a1ad3")+value,INFO));}
                case "candles" -> {if(c.detailed)out.add(new Line(tr("heu.text.velas_745f4")+value,INFO));}
                case "charges" -> {if(c.detailed)out.add(new Line(tr("heu.text.cargas_8cdc1")+value,INFO));}
                case "bites" -> {if(c.detailed)out.add(new Line(tr("heu.text.fatias_comidas_5f03b")+value,INFO));}
                default -> { }
            }
        }
    }
    public static void entity(Minecraft mc,Entity entity,EyeConfig.Inspector cfg,boolean detailed,List<Line> out){
        if(!cfg.showEntityDetails)return;
        if(entity instanceof LivingEntity living && living.isBaby())out.add(new Line(tr("heu.text.filhote_dcbe9"),INFO));
        if(entity instanceof OwnableEntity owned){
            var owner=owned.getOwnerReference();
            if(owner!=null){
                var uuid=owner.getUUID();
                boolean mine=uuid.equals(mc.player.getUUID());
                String name=null;
                if(mine)name=mc.player.getName().getString();
                else if(mc.getConnection()!=null){
                    var info=mc.getConnection().getPlayerInfo(uuid);
                    if(info!=null)name=info.getProfile().name();
                }
                if(name==null && mc.level!=null){
                    for(var other:mc.level.players())if(other.getUUID().equals(uuid)){name=other.getName().getString();break;}
                }
                out.add(new Line(tr("heu.text.dono_354a1")+(name==null?tr("heu.text.desconhecido_eb4f5"):name),mine?GOOD:INFO));
            }else if(entity instanceof TamableAnimal || entity instanceof AbstractHorse){
                boolean tame=entity instanceof TamableAnimal pet?pet.isTame():((AbstractHorse)entity).isTamed();
                out.add(new Line(tame?tr("heu.text.dono_desconhecido_c1491"):tr("heu.text.nao_domesticado_8544a"),INFO));
            }
        }
        if(entity instanceof LivingEntity living){
            var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            String id=type.getPath();
            boolean equine=entity instanceof AbstractHorse;
            if(type.getNamespace().equals("minecraft")&&(equine||java.util.Set.of("nautilus","zombie_nautilus","happy_ghast","pig","strider").contains(id))){
                var speed=living.getAttribute(id.equals("happy_ghast")?net.minecraft.world.entity.ai.attributes.Attributes.FLYING_SPEED:net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
                if(speed!=null){
                    double v=speed.getValue();
                    if(equine)out.add(new Line(tr("heu.mount.speed_estimate",String.format(java.util.Locale.ROOT,"%.2f",v*42.16)),INFO));
                    else out.add(new Line(tr("heu.mount.speed_attribute",String.format(java.util.Locale.ROOT,"%.3f",v)),INFO));
                }
                if(equine||id.endsWith("nautilus")){
                    var jump=living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH);
                    if(jump!=null){double j=jump.getValue();
                        if(equine&&!id.startsWith("camel")){
                            double height=Math.max(0,-.1817584952*j*j*j+3.689713992*j*j+2.128599134*j-.343930367);
                            out.add(new Line(tr("heu.mount.jump_estimate",String.format(java.util.Locale.ROOT,"%.2f",height)),INFO));
                        }
                        else out.add(new Line(tr("heu.mount.jump_attribute",String.format(java.util.Locale.ROOT,"%.3f",j)),INFO));
                    }
                }
            }
        }
        if(detailed)out.add(new Line(tr("heu.text.tipo_c80be")+entity.getType().getDescription().getString(),INFO));
    }
}
