package org.polyfrost.glintcolorizer.config

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.oneconfig.api.config.v1.annotations.Color
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch

class GlintEffectOptions {
    @Switch(
        title = "glintcolorizer.config.effect.individual-strokes",
        subcategory = "glintcolorizer.config.subcategory.color"
    )
    var individualStrokes = false

    @Color(
        title = "glintcolorizer.config.effect.glint-color",
        subcategory = "glintcolorizer.config.subcategory.color",
        description = "glintcolorizer.config.effect.glint-color.description"
    )
    var glintColor = PolyColor(GlintConfig.DEFAULT_COLOR)

    @Color(
        title = "glintcolorizer.config.effect.stroke-one-color",
        subcategory = "glintcolorizer.config.subcategory.color",
        description = "glintcolorizer.config.effect.stroke-one-color.description"
    )
    var strokeOneColor = PolyColor(GlintConfig.DEFAULT_COLOR)

    @Color(
        title = "glintcolorizer.config.effect.stroke-two-color",
        subcategory = "glintcolorizer.config.subcategory.color",
        description = "glintcolorizer.config.effect.stroke-two-color.description"
    )
    var strokeTwoColor = PolyColor(GlintConfig.DEFAULT_COLOR)

    @Slider(
        title = "glintcolorizer.config.effect.speed",
        subcategory = "glintcolorizer.config.subcategory.speed",
        min = 0.1F,
        max = 10.0F
    )
    var speed = 1.0F

    @Slider(
        title = "glintcolorizer.config.effect.stroke-rot-one",
        subcategory = "glintcolorizer.config.subcategory.rotation",
        min = -180.0F,
        max = 180.0F
    )
    var strokeRotOne = -50.0F

    @Slider(
        title = "glintcolorizer.config.effect.stroke-rot-two",
        subcategory = "glintcolorizer.config.subcategory.rotation",
        min = -180.0F,
        max = 180.0F
    )
    var strokeRotTwo = 10.0F

    @Slider(
        title = "glintcolorizer.config.effect.scale",
        subcategory = "glintcolorizer.config.subcategory.scale",
        min = 0.0F,
        max = 8.0F
    )
    var scale = 1.0F

    fun reset() {
        individualStrokes = false
        resetColor(glintColor)
        resetColor(strokeOneColor)
        resetColor(strokeTwoColor)
        speed = 1.0F
        strokeRotOne = -50.0F
        strokeRotTwo = 10.0F
        scale = 1.0F
    }

    private fun resetColor(color: PolyColor) {
        color.argb = GlintConfig.DEFAULT_COLOR
        color.chroma = false
        color.chromaSpeed = 1.0F
    }
}
