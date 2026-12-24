package org.polyfrost.glintcolorizer.mixin;

import net.minecraft.client.render.entity.layer.AbstractArmorLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.world.entity.LivingEntity;
import org.polyfrost.glintcolorizer.config.GlintConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = AbstractArmorLayer.class,
        priority = Integer.MIN_VALUE
)
public abstract class LayerArmorBaseMixin<T extends Model> implements EntityRenderLayer<LivingEntity> {

    @Inject(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "HEAD"
            ),
            cancellable = true
    )
    private void glintColorizer$disableGlint(LivingEntity entity, T model, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch, float scale, CallbackInfo ci) {
        if (GlintConfig.INSTANCE.getArmorGlintToggle() && GlintConfig.INSTANCE.getEnabled()) {
            ci.cancel();
        }
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/GlStateManager;color4f(FFFF)V"
            ),
            index = 0
    )
    private float glintColorizer$modifyArmorRed(float red) {
        return GlintConfig.INSTANCE.getEnabled() ? GlintConfig.INSTANCE.getArmorColor().getRedF() : red;
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/GlStateManager;color4f(FFFF)V"
            ),
            index = 1
    )
    private float glintColorizer$modifyArmorGreen(float green) {
        return GlintConfig.INSTANCE.getEnabled() ? GlintConfig.INSTANCE.getArmorColor().getGreenF() : green;
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/platform/GlStateManager;color4f(FFFF)V"
            ),
            index = 2
    )
    private float glintColorizer$modifyArmorBlue(float blue) {
        return GlintConfig.INSTANCE.getEnabled() ? GlintConfig.INSTANCE.getArmorColor().getBlueF() : blue;
    }

}
