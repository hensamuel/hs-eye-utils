package dev.hs.eyeutils.inspect;

import dev.hs.eyeutils.mixin.FurnaceProgressAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.HitResult;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/** Regras de inspeção compartilhadas. Chamar exclusivamente na thread do servidor. */
public final class InspectServerLogic {
    private final Map<ServerPlayer,Long> lastRequest=new WeakHashMap<>();

    public void handle(ServerPlayer player, boolean dedicated, InspectProtocol.EntityRequest request,
                       boolean canReply, Consumer<InspectProtocol.EntityResponse> reply) {
        long now=System.nanoTime();Long previous=lastRequest.get(player);
        if(previous!=null&&now-previous<200_000_000L)return;lastRequest.put(player,now);
        if(player.isSpectator()||!canReply)return;
        boolean allowed=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.containers",Boolean.toString(!dedicated)));
        if(!allowed)return;
        var level=player.level();double reach=Math.min(8,Math.max(0,player.entityInteractionRange()));
        var eye=player.getEyePosition();var delta=player.getViewVector(1).scale(reach);var end=eye.add(delta);
        var block=level.clip(new ClipContext(eye,end,ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
        double max=block.getType()==HitResult.Type.BLOCK?eye.distanceToSqr(block.getLocation()):reach*reach;
        var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(player,eye,end,player.getBoundingBox().expandTowards(delta).inflate(1),e->!e.isSpectator()&&e.isPickable()&&!e.isInvisible(),max);
        if(hit==null||hit.getEntity().getId()!=request.entityId()||eye.distanceToSqr(hit.getLocation())>max)return;
        var preview=ContainerInspection.readEntity(player,hit.getEntity());
        reply.accept(new InspectProtocol.EntityResponse(request.entityId(),request.serial(),preview.encode()));
    }

    public void handle(ServerPlayer player, boolean dedicated, InspectProtocol.Request request,
                       boolean canReply, Consumer<InspectProtocol.Response> reply) {
        long now=System.nanoTime(); Long previous=lastRequest.get(player);
        if(previous!=null && now-previous<200_000_000L)return;
        lastRequest.put(player,now);
        if(!canReply)return;
        var level=player.level(); var pos=request.pos();
        if(player.isSpectator() || !level.hasChunkAt(pos) || !level.mayInteract(player,pos))return;
        double reach=Math.min(8,Math.max(0,player.blockInteractionRange()));
        var eye=player.getEyePosition();
        var target=level.clip(new ClipContext(eye,eye.add(player.getViewVector(1).scale(reach)),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
        if(target.getType()!=HitResult.Type.BLOCK || !target.getBlockPos().equals(pos))return;
        if(level.getBlockState(pos).isAir())return;
        var lines=new ArrayList<MachineReading>();
        if(level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace && !furnace.isLocked() && furnace.canOpen(player)
            && (Object)furnace instanceof FurnaceProgressAccessor access){
            int total=access.heu$cookingTotalTime(), progress=access.heu$cookingTimer();
            if(total>0 && progress>=0)lines.add(new MachineReading(MachineReading.Kind.PROCESS,"process.smelting",Math.min(100,Math.round(progress*100.0/total))+"%",progress,total));
        }
        // Only unlocked vanilla furnace slots. Dedicated servers must explicitly enable previews.
        boolean slots=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.furnaceSlots",Boolean.toString(!dedicated)));
        if(slots && level.getBlockEntity(pos) instanceof AbstractFurnaceBlockEntity furnace && !furnace.isLocked() && furnace.canOpen(player)){
            String[] labels={"slot.input","slot.fuel","slot.output"};
            for(int i=0;i<3;i++){
                var stack=furnace.getItem(i);
                if(!stack.isEmpty())lines.add(new MachineReading(MachineReading.Kind.ITEM,labels[i],net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount(),0));
            }
        }
        // Avoid exposing any storage values on a locked vanilla container.
        var be=level.getBlockEntity(pos);
        boolean modStorage=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.modContainers",Boolean.toString(!dedicated)));
        boolean machineAllowed=TechnologyInspection.allows(player,be);
        if(machineAllowed && (!(be instanceof net.minecraft.world.level.block.entity.BaseContainerBlockEntity container) || !container.isLocked())) {
            lines.addAll(CreateInspection.kinetics(be));
            if(modStorage) lines.addAll(TechnologyInspection.read(be,target.getDirection()));
            var resources=ResourceInspection.block(level,pos,target.getDirection());
            lines.addAll(resources);
            // Never duplicate a standard fluid provider. Private Create storage requires the same opt-in.
            if(modStorage && resources.stream().noneMatch(r->r.kind()==MachineReading.Kind.FLUID))
                lines.addAll(CreateInspection.fluids(level,pos,target.getDirection()));
        }
        String details=MachineReading.encode(lines);
        boolean containers=Boolean.parseBoolean(System.getProperty("hs_eye_utils.inspect.containers",Boolean.toString(!dedicated)));
        var preview=machineAllowed&&containers&&request.containers()?ContainerInspection.read(player,pos):ContainerReading.NONE;
        // Capabilities describe automation, not player permissions. Dedicated servers
        // must explicitly enable previews of third-party storage.
        if(machineAllowed&&containers&&modStorage&&request.containers()&&preview.size()==0
            &&!net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()).getNamespace().equals("minecraft")
            &&!(be instanceof net.minecraft.world.level.block.entity.BaseContainerBlockEntity)
            &&!(be instanceof net.minecraft.world.RandomizableContainer))
            {
                preview=ResourceInspection.inventory(level,pos,target.getDirection());
                if(preview.size()==0) preview=CreateInspection.inventory(level,pos,target.getDirection());
            }
        reply.accept(new InspectProtocol.Response(pos,request.serial(),details,preview.encode()));
    }
}
