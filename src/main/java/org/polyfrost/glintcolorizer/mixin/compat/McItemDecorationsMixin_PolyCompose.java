package org.polyfrost.glintcolorizer.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.item.ItemStack;
import org.polyfrost.compose.render.RenderContext;
import org.polyfrost.glintcolorizer.handler.PotionLetterHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.polyfrost.compose.minecraft.mc.McItemDecorations", remap = false)
public class McItemDecorationsMixin_PolyCompose {

    @Inject(method = "draw", at = @At("TAIL"), require = 0)
    private void glintColorizer$drawPotionLetter(RenderContext ctx, ItemStack stack, float x, float y, float size, String countOverride, CallbackInfo ci) {
        PotionLetterHandler.INSTANCE.render(ctx, stack, x, y, size);
    }

    @ModifyReturnValue(method = "key", at = @At("RETURN"), require = 0)
    private long glintColorizer$potionLetterKey(long original, ItemStack stack) {
        return original * 31 + PotionLetterHandler.INSTANCE.decorationKey(stack);
    }

}
