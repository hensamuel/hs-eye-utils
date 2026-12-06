package dev.hs.eyeutils.inspect;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Read-only optional adapters, resolved on the server. No external classes linked at compile time. */
final class TechnologyInspection {
    private TechnologyInspection() {}
    private static final String ALA = "dev.alaindustrial.block.entity.MachineBlockEntity";
    private static final String AE_HOST = "appeng.api.networking.IInWorldGridNodeHost";
    private static final String AE_NODE = "appeng.api.networking.IGridNode";
    private static final System.Logger LOG = System.getLogger(TechnologyInspection.class.getName());
    private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static Class<?> find(BlockEntity be, String name) throws ClassNotFoundException {
        return Class.forName(name, false, be.getClass().getClassLoader());
    }
    private static void warn(String area, Throwable failure) {
        if (WARNED.add(area)) LOG.log(System.Logger.Level.WARNING, "Eye Inspect: " + area + " adapter unavailable", failure);
    }
    /** Ala machines have explicit ownership; do not expose other players' storage through automation APIs. */
    static boolean allows(ServerPlayer player, BlockEntity be) {
        if (be == null) return true;
        try {
            Class<?> type = find(be, ALA);
            if (!type.isInstance(be)) return true;
            Object owner = type.getMethod("getOwner").invoke(be);
            return owner == null || owner instanceof UUID id && id.equals(player.getUUID());
        } catch (ClassNotFoundException ignored) { return true; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            warn("Ala ownership", failure); return false;
        }
    }
    static List<MachineReading> read(BlockEntity be, Direction face) {
        if (be == null) return List.of();
        var out = new ArrayList<MachineReading>();
        try {
            Class<?> type = find(be, ALA);
            if (type.isInstance(be)) {
                Object value = type.getMethod("getDataAccess").invoke(be);
                if (value instanceof ContainerData data && data.getCount() >= 4) {
                    int progress = data.get(2), total = data.get(3);
                    if (total > 0 && progress >= 0 && progress <= total)
                        out.add(new MachineReading(MachineReading.Kind.PROCESS, "heu.inspect.tech.progress",
                            Math.round(100.0 * progress / total) + "%", progress, total));
                }
            }
        } catch (ClassNotFoundException ignored) {}
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { warn("Ala progress", failure); }
        try {
            Class<?> host = find(be, AE_HOST);
            if (host.isInstance(be)) {
                Object node = host.getMethod("getGridNode", Direction.class).invoke(be, face);
                Class<?> nodeType = find(be, AE_NODE);
                if (node != null && nodeType.isInstance(node)) {
                    boolean active = Boolean.TRUE.equals(nodeType.getMethod("isActive").invoke(node));
                    out.add(new MachineReading(MachineReading.Kind.STATUS, "heu.inspect.tech.network",
                        active ? "heu.inspect.tech.active" : "heu.inspect.tech.inactive", 0, 0));
                    int used = ((Number)nodeType.getMethod("getUsedChannels").invoke(node)).intValue();
                    int max = ((Number)nodeType.getMethod("getMaxChannels").invoke(node)).intValue();
                    if (max > 0 && used >= 0)
                        out.add(new MachineReading(MachineReading.Kind.STATUS, "heu.inspect.tech.channels",
                            used + " / " + max, used, max));
                }
            }
        } catch (ClassNotFoundException ignored) {}
        catch (ReflectiveOperationException | RuntimeException | LinkageError failure) { warn("AE2 node", failure); }
        return List.copyOf(out);
    }
}
