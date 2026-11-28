package dev.hs.eyeutils.mixin;

import dev.hs.eyeutils.features.FreeCameraFeature;
import dev.hs.eyeutils.features.OrbitCameraFeature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep the movement vector and directional input flags consistent after camera remapping. */
@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin extends ClientInput {
    @Inject(method="tick",at=@At("TAIL"))
    private void hs$cameraRelativeMovement(CallbackInfo ci){
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null || mc.player.input!=(Object)this || mc.gui.screen()!=null)return;
        boolean orbit=OrbitCameraFeature.active(mc);
        boolean fixed=FreeCameraFeature.active(mc);
        if(!orbit&&!fixed){
            OrbitCameraFeature.movement(mc,moveVector); // clear transient movement state
            return;
        }
        Vec2 original=moveVector;
        Vec2 adjusted=orbit?OrbitCameraFeature.movement(mc,original):FreeCameraFeature.movement(mc,original);
        if(adjusted==original)return;
        moveVector=adjusted;
        // Vanilla also reads the digital directions (e.g. movement/sprint bookkeeping).
        // Do not leave A/D pressed in this record when the vector has been rotated forward.
        keyPresses=new Input(adjusted.y>1e-4,adjusted.y< -1e-4,adjusted.x>1e-4,adjusted.x< -1e-4,
                keyPresses.jump(),keyPresses.shift(),keyPresses.sprint());
    }
}
