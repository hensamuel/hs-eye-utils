package dev.hs.eyeutils.platform;

import java.util.ServiceLoader;

/** Resolve the single platform provider packaged by the active loader. */
public final class PlatformServices {
    private PlatformServices() {}
    private static final class Holder {
        private static final PlatformAccess INSTANCE = load();
        private static PlatformAccess load() {
            var providers = ServiceLoader.load(PlatformAccess.class, PlatformAccess.class.getClassLoader()).iterator();
            if (!providers.hasNext()) throw new IllegalStateException("HS Eye Utils: missing platform provider");
            var provider = providers.next();
            if (providers.hasNext()) throw new IllegalStateException("HS Eye Utils: multiple platform providers");
            return provider;
        }
    }
    public static PlatformAccess get() { return Holder.INSTANCE; }
}
