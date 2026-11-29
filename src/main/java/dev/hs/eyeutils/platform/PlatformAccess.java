package dev.hs.eyeutils.platform;

import java.nio.file.Path;

/** Loader-independent services used by the shared features. */
public interface PlatformAccess {
    Path configDirectory();
    boolean isModLoaded(String modId);
    String modName(String modId);
}
