package org.polyfrost.glintcolorizer.config

import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.addDependency
import org.polyfrost.oneconfig.api.config.v1.annotations.Accordion
import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.Checkbox
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
import org.polyfrost.oneconfig.api.config.v1.disableAllUnless
import org.polyfrost.oneconfig.api.config.v1.showWhen
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.OptionWidgets

object GlintConfig : Config(
    "glintcolorizer.json",
    "/assets/glintcolorizer/glintcolorizer_dark.svg",
    "GlintColorizer",
    Category.VISUALS
) {
    const val DEFAULT_COLOR = -8372020
    const val OLD_GLINT_COLOR = -10407781

    private val LOGGER = LogManager.getLogger("GlintColorizer")

    @Switch(title = "Enabled")
    var enabled = true

    @Button(
        title = "Reset ALL Shiny Pots Settings",
        category = "Global",
        text = "Reset",
        description = "Resets ALL custom shiny pots settings."
    )
    fun resetShinyPots() {
        potionGlint = false
        potionGlintSize = false
        potionGlintBackground = false
        potionBasedColor = false
        potionGlintForeground = false
        potionGlintOpaque = false
        shinyPots.reset()
        refreshOptions()
    }

    @Color(
        title = "Global Glint Color",
        category = "Global",
        subcategory = "Configuration",
        description = "Modifies the color of the enchantment glint."
    )
    var globalColor = PolyColor(DEFAULT_COLOR)

    @Button(
        title = "Apply Global Glint Color",
        category = "Global",
        subcategory = "Configuration",
        text = "Apply",
        description = "Applies your global glint color. Resets ALL custom colors."
    )
    fun applyColors() {
        heldItem.glintColor.copyFrom(globalColor)
        guiItem.glintColor.copyFrom(globalColor)
        droppedItem.glintColor.copyFrom(globalColor)
        framedItem.glintColor.copyFrom(globalColor)
        shinyPots.glintColor.copyFrom(globalColor)
        armorColor.copyFrom(globalColor)

        heldItem.individualStrokes = false
        guiItem.individualStrokes = false
        droppedItem.individualStrokes = false
        framedItem.individualStrokes = false
        shinyPots.individualStrokes = false
        refreshOptions()
    }

    @Button(
        title = "1.7 Glint Color",
        category = "Global",
        subcategory = "Configuration",
        text = "Apply",
        description = "Applies the 1.7 glint color to held, dropped, and framed items and Shiny Pots, and turns off their chroma. GUI and armor colors stay as they are."
    )
    fun oldGlint() {
        for (options in arrayOf(heldItem, droppedItem, framedItem, shinyPots)) {
            options.glintColor.argb = OLD_GLINT_COLOR
            options.glintColor.chroma = false
        }
        refreshOptions()
    }

    private fun PolyColor.copyFrom(other: PolyColor) {
        argb = other.rawArgb
        chroma = other.chroma
        chromaSpeed = other.chromaSpeed
    }

    @Accordion(
        title = "Held Item",
        category = "Held Item"
    )
    var heldItem = GlintEffectOptions()

    @Accordion(
        title = "GUI Item",
        category = "GUI Item"
    )
    var guiItem = GlintEffectOptions()

    @Accordion(
        title = "Dropped Item",
        category = "Dropped Item"
    )
    var droppedItem = GlintEffectOptions()

    @Accordion(
        title = "Framed Item",
        category = "Framed Item"
    )
    var framedItem = GlintEffectOptions()

    @Switch(
        title = "Disable Armor Glint",
        category = "Armor",
        subcategory = "Color",
        description = "Disables the enchantment glint on armor."
    )
    var armorGlintToggle = false

    @Color(
        title = "Armor Glint Color",
        category = "Armor",
        subcategory = "Color",
        description = "Modifies the color of the enchantment glint."
    )
    var armorColor = PolyColor(DEFAULT_COLOR)

    @Switch(
        title = "Shiny Potions",
        description = "Warning: with Argentum installed, potions with effects are drawn outside its GUI item atlas, which may lower FPS in potion-heavy inventories.",
        category = "Shiny Pots"
    )
    var potionGlint = false

    @Checkbox(
        title = "Render Over Full Slot",
        category = "Shiny Pots"
    )
    var potionGlintSize = false

    @Checkbox(
        title = "Render Shiny Effect Only",
        description = "Disables the enchantment glint on the potion and solely renders the shiny effect.",
        category = "Shiny Pots"
    )
    var potionGlintForeground = false

    @Checkbox(
        title = "Opaque Shiny Effect",
        description = "Draws the shiny effect solid instead of adding it onto the slot, so the background cannot shift its color.",
        category = "Shiny Pots"
    )
    var potionGlintOpaque = false

    @Checkbox(
        title = "Custom Shiny Effect Color",
        category = "Shiny Pots",
        subcategory = "Color"
    )
    var potionGlintBackground = false

    @Accordion(
        title = "Shiny Pots",
        category = "Shiny Pots"
    )
    var shinyPots = GlintEffectOptions()

    @Switch(
        title = "Potion Color Based Glint",
        description = "Warning: with Argentum installed, potions with effects are drawn outside its GUI item atlas, which may lower FPS in potion-heavy inventories.",
        category = "Shiny Pots",
        subcategory = "Color"
    )
    var potionBasedColor = false

    private var rebound = false

    override fun initialize(byConfigManager: Boolean) {
        super.initialize(byConfigManager)
        if (!rebound) {
            rebound = true
            rebindAccordion("heldItem", heldItem)
            rebindAccordion("guiItem", guiItem)
            rebindAccordion("droppedItem", droppedItem)
            rebindAccordion("framedItem", framedItem)
            rebindAccordion("shinyPots", shinyPots)
        }
        getTree()?.let(::addDependencies)
    }

    private fun addDependencies(tree: Tree) {
        tree.disableAllUnless("enabled")
        tree.showWhen("armorGlintToggle", "armorColor", hide = false) { it == false }
        for (option in listOf("potionGlintSize", "potionGlintForeground", "potionGlintOpaque")) tree.addDependency(option, "potionGlint")
        tree.addDependency("shinyPots", "potionGlintBackground")
        for (accordion in listOf("heldItem", "guiItem", "droppedItem", "framedItem", "shinyPots")) {
            tree.showWhen("$accordion.individualStrokes", "$accordion.glintColor", hide = false) { it == false }
            tree.showWhen("$accordion.individualStrokes", "$accordion.strokeOneColor", "$accordion.strokeTwoColor", hide = false)
        }
        tree.showWhen(
            "potionBasedColor",
            "shinyPots.individualStrokes", "shinyPots.glintColor", "shinyPots.strokeOneColor", "shinyPots.strokeTwoColor",
            hide = false,
        ) { it == false }
    }

    private fun rebindAccordion(id: String, target: GlintEffectOptions) {
        val subTree = getTree()?.get(id) as? Tree ?: return
        for (field in GlintEffectOptions::class.java.declaredFields) {
            if (field.isSynthetic) continue
            val subTreeChild = subTree.get(field.name)
            if (subTreeChild !is Property<*>) continue
            subTree.put(Properties.field<Any>(name = subTreeChild.title as String?, description = subTreeChild.description as String?, field = field, owner = target))
        }
    }

    private fun refreshOptions() {
        runCatching {
            getTree()?.let { bumpAll(it) }
        }.onFailure {
            LOGGER.warn("Could not refresh the config UI", it)
        }
        save()
    }

    // OptionWidgets.refresh is the only way to redraw changed options in an open config screen
    @OptIn(ExperimentalOneConfigUiApi::class)
    private fun bumpAll(tree: Tree) {
        for (node in tree.map.values) {
            when (node) {
                is Property<*> -> {
                    node.revaluateDisplay()
                    OptionWidgets.refresh(node)
                }

                is Tree -> bumpAll(node)
            }
        }
    }
}
