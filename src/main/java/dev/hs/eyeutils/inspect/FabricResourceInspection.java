package dev.hs.eyeutils.inspect;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.lookup.v1.item.ItemApiLookup;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Read-only queries; never starts a transfer or changes an item. Blocks are read on the server. */
public final class FabricResourceInspection {
    private FabricResourceInspection() {}
    private static final int MAX_TANKS = 3;
    private static final Class<?> ENERGY = optionalEnergy();
    private static Class<?> optionalEnergy() {
        try { return Class.forName("team.reborn.energy.api.EnergyStorage",false,FabricResourceInspection.class.getClassLoader()); }
        catch (ClassNotFoundException | LinkageError ignored) { return null; }
    }
    public static List<MachineReading> block(Level level, BlockPos pos, Direction face) {
        List<MachineReading> result = new ArrayList<>();
        try {
            var storage = FluidStorage.SIDED.find(level,pos,face);
            // Some providers expose only an unsided view. Do not sum or probe other faces.
            if (storage == null && face != null) storage = FluidStorage.SIDED.find(level,pos,null);
            appendFluids(result,storage);
        } catch (RuntimeException | LinkageError ignored) { /* incompatible provider: omit, not zero */ }
        try { if (ENERGY != null) appendEnergy(result,energyBlock(level,pos,face)); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        return List.copyOf(result);
    }
    public static ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        var storage=net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.SIDED.find(level,pos,face);
        if(storage==null&&face!=null)storage=net.fabricmc.fabric.api.transfer.v1.item.ItemStorage.SIDED.find(level,pos,null);
        if(storage==null)return ContainerReading.NONE;
        var snapshot=new StorageSnapshot(ContainerReading.MAX_SLOTS);
        int i=0;
        for(var view:storage){
            if(i>=snapshot.size())break;
            if(!view.isResourceBlank())snapshot.add(i,view.getResource().getItem(),view.getAmount());
            i++;
        }
        var result=snapshot.finish();
        return i==0?ContainerReading.NONE:new ContainerReading(i,result.slots());
    }
    public static List<MachineReading> item(ItemStack stack) {
        if(stack.isEmpty()) return List.of();
        List<MachineReading> result = new ArrayList<>();
        try {
            var context=ContainerItemContext.withConstant(stack.copy());
            appendFluids(result,context.find(FluidStorage.ITEM));
        } catch (RuntimeException | LinkageError ignored) { }
        try {
            if(ENERGY != null) appendEnergy(result,energyItem(ContainerItemContext.withConstant(stack.copy())));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ignored) { }
        return List.copyOf(result);
    }
    private static void appendFluids(List<MachineReading> result,Storage<FluidVariant> storage) {
        if(storage==null)return;
        int count=0, scanned=0;
        for(var view:storage) {
            if(++scanned>16 || count>=MAX_TANKS)break;
            long cap=view.getCapacity(), amount=view.getAmount();
            if(cap<=0 || amount<0)continue;
            String fluid=view.isResourceBlank()?"fluid.empty":BuiltInRegistries.FLUID.getKey(view.getResource().getFluid()).toString();
            result.add(new MachineReading(MachineReading.Kind.FLUID, fluid, milliBuckets(amount)+" / "+milliBuckets(cap)+" mB",amount,cap));
            count++;
        }
    }
    private static String milliBuckets(long amount){
        double value=InspectMath.milliBuckets(amount,FluidConstants.BUCKET);
        if(value>0 && value<0.1)return String.format(Locale.ROOT,"%.3g",value);
        return String.format(Locale.ROOT,"%.1f",value).replaceFirst("\\.0$","");
    }
    @SuppressWarnings("unchecked")
    private static Object energyBlock(Level level,BlockPos pos,Direction face) throws ReflectiveOperationException {
        var lookup=(BlockApiLookup<?,Direction>)ENERGY.getField("SIDED").get(null);
        Object storage = lookup.find(level,pos,face);
        return storage == null && face != null ? lookup.find(level,pos,null) : storage;
    }
    @SuppressWarnings("unchecked")
    private static Object energyItem(ContainerItemContext context) throws ReflectiveOperationException {
        var lookup=(ItemApiLookup<?,ContainerItemContext>)ENERGY.getField("ITEM").get(null);
        return context.find(lookup);
    }
    private static void appendEnergy(List<MachineReading> result,Object storage) throws ReflectiveOperationException {
        if(storage==null)return;
        long amount=((Number)ENERGY.getMethod("getAmount").invoke(storage)).longValue();
        long capacity=((Number)ENERGY.getMethod("getCapacity").invoke(storage)).longValue();
        if(capacity>0 && amount>=0) result.add(new MachineReading(MachineReading.Kind.ENERGY,"resource.energy",amount+" / "+capacity+" E",amount,capacity));
    }
}
