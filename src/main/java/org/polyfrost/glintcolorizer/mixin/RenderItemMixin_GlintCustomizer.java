package org.polyfrost.glintcolorizer.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.polyfrost.glintcolorizer.config.GlintEffectOptions;
import org.polyfrost.glintcolorizer.config.GlintConfig;
import org.polyfrost.glintcolorizer.hook.RenderItemHook;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.model.block.BakedModel;
import net.minecraft.client.render.platform.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ItemRenderer.class)
public class RenderItemMixin_GlintCustomizer {

    @WrapMethod(
            method = "renderEnchantmentGlint"
    )
    private void glintColorizer$isolateMatrix(BakedModel model, Operation<Void> original) {
        if (!RenderItemHook.INSTANCE.getShouldRenderFullSlot()) {
            original.call(model);
            return;
        }
        GlStateManager.pushMatrix();
        try {
            original.call(model);
        } finally {
            GlStateManager.popMatrix();
        }
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;scalef(FFF)V"
            ),
            index = 0
    )
    private float glintColorizer$modifyScaleX(float scale) {
        return glintColorizer$getModifiedScale(scale);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;scalef(FFF)V"
            ),
            index = 1
    )
    private float glintColorizer$modifyScaleY(float scale) {
        return glintColorizer$getModifiedScale(scale);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;scalef(FFF)V"
            ),
            index = 2
    )
    private float glintColorizer$modifyScaleZ(float scale) {
        return glintColorizer$getModifiedScale(scale);
    }

    @ModifyExpressionValue(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;getTime()J"
            )
    )
    private long glintColorizer$modifySpeed(long time) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return time; }
        GlintEffectOptions settings = RenderItemHook.INSTANCE.getActiveOptions();
        if (settings == null) { return time; }
        return (long) (time * (double) settings.getSpeed());
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;rotatef(FFFF)V",
                    ordinal = 0
            ),
            index = 0
    )
    private float glintColorizer$modifyRotation(float angle) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return angle; }
        return glintColorizer$getModifiedRotation(angle , true);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;rotatef(FFFF)V",
                    ordinal = 1
            ),
            index = 0
    )
    private float glintColorizer$modifyRotation2(float angle) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return angle; }
        return glintColorizer$getModifiedRotation(angle, false);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemRenderer;render(Lnet/minecraft/client/render/model/block/BakedModel;I)V",
                    ordinal = 0
            ),
            index = 1
    )
    private int glintColorizer$modifyColor1(int color) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return color; }
        return glintColorizer$getModifiedColor(color, true);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemRenderer;render(Lnet/minecraft/client/render/model/block/BakedModel;I)V",
                    ordinal = 1
            ),
            index = 1
    )
    private int glintColorizer$modifyColor2(int color) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return color; }
        return glintColorizer$getModifiedColor(color, false);
    }

    @Unique
    private int glintColorizer$getModifiedColor(int color, boolean isFirstStroke) {
        GlintEffectOptions settings = RenderItemHook.INSTANCE.getActiveOptions();
        if (settings == null) { return color; }
        return RenderItemHook.INSTANCE.glintColor(settings, isFirstStroke);
    }

    @Unique
    private float glintColorizer$getModifiedRotation(float defaultRot, boolean isFirstStroke) {
        GlintEffectOptions settings = RenderItemHook.INSTANCE.getActiveOptions();
        if (settings == null) { return defaultRot; }
        return isFirstStroke ? settings.getStrokeRotOne() : settings.getStrokeRotTwo();
    }

    @Unique
    private float glintColorizer$getModifiedScale(float originalScale) {
        if (!GlintConfig.INSTANCE.getEnabled()) { return originalScale; }
        GlintEffectOptions settings = RenderItemHook.INSTANCE.getActiveOptions();
        if (settings == null) { return originalScale; }
        return settings.getScale() * originalScale;
    }

}
