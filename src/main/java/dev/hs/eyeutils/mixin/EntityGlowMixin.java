package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.config.ConfigManager;
import dev.hs.eyeutils.features.PetVisionFeature;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Overrides the client's visual outline decision, not the entity's synced glowing bit. */
@Mixin(Entity.class)
public abstract class EntityGlowMixin {
    @Inject(method = "isCurrentlyGlowing", at = @At("HEAD"), cancellable = true)
    private void hs$outlineOwnedPet(CallbackInfoReturnable<Boolean> cir) {
        if (PetVisionFeature.outline((Entity) (Object) this)) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void hs$colorOwnedPet(CallbackInfoReturnable<Integer> cir) {
        if (PetVisionFeature.outline((Entity) (Object) this)) {
            cir.setReturnValue(ConfigManager.get().petRgb());
        }
    }
}
