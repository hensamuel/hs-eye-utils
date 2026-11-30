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
    public static void install(Provider value) { provider = java.util.Objects.requireNonNull(value); }
    public static List<MachineReading> block(Level level, BlockPos pos, Direction face) {
        var p = provider; return p == null ? List.of() : p.block(level,pos,face);
    }
    public static ContainerReading inventory(Level level, BlockPos pos, Direction face) {
        var p=provider; if(p==null)return ContainerReading.NONE;
        try { return p.inventory(level,pos,face); } catch (RuntimeException | LinkageError failure) { return ContainerReading.NONE; }
    }
    public static List<MachineReading> item(ItemStack stack) {
        var p = provider; return p == null ? List.of() : p.item(stack);
    }
}
