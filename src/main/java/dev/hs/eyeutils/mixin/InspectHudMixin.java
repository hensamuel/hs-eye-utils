package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.hud.TargetInspector;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Uma camada de inspeção, independente do registro de HUD de cada loader. */
@Mixin(Hud.class)
public abstract class InspectHudMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void heu$inspect(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        TargetInspector.draw(graphics);
    }
}
