
package org.polyfrost.glintcolorizer.mixin;



import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.resource.model.ModelTransformations;
import net.minecraft.world.entity.item.ItemEntity;
import org.polyfrost.glintcolorizer.hook.RenderItemHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(ItemEntityRenderer.class)
public class ItemEntityRendererMixin_HandleCameraTransforms {
    @Inject(method = "render(Lnet/minecraft/world/entity/item/ItemEntity;DDDFF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/model/ModelTransformations;apply(Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V"))
    private void glintcolorizer$setCameraTransform(ItemEntity itemEntity, double d, double e, double f, float g, float h, CallbackInfo ci) {
        RenderItemHook.INSTANCE.setTransformType(ModelTransformations.Type.GROUND);
    }
}
