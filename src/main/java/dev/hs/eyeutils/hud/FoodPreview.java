package dev.hs.eyeutils.hud;

import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;

/** Original implementation: preview on the native hunger icons, no gameplay changes. */
public final class FoodPreview {
    private FoodPreview() {}
    // Original AppleSkin atlas by squeek502 (Unlicense), see THIRD_PARTY_NOTICES.md.
    private static final Identifier SATURATION = Identifier.fromNamespaceAndPath("hs_eye_utils", "textures/gui/appleskin_icons.png");
    public static void draw(GuiGraphicsExtractor g,Player player,int y,int right) {
        if (!ModCompat.POLICY.food()) return; // avoid competing overlays
        var cfg=ConfigManager.get().hud;
        if (!cfg.showFoodPreview && !cfg.showCurrentSaturation) return;
        var data=player.getFoodData();
        int hunger=Math.clamp(data.getFoodLevel(),0,20);
        float saturation=Math.clamp(data.getSaturationLevel(),0,hunger);
        FoodProperties food=player.getMainHandItem().get(DataComponents.FOOD);
        if(food==null) food=player.getOffhandItem().get(DataComponents.FOOD);
        int target=hunger; float targetSat=saturation;
        if(cfg.showFoodPreview && food!=null) {
            target=Math.min(20,hunger+food.nutrition());
            targetSat=Math.min(target,saturation+food.saturation());
        }
        float pulse=cfg.animateFoodPreview ? (float)(.35+.35*(.5+.5*Math.sin(System.nanoTime()/320_000_000.0))) : .7f;
        boolean poisoned=player.hasEffect(MobEffects.HUNGER);
        for(int i=0;i<10;i++) {
            int x=right-i*8-9;
            int old=Math.clamp(hunger-i*2,0,2), next=Math.clamp(target-i*2,0,2);
            if(next>old) {
                String name="hud/food_"+(next==2?"full":"half")+(poisoned?"_hunger":"");
                g.blitSprite(RenderPipelines.GUI_TEXTURED,Identifier.withDefaultNamespace(name),x,y,9,9,((int)(255*pulse)<<24)|0xFFFFFF);
            }
            // Use AppleSkin's four saturation sprites, from one quarter to a full icon.
            float current=Math.clamp(saturation-i*2,0,2);
            float future=Math.clamp(targetSat-i*2,0,2);
            if (future > current && (!cfg.showCurrentSaturation || spriteIndex(future) != spriteIndex(current)))
                saturation(g,x,y,future,((int)(255*pulse)<<24)|0xFFFFFF);
            if (cfg.showCurrentSaturation && current > 0)
                saturation(g,x,y,current,0xFFFFFFFF);
        }
    }
    private static int spriteIndex(float amount) {
        if (amount <= 0) return -1;
        return Math.min(3, (int)Math.ceil(amount * 2) - 1);
    }
    private static void saturation(GuiGraphicsExtractor g,int x,int y,float amount,int color) {
        int index=spriteIndex(amount);
        if (index>=0) g.blit(RenderPipelines.GUI_TEXTURED,SATURATION,x,y,index*9,0,9,9,256,256,color);
    }
}
