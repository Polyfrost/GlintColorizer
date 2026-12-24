package org.polyfrost.glintcolorizer.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.polyfrost.glintcolorizer.config.GlintConfig;
import org.polyfrost.glintcolorizer.handler.SecondGlintHandler;
import org.polyfrost.glintcolorizer.hook.RenderItemHook;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.model.block.BakedModel;
import com.mojang.blaze3d.platform.GlStateManager;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemRenderer.class)
public abstract class RenderItemMixin_ShinyEffect {

    @Shadow
    protected abstract void renderEnchantmentGlint(BakedModel model);
    @Shadow
    @Final
    private static ResourceLocation ENCHANTMENT_GLINT_LOCATION;
    @Shadow
    @Final
    private TextureManager textureManager;

    @Unique
    private boolean glintColorizer$behindItem;

    @Inject(
            method = "renderItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;)V",
            at = @At(
                "HEAD"
            )
    )
    private void glintColorizer$setItemRendering(@Nullable ItemStack stack, BakedModel model, CallbackInfo ci) {
        RenderItemHook.INSTANCE.setItemStack(stack);
    }

    @WrapWithCondition(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/GlStateManager;depthFunc(I)V"
            )
    )
    private boolean glintColorizer$disableDepthFunc(int factor) {
        return RenderItemHook.INSTANCE.shouldSkipGlintRendering();
    }

    @Inject(
            method = "renderItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemRenderer;render(Lnet/minecraft/client/render/model/block/BakedModel;Lnet/minecraft/world/item/ItemStack;)V"
            )
    )
    private void glintColorizer$onRenderModel(ItemStack stack, BakedModel model, CallbackInfo ci) {
        if (RenderItemHook.INSTANCE.isShinyEffectActive() && glintColorizer$isValidItem()) {
            glintColorizer$behindItem = true;
            try {
                renderEnchantmentGlint(model);
            } finally {
                glintColorizer$behindItem = false;
            }
        }
    }

    @WrapOperation(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/GlStateManager;blendFunc(II)V",
                    ordinal = 0
            )
    )
    private void glintColorizer$opaqueShinyEffect(int source, int destination, Operation<Void> original) {
        if (glintColorizer$behindItem && GlintConfig.INSTANCE.getPotionGlintOpaque()) {
            original.call(1, 0);
        } else {
            original.call(source, destination);
        }
    }

    @Inject(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemRenderer;render(Lnet/minecraft/client/render/model/block/BakedModel;I)V",
                    ordinal = 1
            )
    )
    private void glintColorizer$additiveSecondStroke(BakedModel model, CallbackInfo ci) {
        if (glintColorizer$behindItem && GlintConfig.INSTANCE.getPotionGlintOpaque()) {
            GlStateManager.blendFunc(768, 1);
        }
    }

    @Inject(
            method = "renderItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/entity/ItemRenderer;render(Lnet/minecraft/client/render/model/block/BakedModel;Lnet/minecraft/world/item/ItemStack;)V",
                    shift = At.Shift.AFTER
            )
    )
    private void glintColorizer$onRenderModel2(ItemStack stack, BakedModel model, CallbackInfo ci) {
        if (!RenderItemHook.INSTANCE.isPotionGlintEnabled()) { return; }
        if (!GlintConfig.INSTANCE.getPotionGlintForeground() && glintColorizer$isValidItem()) {
            ItemRenderer instance = (ItemRenderer) (Object) this;
            SecondGlintHandler.renderEffect(instance, model, textureManager, ENCHANTMENT_GLINT_LOCATION);
        }
    }

    @WrapOperation(
            method = "renderItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;hasEnchantmentGlint()Z"
            )
    )
    private boolean glintColorizer$disableRenderEffect(ItemStack instance, Operation<Boolean> original) {
        if (RenderItemHook.INSTANCE.isShinyEffectActive() && glintColorizer$isValidItem()) { return false; }
        return instance.getItem() != null && original.call(instance);
    }

    @Inject(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/texture/TextureManager;bind(Lnet/minecraft/resources/ResourceLocation;)V",
                    ordinal = 0
            )
    )
    private void glintColorizer$fullSlotSize(BakedModel model, CallbackInfo ci) {
        if (!RenderItemHook.INSTANCE.getShouldRenderFullSlot()) { return; }
        GlStateManager.scaled(1.25, 1.25, 1.25);
        GlStateManager.translated(-0.1, -0.1, 0.0);
    }

    @Unique
    private boolean glintColorizer$isValidItem() {
        return RenderItemHook.INSTANCE.isRenderingInGUI() && RenderItemHook.INSTANCE.isPotionItem();
    }

}
