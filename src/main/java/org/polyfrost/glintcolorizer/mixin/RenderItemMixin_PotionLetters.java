package org.polyfrost.glintcolorizer.mixin;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import org.polyfrost.glintcolorizer.handler.PotionLetterHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderItem.class)
public class RenderItemMixin_PotionLetters {

    @Inject(
            method = "renderItemOverlayIntoGUI",
            at = @At("TAIL")
    )
    private void glintColorizer$drawPotionLetter(FontRenderer font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        PotionLetterHandler.INSTANCE.render(font, stack, x, y);
    }

}
