package org.polyfrost.glintcolorizer.mixin;




import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.model.block.BakedModel;
import net.minecraft.client.resource.model.ModelTransformations;
import net.minecraft.world.item.ItemStack;
import org.polyfrost.glintcolorizer.hook.RenderItemHook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(ItemRenderer.class)
public class ItemRendererMixin_HandleCameraTransforms {
    @Inject(method = "renderItemInHand(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/render/model/block/BakedModel;Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/model/ModelTransformations;apply(Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V"))
    private void glintcolorizer$setCameraTransform$hand(ItemStack item, BakedModel model, ModelTransformations.Type transform, CallbackInfo ci) {
        RenderItemHook.INSTANCE.setTransformType(transform);
    }

    @Inject(method = "renderGuiItemModel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/resource/model/ModelTransformations;apply(Lnet/minecraft/client/resource/model/ModelTransformations$Type;)V"))
    private void glintcolorizer$setCameraTransform$gui(ItemStack item, int x, int y, CallbackInfo ci) {
        RenderItemHook.INSTANCE.setTransformType(ModelTransformations.Type.GUI);
    }
}
