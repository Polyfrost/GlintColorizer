package org.polyfrost.glintcolorizer.handler

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.item.ItemPotion
import net.minecraft.item.ItemStack
import net.minecraft.potion.Potion
import net.minecraft.util.StatCollector
import org.polyfrost.glintcolorizer.config.GlintConfig
import org.polyfrost.compose.render.RenderContext
import org.polyfrost.glintcolorizer.hook.RenderItemHook
import java.util.Objects

object PotionLetterHandler {

    private val abbreviations: Map<Int, String> = mapOf(
        Potion.moveSpeed.id to "S",
        Potion.moveSlowdown.id to "SL",
        Potion.digSpeed.id to "HA",
        Potion.digSlowdown.id to "MF",
        Potion.damageBoost.id to "ST",
        Potion.heal.id to "H",
        Potion.harm.id to "D",
        Potion.jump.id to "J",
        Potion.confusion.id to "N",
        Potion.regeneration.id to "R",
        Potion.resistance.id to "RE",
        Potion.fireResistance.id to "F",
        Potion.waterBreathing.id to "WB",
        Potion.invisibility.id to "I",
        Potion.blindness.id to "B",
        Potion.nightVision.id to "NV",
        Potion.hunger.id to "HU",
        Potion.weakness.id to "W",
        Potion.poison.id to "P",
        Potion.wither.id to "WI",
        Potion.healthBoost.id to "HB",
        Potion.absorption.id to "A",
        Potion.saturation.id to "SA",
    )

    private val labels = HashMap<Int, String>()

    val isEnabled: Boolean
        get() = GlintConfig.enabled && GlintConfig.potionLetters

    fun drawsLetter(stack: ItemStack?): Boolean = isEnabled && labelFor(stack) != null

    fun labelFor(stack: ItemStack?): String? {
        val item = stack?.item as? ItemPotion ?: return null
        val effect = item.getEffects(stack)?.firstOrNull() ?: return null
        val id = effect.potionID
        val showLevel = GlintConfig.potionLetterLevel && effect.amplifier > 0
        val key = (id shl 9) or ((effect.amplifier and 0xFF) shl 1) or (if (showLevel) 1 else 0)
        return labels.getOrPut(key) {
            val base = abbreviations[id] ?: fallbackAbbreviation(id)
            if (showLevel) base + (effect.amplifier + 1) else base
        }
    }

    private fun fallbackAbbreviation(id: Int): String {
        val potion = Potion.potionTypes.getOrNull(id) ?: return "?"
        return StatCollector.translateToLocal(potion.name).take(2).uppercase()
    }

    fun render(font: FontRenderer, stack: ItemStack?, x: Int, y: Int) {
        if (!isEnabled) return
        val label = labelFor(stack) ?: return
        val scale = GlintConfig.potionLetterScale

        GlStateManager.disableLighting()
        GlStateManager.disableDepth()
        GlStateManager.disableBlend()
        GlStateManager.pushMatrix()
        GlStateManager.translate(x + offsetX(font, label), y + offsetY(font), 0f)
        GlStateManager.scale(scale, scale, 1f)
        font.drawStringWithShadow(label, 0f, 0f, color(stack!!))
        GlStateManager.popMatrix()
        GlStateManager.color(1f, 1f, 1f, 1f)
        GlStateManager.enableLighting()
        GlStateManager.enableDepth()
    }

    fun render(ctx: RenderContext, stack: ItemStack, x: Float, y: Float, size: Float) {
        if (!isEnabled) return
        val label = labelFor(stack) ?: return
        val font = Minecraft.getMinecraft().fontRendererObj
        val unit = size / 16f
        ctx.mcText(label, x + offsetX(font, label) * unit, y + offsetY(font) * unit, color(stack), true, GlintConfig.potionLetterScale * unit)
    }

    fun decorationKey(stack: ItemStack): Int {
        if (!isEnabled) return 0
        val label = labelFor(stack) ?: return 0
        return Objects.hash(label, GlintConfig.potionLetterScale, GlintConfig.potionLetterCorner, color(stack))
    }

    private fun offsetX(font: FontRenderer, label: String): Float {
        val corner = GlintConfig.potionLetterCorner
        return if (corner == 1 || corner == 3) 16f - font.getStringWidth(label) * GlintConfig.potionLetterScale else 0f
    }

    private fun offsetY(font: FontRenderer): Float {
        val scale = GlintConfig.potionLetterScale
        return if (GlintConfig.potionLetterCorner >= 2) 16f - font.FONT_HEIGHT * scale + scale else 0f
    }

    private fun color(stack: ItemStack): Int =
        if (GlintConfig.potionLetterColored) RenderItemHook.getPotionColor(stack) else 0xFFFFFFFF.toInt()
}
