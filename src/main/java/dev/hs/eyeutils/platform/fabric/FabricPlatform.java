package dev.hs.eyeutils.platform.fabric;

import dev.hs.eyeutils.platform.PlatformAccess;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Path;

public final class FabricPlatform implements PlatformAccess {
    public Path configDirectory() { return FabricLoader.getInstance().getConfigDir(); }
    public boolean isModLoaded(String modId) { return FabricLoader.getInstance().isModLoaded(modId); }
    public String modName(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(m -> m.getMetadata().getName()).orElse(modId);
    }
}
