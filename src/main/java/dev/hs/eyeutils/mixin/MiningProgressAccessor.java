package dev.hs.eyeutils.mixin;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MultiPlayerGameMode.class)
public interface MiningProgressAccessor {
    @Accessor("destroyBlockPos") BlockPos heu$destroyBlockPos();
    @Accessor("destroyProgress") float heu$destroyProgress();
}
