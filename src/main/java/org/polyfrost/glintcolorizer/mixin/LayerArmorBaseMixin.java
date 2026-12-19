package org.polyfrost.glintcolorizer.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.render.entity.layer.AbstractArmorLayer;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.model.Model;
import net.minecraft.world.entity.LivingEntity;
import org.polyfrost.glintcolorizer.config.GlintConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(
        value = AbstractArmorLayer.class,
        priority = Integer.MIN_VALUE
)
public abstract class LayerArmorBaseMixin<T extends Model> implements EntityRenderLayer<LivingEntity> {

    @WrapMethod(
            method = "renderEnchantmentGlint"
    )
    private void glintColorizer$inline$disableGlint(LivingEntity entity, T model, float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch, float scale, Operation<Void> original) {
        if (GlintConfig.INSTANCE.getArmorGlintToggle() && GlintConfig.INSTANCE.getEnabled()) {
            return;
        }
        original.call(entity, model, limbAngle, limbDistance, tickDelta, age, headYaw, headPitch, scale);
    }

    @ModifyArg(
            method = "renderEnchantmentGlint",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"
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
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"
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
                    target = "Lnet/minecraft/client/render/platform/GlStateManager;color4f(FFFF)V"
            ),
            index = 2
    )
    private float glintColorizer$modifyArmorBlue(float blue) {
        return GlintConfig.INSTANCE.getEnabled() ? GlintConfig.INSTANCE.getArmorColor().getBlueF() : blue;
    }

}
