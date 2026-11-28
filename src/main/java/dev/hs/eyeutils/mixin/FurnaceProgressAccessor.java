package dev.hs.eyeutils.mixin;

import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface FurnaceProgressAccessor {
    @Accessor("cookingTimer") int heu$cookingTimer();
    @Accessor("cookingTotalTime") int heu$cookingTotalTime();
}
