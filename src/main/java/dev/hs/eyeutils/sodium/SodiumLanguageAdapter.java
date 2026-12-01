package dev.hs.eyeutils.sodium;

import java.lang.reflect.Proxy;
import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;

/** Fabric creates the proxy only if Sodium requests its optional entrypoint. */
public final class SodiumLanguageAdapter implements LanguageAdapter {
    @Override public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        if (!"config".equals(value) || !type.isInterface()
                || !type.getName().equals("net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint")) {
            throw new LanguageAdapterException("Unsupported optional Sodium entrypoint: " + value);
        }
        Object proxy = Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (self, method, args) -> {
            return switch (method.getName()) {
                case "registerConfigLate" -> {
                    SodiumIntegration.register(args[0], method.getParameterTypes()[0]);
                    yield null;
                }
                case "registerConfigEarly" -> null;
                case "toString" -> "HS Eye Utils optional Sodium entrypoint";
                case "hashCode" -> System.identityHashCode(self);
                case "equals" -> self == args[0];
                default -> method.isDefault() ? java.lang.reflect.InvocationHandler.invokeDefault(self, method, args == null ? new Object[0] : args) : null;
            };
        });
        return type.cast(proxy);
    }
}
