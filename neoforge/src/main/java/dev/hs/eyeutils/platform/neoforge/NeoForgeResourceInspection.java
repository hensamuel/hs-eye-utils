package dev.hs.eyeutils.platform.neoforge;

import dev.hs.eyeutils.inspect.MachineReading;
import dev.hs.eyeutils.inspect.ResourceInspection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

/** Apenas consultas: nunca abre transações nem altera recursos. */
final class NeoForgeResourceInspection implements ResourceInspection.Provider {
    public List<MachineReading> block(Level level, BlockPos pos, Direction face) {
        var out = new ArrayList<MachineReading>();
        try { appendFluids(out, lookup(level,pos,face,Capabilities.Fluid.BLOCK)); }
        catch (RuntimeException | LinkageError ignored) {}
        try { appendEnergy(out, lookup(level,pos,face,Capabilities.Energy.BLOCK)); }
        catch (RuntimeException | LinkageError ignored) {}
        return List.copyOf(out);
    }
    public dev.hs.eyeutils.inspect.ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        var handler=lookup(level,pos,face,Capabilities.Item.BLOCK);
        if(handler==null)return dev.hs.eyeutils.inspect.ContainerReading.NONE;
        var snapshot=new dev.hs.eyeutils.inspect.StorageSnapshot(handler.size());
        for(int i=0;i<snapshot.size();i++){var resource=handler.getResource(i);if(!resource.isEmpty())snapshot.add(i,resource.getItem(),handler.getAmountAsLong(i));}
        return snapshot.finish();
    }
    public List<MachineReading> item(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        var out = new ArrayList<MachineReading>();
        try { appendFluids(out, ItemAccess.forStack(stack.copy()).getCapability(Capabilities.Fluid.ITEM)); }
        catch (RuntimeException | LinkageError ignored) {}
        try { appendEnergy(out, ItemAccess.forStack(stack.copy()).getCapability(Capabilities.Energy.ITEM)); }
        catch (RuntimeException | LinkageError ignored) {}
        return List.copyOf(out);
    }
    private static <T> T lookup(Level level, BlockPos pos, Direction face, BlockCapability<T,Direction> cap) {
        var value = cap.getCapability(level,pos,null,null,face);
        return value == null && face != null ? cap.getCapability(level,pos,null,null,null) : value;
    }
    private static void appendFluids(List<MachineReading> out, ResourceHandler<FluidResource> handler) {
        if (handler == null) return;
        int count = 0;
        for (int i=0, size=Math.min(16,handler.size()); i<size && count<3; i++) {
            var resource = handler.getResource(i);
            long amount = handler.getAmountAsLong(i), capacity = handler.getCapacityAsLong(i,resource);
            if (capacity <= 0 || amount < 0) continue;
            fluid(out, resource.isEmpty() ? "fluid.empty" : BuiltInRegistries.FLUID.getKey(resource.getFluid()).toString(), amount, capacity);
            count++;
        }
    }
    private static void appendEnergy(List<MachineReading> out, EnergyHandler handler) {
        if (handler != null) energy(out, handler.getAmountAsLong(), handler.getCapacityAsLong());
    }
    private static void fluid(List<MachineReading> out, String id, long amount, long capacity) {
        if (capacity > 0 && amount >= 0)
            out.add(new MachineReading(MachineReading.Kind.FLUID, id, amount+" / "+capacity+" mB", amount, capacity));
    }
    private static void energy(List<MachineReading> out, long amount, long capacity) {
        if (capacity > 0 && amount >= 0)
            out.add(new MachineReading(MachineReading.Kind.ENERGY, "resource.energy", amount+" / "+capacity+" E", amount, capacity));
    }
}
