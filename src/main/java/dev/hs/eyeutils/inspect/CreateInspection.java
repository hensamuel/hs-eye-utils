package dev.hs.eyeutils.inspect;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Optional Create adapter. Public read access only; no mandatory mod linkage. */
final class CreateInspection {
    private CreateInspection() {}
    private static final String FLY = "com.zurrtum.create.";
    private static final String KINETIC = FLY + "content.kinetics.base.KineticBlockEntity";
    private static final String FLUIDS = FLY + "infrastructure.fluids.";
    private static final System.Logger LOG = System.getLogger(CreateInspection.class.getName());
    private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static Class<?> optional(String name, Object target) throws ClassNotFoundException {
        return Class.forName(name, false, target.getClass().getClassLoader());
    }
    private static void warn(String area, Throwable failure) {
        if (WARNED.add(area)) LOG.log(System.Logger.Level.WARNING,
             "Eye Inspect: optional Create " + area + " adapter unavailable", failure);
    }
    // Original Create and ports retain this package in some versions.
    private static final String ORIGINAL_KINETIC =
        "com.simibubi.create.content.kinetics.base.KineticBlockEntity";

    private static Class<?> kineticType(BlockEntity be) {
        // Walk the actual type hierarchy instead of throwing ClassNotFoundException
        // on every poll of an unrelated block entity.
        for (Class<?> type = be.getClass(); type != null; type = type.getSuperclass()) {
            String name = type.getName();
            if (KINETIC.equals(name) || ORIGINAL_KINETIC.equals(name)) return type;
        }
        return null;
    }

    static List<MachineReading> kinetics(BlockEntity be) {
        if (be == null) return List.of();
        var out = new ArrayList<MachineReading>();
        Class<?> type;
        try { type = kineticType(be); }
        catch (RuntimeException | LinkageError failure) { warn("kinetic type", failure); return List.of(); }
        if (type == null) return List.of();
        // A port missing one accessor must not discard the other measurements.
        try {
            double rpm = ((Number)type.getMethod("getSpeed").invoke(be)).doubleValue();
            if (Double.isFinite(rpm)) out.add(new MachineReading(MachineReading.Kind.STATUS,
                "heu.inspect.create.rotation", String.format(Locale.ROOT, "%.2f RPM", rpm), 0, 0));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            warn(type.getName() + " speed", failure);
        }
        try {
            if (Boolean.TRUE.equals(type.getMethod("isOverStressed").invoke(be)))
                out.add(new MachineReading(MachineReading.Kind.STATUS, "heu.inspect.create.status",
                    "heu.inspect.create.overstressed", 0, 0));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            warn(type.getName() + " stress", failure);
        }
        // The specialized gauge, mixer and press contracts are verified for Fly only.
        if (KINETIC.equals(type.getName())) gaugesAndMachines(be, out);
        return List.copyOf(out);
    }
    private static void gaugesAndMachines(BlockEntity be, List<MachineReading> out) {
        try {
            Class<?> gauge = optional(FLY + "content.kinetics.gauge.StressGaugeBlockEntity", be);
            if (gauge.isInstance(be)) {
                double used = ((Number)gauge.getMethod("getNetworkStress").invoke(be)).doubleValue();
                double max = ((Number)gauge.getMethod("getNetworkCapacity").invoke(be)).doubleValue();
                if (Double.isFinite(used) && Double.isFinite(max) && used >= 0 && max > 0
                        && used < Long.MAX_VALUE / 100.0 && max < Long.MAX_VALUE / 100.0) {
                    out.add(new MachineReading(MachineReading.Kind.STATUS, "heu.inspect.tech.stress",
                        String.format(Locale.ROOT, "%.2f / %.2f SU", used, max),
                        Math.round(used * 100), Math.round(max * 100)));
                }
            }
        } catch (ClassNotFoundException ignored) {}
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { warn("stress gauge", failure); }
        try {
            Class<?> mixer = optional(FLY + "content.kinetics.mixer.MechanicalMixerBlockEntity", be);
            if (mixer.isInstance(be) && mixer.getField("running").getBoolean(be)) {
                int left = mixer.getField("processingTicks").getInt(be);
                if (left > 0) out.add(new MachineReading(MachineReading.Kind.STATUS, "heu.inspect.tech.remaining",
                    String.format(Locale.ROOT, "%.1f s", left / 20.0), 0, 0));
            }
        } catch (ClassNotFoundException ignored) {}
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { warn("mixer", failure); }
        try {
            Class<?> press = optional(FLY + "content.kinetics.press.MechanicalPressBlockEntity", be);
            if (press.isInstance(be)) {
                Object behavior = press.getMethod("getPressingBehaviour").invoke(be);
                Class<?> type = optional(FLY + "content.kinetics.press.PressingBehaviour", be);
                if (behavior != null && type.isInstance(behavior) && type.getField("running").getBoolean(behavior)) {
                    int ticks = type.getField("runningTicks").getInt(behavior);
                    int total = type.getField("CYCLE").getInt(null);
                    if (ticks >= 0 && total > 0 && ticks <= total)
                        out.add(new MachineReading(MachineReading.Kind.PROCESS, "heu.inspect.tech.cycle",
                            Math.round(ticks * 100.0 / total) + "%", ticks, total));
                }
            }
        } catch (ClassNotFoundException ignored) {}
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { warn("press", failure); }
    }
    private static Object storage(Level level, BlockPos pos, Direction face, String providerName, String method)
        throws ReflectiveOperationException {
        var state = level.getBlockState(pos);
        var block = state.getBlock();
        Class<?> provider = optional(providerName, block);
        if (!provider.isInstance(block)) return null;
        var read = provider.getMethod(method, BlockState.class, LevelAccessor.class, BlockPos.class,
            BlockEntity.class, Direction.class);
        var be = level.getBlockEntity(pos);
        if (be == null) return null;
        var result = read.invoke(block, state, level, pos, be, face);
        return result == null && face != null ? read.invoke(block, state, level, pos, be, null) : result;
    }
    static ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        try {
            Object value = storage(level, pos, face, FLY + "infrastructure.items.ItemInventoryProvider", "getInventory");
            if (!(value instanceof Container inv)) return ContainerReading.NONE;
            var snapshot = new StorageSnapshot(inv.getContainerSize());
            for (int i = 0; i < snapshot.size(); i++) {
                var item = inv.getItem(i);
                if (!item.isEmpty()) snapshot.add(i, item.getItem(), item.getCount());
            }
            return snapshot.finish();
        } catch (ClassNotFoundException ignored) { return ContainerReading.NONE; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            warn("inventory", failure); return ContainerReading.NONE;
        }
    }
    static List<MachineReading> fluids(Level level, BlockPos pos, Direction face) {
        try {
            Object value = storage(level, pos, face, FLUIDS + "FluidInventoryProvider", "getFluidInventory");
            if (value == null) return List.of();
            Class<?> inv = optional(FLUIDS + "FluidInventory", value);
            Class<?> stack = optional(FLUIDS + "FluidStack", value);
            if (!inv.isInstance(value)) return List.of();
            var getStack = inv.getMethod("getStack", int.class);
            var getAmount = stack.getMethod("getAmount");
            var getFluid = stack.getMethod("getFluid");
            var getMax = inv.getMethod("getMaxAmount", stack);
            int size = Math.min(16, ((Number)inv.getMethod("size").invoke(value)).intValue());
            var out = new ArrayList<MachineReading>();
            for (int i = 0; i < size && out.size() < 3; i++) {
                Object fluidStack = getStack.invoke(value, i);
                if (fluidStack == null || !stack.isInstance(fluidStack)) continue;
                long amount = ((Number)getAmount.invoke(fluidStack)).longValue();
                // Empty stacks do not necessarily carry a tank's capacity.
                if (amount <= 0) continue;
                Object resource = getFluid.invoke(fluidStack);
                if (!(resource instanceof Fluid fluid)) continue;
                long cap = ((Number)getMax.invoke(value, fluidStack)).longValue();
                if (cap < amount || cap >= Integer.MAX_VALUE) cap = 0;
                var id = BuiltInRegistries.FLUID.getKey(fluid);
                if (id != null) out.add(new MachineReading(MachineReading.Kind.FLUID, id.toString(),
                    mb(amount) + (cap > 0 ? " / " + mb(cap) : "") + " mB", amount, cap));
            }
            return List.copyOf(out);
        } catch (ClassNotFoundException ignored) { return List.of(); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            warn("fluid", failure); return List.of();
        }
    }
    private static String mb(long amount) {
        double value = InspectMath.milliBuckets(amount, 81000);
        if (value > 0 && value < 0.1) return String.format(Locale.ROOT, "%.3g", value);
        return String.format(Locale.ROOT, "%.1f", value).replaceFirst("\\.0$", "");
    }
}
