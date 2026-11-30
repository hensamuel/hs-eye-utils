package dev.hs.eyeutils.platform.forge;
import dev.hs.eyeutils.platform.PlatformAccess;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import java.nio.file.Path;
public final class ForgePlatform implements PlatformAccess {
    public Path configDirectory() { return FMLPaths.CONFIGDIR.get(); }
    public boolean isModLoaded(String modId) { return ModList.isLoaded(modId); }
    public String modName(String modId) {
        return ModList.getModContainerById(modId).map(m -> m.getModInfo().getDisplayName()).orElse(modId);
    }
}
