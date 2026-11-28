package dev.hs.eyeutils.mixin;
import dev.hs.eyeutils.hud.FoodTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
@Mixin(ItemStack.class)
public abstract class FoodTooltipMixin {
    @Inject(method="getTooltipLines",at=@At("RETURN"),require=0)
    private void heu$food(Item.TooltipContext context,Player player,TooltipFlag type,CallbackInfoReturnable<List<Component>> ci){FoodTooltip.append((ItemStack)(Object)this,type,ci.getReturnValue());}
}
