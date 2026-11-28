package dev.hs.eyeutils.inspect;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Only known vanilla containers: unknown storage implementations may enforce additional permissions. */
public final class ContainerInspection {
    private ContainerInspection(){}
    private static boolean allowed(BaseContainerBlockEntity c,ServerPlayer player){
        if(c.isLocked()||!c.canOpen(player)||!c.stillValid(player))return false;
        // Do not call getItem on an ungenerated loot container (which can unpack loot).
        return !(c instanceof RandomizableContainerBlockEntity loot)||loot.getLootTable()==null;
    }
    public static ContainerReading read(ServerPlayer player,BlockPos pos){
        var level=player.level();var state=level.getBlockState(pos);var be=level.getBlockEntity(pos);
        if(!level.mayInteract(player,pos)||!(be instanceof BaseContainerBlockEntity base)||!allowed(base,player))return ContainerReading.NONE;
        if(!BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(base.getType()).getNamespace().equals("minecraft"))return ContainerReading.NONE;
        if(!(base instanceof ChestBlockEntity||base instanceof BarrelBlockEntity||base instanceof ShulkerBoxBlockEntity||base instanceof HopperBlockEntity||base instanceof DispenserBlockEntity||base instanceof AbstractFurnaceBlockEntity))return ContainerReading.NONE;
        Container first=base,second=null;
        if(state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE)!=ChestType.SINGLE){
            var otherPos=pos.relative(ChestBlock.getConnectedDirection(state));
            if(!level.hasChunkAt(otherPos)||!level.mayInteract(player,otherPos)||!(level.getBlockEntity(otherPos) instanceof ChestBlockEntity other)||!allowed(other,player))return ContainerReading.NONE;
            var otherState=level.getBlockState(otherPos);
            if(otherState.getBlock()!=state.getBlock()||otherState.getValue(ChestBlock.TYPE)==ChestType.SINGLE||!otherPos.relative(ChestBlock.getConnectedDirection(otherState)).equals(pos))return ContainerReading.NONE;
            if(state.getValue(ChestBlock.TYPE)==ChestType.LEFT){first=other;second=base;}else second=other;
        }
        int size=first.getContainerSize()+(second==null?0:second.getContainerSize());if(size<1||size>ContainerReading.MAX_SLOTS)return ContainerReading.NONE;
        var slots=new ArrayList<ContainerReading.Slot>();
        for(int i=0;i<size;i++){var stack=i<first.getContainerSize()?first.getItem(i):second.getItem(i-first.getContainerSize());if(!stack.isEmpty())slots.add(new ContainerReading.Slot(i,BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount()));}
        return new ContainerReading(size,slots);
    }
}
