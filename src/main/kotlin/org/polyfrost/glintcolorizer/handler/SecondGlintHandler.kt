@file:JvmName("SecondGlintHandler")

package org.polyfrost.glintcolorizer.handler

import net.minecraft.client.Minecraft
import net.minecraft.client.render.entity.ItemRenderer
import net.minecraft.client.render.model.block.BakedModel
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.ResourceLocation
import org.polyfrost.glintcolorizer.config.GlintConfig
import org.polyfrost.glintcolorizer.config.GlintEffectOptions
import org.polyfrost.glintcolorizer.hook.RenderItemHook

fun renderEffect(renderItem : ItemRenderer, model : BakedModel, textureManager : TextureManager, glintResource : ResourceLocation) {
    val settings = RenderItemHook.activeOptions ?: GlintConfig.guiItem
    GlStateManager.pushMatrix()
    GlStateManager.depthMask(false)
    GlStateManager.depthFunc(514)
    GlStateManager.disableLighting()
    GlStateManager.blendFunc(768, 1)
    if (RenderItemHook.shouldRenderFullSlot) {
        GlStateManager.scaled(1.25, 1.25, 1.25)
        GlStateManager.translated(-0.1, -0.1, 0.0)
    }
    textureManager.bind(glintResource)
    GlStateManager.matrixMode(5890)
    glintStroke1(renderItem, model, settings)
    glintStroke2(renderItem, model, settings)
    GlStateManager.matrixMode(5888)
    GlStateManager.blendFunc(770, 771)
    GlStateManager.enableLighting()
    GlStateManager.depthFunc(515)
    GlStateManager.depthMask(true)
    textureManager.bind(TextureAtlas.BLOCKS_LOCATION)
    GlStateManager.popMatrix()
}

fun glintStroke1(renderItem : ItemRenderer, model : BakedModel, settings : GlintEffectOptions) {
    GlStateManager.pushMatrix()
    val scale = 8.0f * settings.scale
    GlStateManager.scalef(scale, scale, scale)
    val f = (scaledTime(settings) % 3000L).toFloat() / 3000.0f / 8.0f
    GlStateManager.translatef(f, 0.0f, 0.0f)
    GlStateManager.rotatef(settings.strokeRotOne, 0.0f, 0.0f, 1.0f)
    renderItem.render(model, RenderItemHook.glintColor(settings, true))
    GlStateManager.popMatrix()
}

fun glintStroke2(renderItem : ItemRenderer, model : BakedModel, settings : GlintEffectOptions) {
    GlStateManager.pushMatrix()
    val scale = 8.0f * settings.scale
    GlStateManager.scalef(scale, scale, scale)
    val f1 = (scaledTime(settings) % 4873L).toFloat() / 4873.0f / 8.0f
    GlStateManager.translatef(-f1, 0.0f, 0.0f)
    GlStateManager.rotatef(settings.strokeRotTwo, 0.0f, 0.0f, 1.0f)
    renderItem.render(model, RenderItemHook.glintColor(settings, false))
    GlStateManager.popMatrix()
}

private fun scaledTime(settings : GlintEffectOptions) : Long =
    (Minecraft.getTime() * settings.speed.toDouble()).toLong()
