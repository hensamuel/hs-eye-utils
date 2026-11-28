package dev.hs.eyeutils.i18n;

import net.minecraft.network.chat.Component;
import java.util.Locale;

/** Minecraft language resources, with vanilla English fallback. Client use only. */
public final class Lang {
    private Lang() {}
    public static String tr(String key,Object... args){return Component.translatable(key,args).getString();}
    public static Component enumComponent(Enum<?> value){return Component.translatable("heu.enum."+value.name().toLowerCase(Locale.ROOT));}
}
