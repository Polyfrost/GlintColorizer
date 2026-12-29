package org.polyfrost.glintcolorizer.hook

import net.minecraft.client.resource.model.ModelTransformations
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.item.PotionItem
import org.polyfrost.glintcolorizer.config.GlintConfig
import org.polyfrost.glintcolorizer.config.GlintEffectOptions
import java.util.EnumSet

object RenderItemHook {

    var itemStack: ItemStack? = null
        set(value) {
            field = value
            potionItem = null
        }

    // drawing one glint asks this many times, and every answer parses the stack's custom effects
    private var potionItem: Boolean? = null

    var transformType: ModelTransformations.Type? = null

    private val playerTransforms: EnumSet<ModelTransformations.Type?> = EnumSet.of(
        ModelTransformations.Type.FIRST_PERSON,
        ModelTransformations.Type.THIRD_PERSON
    )

    private val potionColors = HashMap<Int, Int>()

    fun shouldSkipGlintRendering(): Boolean {
        return !isPotionGlintEnabled || !isRenderingInGUI || !isPotionItem
    }

    val isPotionGlintEnabled: Boolean
        get() = GlintConfig.potionGlint && GlintConfig.enabled

    val isPotionItem: Boolean
        get() = potionItem ?: hasPotionEffects(itemStack).also { potionItem = it }

    fun hasPotionEffects(stack: ItemStack?): Boolean =
        stack != null && (stack.item as? PotionItem)?.getPotionEffects(stack)?.isNotEmpty() == true

    val isShinyEffectActive: Boolean
        get() = isPotionGlintEnabled

    fun drawsShinyEffect(stack: ItemStack?): Boolean =
        (isShinyEffectActive || GlintConfig.enabled && GlintConfig.potionBasedColor) && hasPotionEffects(stack)

    fun beginGuiBatch() {
        transformType = ModelTransformations.Type.GUI
        itemStack = null
    }

    fun colorOr(fallback: Int, isFirstStroke: Boolean): Int {
        if (!GlintConfig.enabled) return fallback
        val color = glintColor(activeOptions ?: return fallback, isFirstStroke)
        return if (color == GlintConfig.DEFAULT_COLOR) fallback else color
    }

    fun armorColorOr(fallback: Int): Int {
        val color = GlintConfig.armorColor.argb
        return if (!GlintConfig.enabled || color == GlintConfig.DEFAULT_COLOR) fallback else color
    }

    val isRenderingHeld: Boolean
        get() = playerTransforms.contains(transformType)

    val isRenderingInGUI: Boolean
        get() = transformType == ModelTransformations.Type.GUI

    val isRenderingDropped: Boolean
        get() = transformType == ModelTransformations.Type.GROUND

    val isRenderingFramed: Boolean
        get() = transformType == ModelTransformations.Type.FIXED

    val isShinyPotion: Boolean
        get() = GlintConfig.enabled && GlintConfig.potionGlintBackground && isRenderingInGUI && isPotionItem

    val isPotionColorBased: Boolean
        get() = GlintConfig.enabled && GlintConfig.potionBasedColor && isRenderingInGUI && isPotionItem

    val shouldRenderFullSlot: Boolean
        get() = isPotionGlintEnabled && GlintConfig.potionGlintSize && isRenderingInGUI && isPotionItem

    val activeOptions: GlintEffectOptions?
        get() = when {
            isRenderingHeld -> GlintConfig.heldItem
            isRenderingInGUI -> if (isShinyPotion) GlintConfig.shinyPots else GlintConfig.guiItem
            isRenderingDropped -> GlintConfig.droppedItem
            isRenderingFramed -> GlintConfig.framedItem
            else -> null
        }

    fun glintColor(settings: GlintEffectOptions, isFirstStroke: Boolean): Int {
        val stack = itemStack
        if (stack != null && isPotionColorBased) {
            return getPotionColor(stack)
        }
        return strokeColor(settings, isFirstStroke)
    }

    fun strokeColor(settings: GlintEffectOptions, isFirstStroke: Boolean): Int =
        if (settings.individualStrokes) {
            if (isFirstStroke) settings.strokeOneColor.argb else settings.strokeTwoColor.argb
        } else {
            settings.glintColor.argb
        }

    /**
     * <a href="https://github.com/RoccoDev/ShinyPots-1.8">Adapted from ShinyPots by RoccoDev under the LGPL-3.0 license.</a>
     */
    fun getPotionColor(stack: ItemStack): Int = potionColors.getOrPut(stack.metadata) {
        Items.POTION.getColorTint(stack, 0) or 0xFF000000.toInt()
    }
}
