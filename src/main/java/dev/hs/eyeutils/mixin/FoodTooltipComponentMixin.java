package dev.hs.eyeutils.mixin;
import dev.hs.eyeutils.hud.FoodTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ClientTooltipComponent.class)
public interface FoodTooltipComponentMixin {
    @Inject(method="create(Lnet/minecraft/util/FormattedCharSequence;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",at=@At("HEAD"),cancellable=true,require=0)
    private static void heu$create(FormattedCharSequence text,CallbackInfoReturnable<ClientTooltipComponent> ci){if(text instanceof FoodTooltip.Marker marker)ci.setReturnValue(marker.overlay());}
}
