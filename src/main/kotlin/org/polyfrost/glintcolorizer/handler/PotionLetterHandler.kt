package org.polyfrost.glintcolorizer.handler

import net.minecraft.client.gui.FontRenderer
import net.minecraft.client.renderer.GlStateManager
import net.minecraft.item.ItemPotion
import net.minecraft.item.ItemStack
import net.minecraft.potion.Potion
import net.minecraft.util.StatCollector
import org.polyfrost.glintcolorizer.config.GlintConfig
import org.polyfrost.glintcolorizer.hook.RenderItemHook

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
        val width = font.getStringWidth(label) * scale
        val height = font.FONT_HEIGHT * scale
        val corner = GlintConfig.potionLetterCorner
        val left = if (corner == 1 || corner == 3) x + 16f - width else x.toFloat()
        val top = if (corner >= 2) y + 16f - height + scale else y.toFloat()
        val color = if (GlintConfig.potionLetterColored) RenderItemHook.getPotionColor(stack!!) else 0xFFFFFFFF.toInt()

        GlStateManager.disableLighting()
        GlStateManager.disableDepth()
        GlStateManager.disableBlend()
        GlStateManager.pushMatrix()
        GlStateManager.translate(left, top, 0f)
        GlStateManager.scale(scale, scale, 1f)
        font.drawStringWithShadow(label, 0f, 0f, color)
        GlStateManager.popMatrix()
        GlStateManager.enableLighting()
        GlStateManager.enableDepth()
    }
}
