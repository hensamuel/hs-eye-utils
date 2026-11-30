package dev.hs.eyeutils.platform.forge;

import dev.hs.eyeutils.inspect.MachineReading;
import dev.hs.eyeutils.inspect.ResourceInspection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** Apenas consultas: nunca drena, extrai ou insere recursos. */
final class ForgeResourceInspection implements ResourceInspection.Provider {
    public List<MachineReading> block(Level level, BlockPos pos, Direction face) {
        var be = level.getBlockEntity(pos);
        if (be == null) return List.of();
        var out = new ArrayList<MachineReading>();
        try { appendFluids(out, lookup(be, ForgeCapabilities.FLUID_HANDLER, face)); }
        catch (RuntimeException | LinkageError ignored) {}
        try { appendEnergy(out, lookup(be, ForgeCapabilities.ENERGY, face)); }
        catch (RuntimeException | LinkageError ignored) {}
        return List.copyOf(out);
    }
    public dev.hs.eyeutils.inspect.ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        var be=level.getBlockEntity(pos);
        if(be==null)return dev.hs.eyeutils.inspect.ContainerReading.NONE;
        var handler=lookup(be,ForgeCapabilities.ITEM_HANDLER,face);
        if(handler==null)return dev.hs.eyeutils.inspect.ContainerReading.NONE;
        var snapshot=new dev.hs.eyeutils.inspect.StorageSnapshot(handler.getSlots());
        for(int i=0;i<snapshot.size();i++){var stack=handler.getStackInSlot(i);if(!stack.isEmpty())snapshot.add(i,stack.getItem(),stack.getCount());}
        return snapshot.finish();
    }
    public List<MachineReading> item(ItemStack stack) {
        if (stack.isEmpty()) return List.of();
        var out = new ArrayList<MachineReading>();
        try { appendFluids(out, stack.copy().getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null)); }
        catch (RuntimeException | LinkageError ignored) {}
        try { appendEnergy(out, stack.copy().getCapability(ForgeCapabilities.ENERGY).orElse(null)); }
        catch (RuntimeException | LinkageError ignored) {}
        return List.copyOf(out);
    }
    private static <T> T lookup(ICapabilityProvider provider, Capability<T> cap, Direction face) {
        var value = provider.getCapability(cap, face).orElse(null);
        return value == null && face != null ? provider.getCapability(cap, null).orElse(null) : value;
    }
    private static void appendFluids(List<MachineReading> out, IFluidHandler handler) {
        if (handler == null) return;
        int count = 0;
        for (int i=0, size=Math.min(16,handler.getTanks()); i<size && count<3; i++) {
            var stack = handler.getFluidInTank(i);
            long amount = stack.getAmount(), capacity = handler.getTankCapacity(i);
            if (capacity <= 0 || amount < 0) continue;
            fluid(out, stack.isEmpty() ? "fluid.empty" : BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString(), amount, capacity);
            count++;
        }
    }
    private static void appendEnergy(List<MachineReading> out, IEnergyStorage handler) {
        if (handler != null) energy(out, handler.getEnergyStored(), handler.getMaxEnergyStored());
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
