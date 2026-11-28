package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.features.OrbitCameraFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Transform only the local keyboard input before vanilla applies movement physics. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Inject(method="tick",at=@At("TAIL"))
    private void hs$cameraRelativeMovement(CallbackInfo ci){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player!=null && mc.player.input==(Object)this)
            moveVector=OrbitCameraFeature.movement(mc,moveVector);
    }
}
