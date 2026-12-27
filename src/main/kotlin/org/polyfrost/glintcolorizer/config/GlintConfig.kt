package org.polyfrost.glintcolorizer.config

import org.apache.logging.log4j.LogManager
import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.Config
import org.polyfrost.oneconfig.api.config.v1.Properties
import org.polyfrost.oneconfig.api.config.v1.Property
import org.polyfrost.oneconfig.api.config.v1.Tree
import org.polyfrost.oneconfig.api.config.v1.annotations.Accordion
import org.polyfrost.oneconfig.api.config.v1.annotations.Button
import org.polyfrost.oneconfig.api.config.v1.annotations.Checkbox
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch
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

    @Switch(title = "glintcolorizer.config.enabled")
    var enabled = true

    @Button(
        title = "glintcolorizer.config.reset-shiny-pots",
        category = "glintcolorizer.config.category.global",
        text = "glintcolorizer.config.reset-shiny-pots.text",
        description = "glintcolorizer.config.reset-shiny-pots.description"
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
        title = "glintcolorizer.config.global-color",
        category = "glintcolorizer.config.category.global",
        subcategory = "glintcolorizer.config.subcategory.configuration",
        description = "glintcolorizer.config.global-color.description"
    )
    var globalColor = PolyColor(DEFAULT_COLOR)

    @Button(
        title = "glintcolorizer.config.apply-colors",
        category = "glintcolorizer.config.category.global",
        subcategory = "glintcolorizer.config.subcategory.configuration",
        text = "glintcolorizer.config.apply-colors.text",
        description = "glintcolorizer.config.apply-colors.description"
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
        title = "glintcolorizer.config.old-glint",
        category = "glintcolorizer.config.category.global",
        subcategory = "glintcolorizer.config.subcategory.configuration",
        text = "glintcolorizer.config.old-glint.text",
        description = "glintcolorizer.config.old-glint.description"
    )
    fun oldGlint() {
        heldItem.glintColor.argb = OLD_GLINT_COLOR
        droppedItem.glintColor.argb = OLD_GLINT_COLOR
        framedItem.glintColor.argb = OLD_GLINT_COLOR
        shinyPots.glintColor.argb = OLD_GLINT_COLOR
        refreshOptions()
    }

    private fun PolyColor.copyFrom(other: PolyColor) {
        argb = other.rawArgb
        chroma = other.chroma
        chromaSpeed = other.chromaSpeed
    }

    @Accordion(
        title = "glintcolorizer.config.held-item",
        category = "glintcolorizer.config.category.held-item"
    )
    var heldItem = GlintEffectOptions()

    @Accordion(
        title = "glintcolorizer.config.gui-item",
        category = "glintcolorizer.config.category.gui-item"
    )
    var guiItem = GlintEffectOptions()

    @Accordion(
        title = "glintcolorizer.config.dropped-item",
        category = "glintcolorizer.config.category.dropped-item"
    )
    var droppedItem = GlintEffectOptions()

    @Accordion(
        title = "glintcolorizer.config.framed-item",
        category = "glintcolorizer.config.category.framed-item"
    )
    var framedItem = GlintEffectOptions()

    @Switch(
        title = "glintcolorizer.config.armor-glint-toggle",
        category = "glintcolorizer.config.category.armor",
        subcategory = "glintcolorizer.config.subcategory.color",
        description = "glintcolorizer.config.armor-glint-toggle.description"
    )
    var armorGlintToggle = false

    @Color(
        title = "glintcolorizer.config.armor-color",
        category = "glintcolorizer.config.category.armor",
        subcategory = "glintcolorizer.config.subcategory.color",
        description = "glintcolorizer.config.armor-color.description"
    )
    var armorColor = PolyColor(DEFAULT_COLOR)

    @Switch(
        title = "glintcolorizer.config.potion-glint",
        description = "glintcolorizer.config.potion-glint.description",
        category = "glintcolorizer.config.category.shiny-pots"
    )
    var potionGlint = false

    @Checkbox(
        title = "glintcolorizer.config.potion-glint-size",
        category = "glintcolorizer.config.category.shiny-pots"
    )
    var potionGlintSize = false

    @Checkbox(
        title = "glintcolorizer.config.potion-glint-foreground",
        description = "glintcolorizer.config.potion-glint-foreground.description",
        category = "glintcolorizer.config.category.shiny-pots"
    )
    var potionGlintForeground = false

    @Checkbox(
        title = "glintcolorizer.config.potion-glint-opaque",
        description = "glintcolorizer.config.potion-glint-opaque.description",
        category = "glintcolorizer.config.category.shiny-pots"
    )
    var potionGlintOpaque = false

    @Checkbox(
        title = "glintcolorizer.config.potion-glint-background",
        category = "glintcolorizer.config.category.shiny-pots",
        subcategory = "glintcolorizer.config.subcategory.color"
    )
    var potionGlintBackground = false

    @Accordion(
        title = "glintcolorizer.config.shiny-pots",
        category = "glintcolorizer.config.category.shiny-pots"
    )
    var shinyPots = GlintEffectOptions()

    @Switch(
        title = "glintcolorizer.config.potion-based-color",
        description = "glintcolorizer.config.potion-based-color.description",
        category = "glintcolorizer.config.category.shiny-pots",
        subcategory = "glintcolorizer.config.subcategory.color"
    )
    var potionBasedColor = false

    private var rebound = false

    override fun initialize(byConfigManager: Boolean) {
        super.initialize(byConfigManager)
        if (rebound) return
        rebound = true
        rebindAccordion("heldItem", heldItem)
        rebindAccordion("guiItem", guiItem)
        rebindAccordion("droppedItem", droppedItem)
        rebindAccordion("framedItem", framedItem)
        rebindAccordion("shinyPots", shinyPots)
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
                is Property<*> -> OptionWidgets.refresh(node)
                is Tree -> bumpAll(node)
            }
        }
    }
}
