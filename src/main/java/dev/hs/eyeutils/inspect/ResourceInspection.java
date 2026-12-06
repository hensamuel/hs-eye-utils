package dev.hs.eyeutils.inspect;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Optional read-only capability provider. Missing capabilities are omitted, never reported as zero. */
public final class ResourceInspection {
    private ResourceInspection() {}
    public interface Provider {
        List<MachineReading> block(Level level, BlockPos pos, Direction face);
        List<MachineReading> item(ItemStack stack);
        default ContainerReading inventory(Level level, BlockPos pos, Direction face) { return ContainerReading.NONE; }
    }
    private static volatile Provider provider;
    private static final System.Logger LOG = System.getLogger(ResourceInspection.class.getName());
    private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public static void install(Provider value) { provider = java.util.Objects.requireNonNull(value); }

    // The outer boundary also protects against linkage failures before a loader's
    // individual capability guards can run (e.g. a missing transfer API).
    private static <T> T read(String category, T fallback, java.util.function.Function<Provider,T> query) {
        var p = provider;
        if (p == null) return fallback;
        try {
            T result = query.apply(p);
            return result != null ? result : fallback;
        } catch (RuntimeException | LinkageError failure) {
            String key = p.getClass().getName() + ":" + category;
            if (WARNED.add(key)) LOG.log(System.Logger.Level.WARNING,
                "Eye Inspect: optional resource provider unavailable: " + key, failure);
            return fallback;
        }
    }

    public static List<MachineReading> block(Level level, BlockPos pos, Direction face) {
        return read("block", List.of(), p -> p.block(level,pos,face));
    }
    public static ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        return read("inventory", ContainerReading.NONE, p -> p.inventory(level,pos,face));
    }
    public static List<MachineReading> item(ItemStack stack) {
        return read("item", List.of(), p -> p.item(stack));
    }
}
