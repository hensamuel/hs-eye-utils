package dev.hs.eyeutils.hud;

import dev.hs.eyeutils.compat.ModCompat;
import dev.hs.eyeutils.config.ConfigManager;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import java.util.List;

/** Food tooltip marker approach adapted from squeek502/AppleSkin (Unlicense). */
public final class FoodTooltip {
    private static final Identifier ATLAS=Identifier.fromNamespaceAndPath("hs_eye_utils","textures/gui/appleskin_icons.png");
    private FoodTooltip(){}
    public static void append(ItemStack stack,TooltipFlag flag,List<Component> lines){
        if(!ModCompat.POLICY.food()||!ConfigManager.get().hud.showFoodTooltip||stack.isEmpty()||lines==null)return;
        if(!flag.isCreative()&&stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY,TooltipDisplay.DEFAULT).hideTooltip())return;
        var food=stack.get(DataComponents.FOOD);if(food==null||!Float.isFinite(food.saturation()))return;
        try{lines.add(new Marker(new Overlay(food.nutrition(),food.saturation())));}catch(UnsupportedOperationException ignored){}
    }
    public record Marker(Overlay overlay) implements Component,FormattedCharSequence {
        @Override public Style getStyle(){return Style.EMPTY;}
        @Override public ComponentContents getContents(){return PlainTextContents.EMPTY;}
        @Override public List<Component> getSiblings(){return List.of();}
        @Override public FormattedCharSequence getVisualOrderText(){return this;}
        @Override public boolean accept(FormattedCharSink visitor){return true;}
    }
    public record Overlay(int hunger,float saturation) implements ClientTooltipComponent {
        @Override public int getHeight(Font font){return 22;}
        @Override public int getWidth(Font font){return Math.max(90,Math.max(hunger>20?100+font.width("×"+hunger):0,(Math.abs(saturation)>20||saturation<=0)?72+font.width("×"+saturation):0));}
        @Override public void extractImage(Font font,int x,int y,int width,int height,GuiGraphicsExtractor g){
            int h=Math.min(10,(int)Math.ceil(Math.max(0,hunger)/2d));
            for(int i=0;i<h;i++){int px=x+(h-1-i)*9;g.blitSprite(RenderPipelines.GUI_TEXTURED,Identifier.withDefaultNamespace(hunger-i*2>=2?"hud/food_full":"hud/food_half"),px,y,9,9);}
            if(hunger>20||hunger<=0)g.text(font,"×"+hunger,x+(hunger>20?92:10),y,0xFFFFFFFF,true);
            float amount=Math.abs(saturation);int n=Math.min(10,Math.max(1,(int)Math.ceil(amount/2d)));
            for(int i=0;i<n;i++){float f=(amount-i*2)/2;int u=f>=1?21:f>.5?14:f>.25?7:f>0?0:28;g.blit(RenderPipelines.GUI_TEXTURED,ATLAS,x+(n-1-i)*7,y+11,u,saturation>=0?27:34,7,7,256,256,0xFFFFFFFF);}
            if(amount>20||saturation<=0)g.text(font,"×"+saturation,x+Math.min(70,n*7+2),y+10,0xFFFFFFFF,true);
        }
    }
}
