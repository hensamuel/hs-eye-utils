package dev.hs.eyeutils.platform.neoforge;

import dev.hs.eyeutils.platform.PlatformAccess;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import java.nio.file.Path;

/** Initial NeoForge adapter; client events and network transport are not yet ported. */
public final class NeoForgePlatform implements PlatformAccess {
    public Path configDirectory() { return FMLPaths.CONFIGDIR.get(); }
    public boolean isModLoaded(String modId) { return ModList.get().isLoaded(modId); }
    public String modName(String modId) {
        return ModList.get().getModContainerById(modId).map(m -> m.getModInfo().getDisplayName()).orElse(modId);
    }
}
