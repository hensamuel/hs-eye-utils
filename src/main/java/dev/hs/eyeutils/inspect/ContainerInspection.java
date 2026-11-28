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
    /** Only vanilla storage vehicles and owned, chest-equipped equines. No loot generation or menu opening. */
    public static ContainerReading readEntity(ServerPlayer player,net.minecraft.world.entity.Entity entity){
        if(entity.isRemoved()||entity.isInvisible()||!BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals("minecraft")||!player.level().mayInteract(player,entity.blockPosition()))return ContainerReading.NONE;
        var slots=new ArrayList<ContainerReading.Slot>();int size;
        if(entity instanceof net.minecraft.world.entity.vehicle.ContainerEntity vehicle){
            if(vehicle.getContainerLootTable()!=null||!vehicle.stillValid(player))return ContainerReading.NONE;
            size=vehicle.getContainerSize();
            if(size<1||size>ContainerReading.MAX_SLOTS)return ContainerReading.NONE;
            var stacks=vehicle.getItemStacks();
            if(stacks.size()<size)return ContainerReading.NONE;
            for(int i=0;i<size;i++)addSlot(slots,i,stacks.get(i));
        }else if(entity instanceof net.minecraft.world.entity.animal.equine.AbstractChestedHorse horse){
            var owner=horse.getOwnerReference();
            if(!horse.hasChest()||!horse.isTamed()||owner==null||!owner.getUUID().equals(player.getUUID()))return ContainerReading.NONE;
            size=horse.getInventoryColumns()*3;
            if(size<1||size>ContainerReading.MAX_SLOTS)return ContainerReading.NONE;
            for(int i=0;i<size;i++){var access=horse.getSlot(500+i);if(access==null)return ContainerReading.NONE;addSlot(slots,i,access.get());}
        }else return ContainerReading.NONE;
        return new ContainerReading(size,slots);
    }
    private static void addSlot(ArrayList<ContainerReading.Slot> slots,int i,net.minecraft.world.item.ItemStack stack){
        if(stack!=null&&!stack.isEmpty())slots.add(new ContainerReading.Slot(i,BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),stack.getCount()));
    }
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
