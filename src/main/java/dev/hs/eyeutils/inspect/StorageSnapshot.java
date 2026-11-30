package dev.hs.eyeutils.inspect;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/** Prévia limitada, sem NBT, extração ou alteração do inventário. */
public final class StorageSnapshot {
    private final List<ContainerReading.Slot> slots=new ArrayList<>();
    private final int size;
    public StorageSnapshot(int size){this.size=Math.max(0,Math.min(size,ContainerReading.MAX_SLOTS));}
    public int size(){return size;}
    public void add(int index,Item item,long amount){
        if(index<0||index>=size||item==null||amount<=0)return;
        var id=BuiltInRegistries.ITEM.getKey(item);
        if(id!=null&&id.toString().length()<=128)
            slots.add(new ContainerReading.Slot(index,id.toString(),(int)Math.min(amount,999999)));
    }
    public ContainerReading finish(){return size==0?ContainerReading.NONE:new ContainerReading(size,slots);}
}
