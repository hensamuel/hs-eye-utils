package dev.hs.eyeutils.mixin;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Identifica somente as instâncias de teste iniciadas com HEU_DEV_LOADER. */
@Mixin(Window.class)
public abstract class DevWindowTitleMixin {
    // A identificação é auxiliar: uma mudança futura no alvo não deve impedir o jogo de abrir.
    @ModifyVariable(method = "setTitle(Ljava/lang/String;)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
    private String heu$devTitle(String title) {
        String loader = System.getenv("HEU_DEV_LOADER");
        if (loader == null) return title;
        String prefix = switch (loader) {
            case "Fabric" -> "[Fabric] ";
            case "NeoForge" -> "[NeoForge] ";
            case "Forge" -> "[Forge] ";
            default -> "";
        };
        return prefix.isEmpty() || title.startsWith(prefix) ? title : prefix + title;
    }
}
