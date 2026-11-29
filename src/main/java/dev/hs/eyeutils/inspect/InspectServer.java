package dev.hs.eyeutils.inspect;

import dev.hs.eyeutils.mixin.FurnaceProgressAccessor;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/** Optional server side, including integrated singleplayer. No client classes are referenced here. */
public final class InspectServer implements ModInitializer {
    private final Map<ServerPlayer,Long> lastRequest=new WeakHashMap<>();
    @Override public void onInitialize(){
        ResourceInspection.install(new ResourceInspection.Provider() {
            public java.util.List<MachineReading> block(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction face) { return FabricResourceInspection.block(level,pos,face); }
            public java.util.List<MachineReading> item(net.minecraft.world.item.ItemStack stack) { return FabricResourceInspection.item(stack); }
        });
        PayloadTypeRegistry.serverboundPlay().register(InspectProtocol.EntityRequest.TYPE,InspectProtocol.EntityRequest.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InspectProtocol.EntityResponse.TYPE,InspectProtocol.EntityResponse.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(InspectProtocol.EntityRequest.TYPE,(request,context)->{
            var player=context.player();long now=System.nanoTime();Long previous=lastRequest.get(player);
            if(previous!=null&&now-previous<200_000_000L)return;lastRequest.put(player,now);
            if(player.isSpectator()||!ServerPlayNetworking.canSend(player,InspectProtocol.EntityResponse.TYPE))return;
            boolean allowed=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.containers",Boolean.toString(!context.server().isDedicatedServer())));
            if(!allowed)return;
            var level=player.level();double reach=Math.min(8,Math.max(0,player.entityInteractionRange()));
            var eye=player.getEyePosition();var delta=player.getViewVector(1).scale(reach);var end=eye.add(delta);
            var block=level.clip(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
            double max=block.getType()==HitResult.Type.BLOCK?eye.distanceToSqr(block.getLocation()):reach*reach;
            var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player,eye,end,player.getBoundingBox().expandTowards(delta).inflate(1),e->!e.isSpectator()&&e.isPickable()&&!e.isInvisible(),max);
            if(hit==null||hit.getEntity().getId()!=request.entityId()||eye.distanceToSqr(hit.getLocation())>max)return;
            var preview=ContainerInspection.readEntity(player,hit.getEntity());
            ServerPlayNetworking.send(player,new InspectProtocol.EntityResponse(request.entityId(),request.serial(),preview.encode()));
        });
        PayloadTypeRegistry.serverboundPlay().register(InspectProtocol.Request.TYPE,InspectProtocol.Request.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(InspectProtocol.Response.TYPE,InspectProtocol.Response.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(InspectProtocol.Request.TYPE,(request,context)->{
            var player=context.player();
            long now=System.nanoTime(); Long previous=lastRequest.get(player);
            if(previous!=null && now-previous<200_000_000L)return;
            lastRequest.put(player,now);
            if(!ServerPlayNetworking.canSend(player,InspectProtocol.Response.TYPE))return;
            var level=player.level(); var pos=request.pos();
            if(player.isSpectator() || !level.hasChunkAt(pos))return;
            double reach=Math.min(8,Math.max(0,player.blockInteractionRange()));
            var eye=player.getEyePosition();
            var target=level.clip(new ClipContext(eye,eye.add(player.getViewVector(1).scale(reach)),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
            if(target.getType()!=HitResult.Type.BLOCK || !target.getBlockPos().equals(pos))return;
            if(level.getBlockState(pos).isAir())return;
            var lines=new ArrayList<MachineReading>();
            if(level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace && !furnace.isLocked() && furnace.canOpen(player)){
                var access=(FurnaceProgressAccessor)(Object)furnace;
                int total=access.heu$cookingTotalTime(), progress=access.heu$cookingTimer();
                if(total>0 && progress>=0)lines.add(new MachineReading(MachineReading.Kind.PROCESS,"process.smelting",Math.min(100,Math.round(progress*100.0/total))+"%",progress,total));
            }
            // Only unlocked vanilla furnace slots. Dedicated servers must explicitly enable previews.
            boolean slots=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.furnaceSlots",Boolean.toString(!context.server().isDedicatedServer())));
            if(slots && level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace && !furnace.isLocked() && furnace.canOpen(player)){
                String[] labels={"slot.input","slot.fuel","slot.output"};
                for(int i=0;i<3;i++){
                    var stack=furnace.getItem(i);
                    if(!stack.isEmpty())lines.add(new MachineReading(MachineReading.Kind.ITEM,labels[i],net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount(),0));
                }
            }
            // Avoid exposing any storage values on a locked vanilla container.
            if(!(level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.BaseContainerBlockEntity container) || !container.isLocked())lines.addAll(ResourceInspection.block(level,pos,target.getDirection()));
            String details=MachineReading.encode(lines);
            boolean containers=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.containers",Boolean.toString(!context.server().isDedicatedServer())));
            var preview=containers&&request.containers()?ContainerInspection.read(player,pos):ContainerReading.NONE;
            ServerPlayNetworking.send(player,new InspectProtocol.Response(pos,request.serial(),details,preview.encode()));
        });
    }
}
