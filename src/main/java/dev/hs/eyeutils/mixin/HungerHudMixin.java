package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.hud.FoodPreview;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HungerHudMixin {
    @Inject(method="extractFood",at=@At("TAIL"))
    private void hs$foodPreview(GuiGraphicsExtractor graphics,Player player,int y,int right,CallbackInfo ci) {
        FoodPreview.draw(graphics,player,y,right);
    }
}
