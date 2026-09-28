package foo.starred.updater.ui.elements

import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.animation.interpolator.easing.impl.EaseOutEasingInterpolator
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.snowbird.utils.brighten
import foo.starred.updater.ui.core.Catppuccin
import kotlin.time.Duration.Companion.milliseconds

internal class UpdateUISwitch(
    initial: Boolean = false,
    private val block: (Boolean) -> Unit = {}
) : RoundedRectanglePrimitive() {
    private var active: Boolean = initial

    private val knob = roundedRectangle {
        position = FixedPositionConstraint(2f, 2f)
        size = FixedSizeConstraint(10f, 10f)
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(Catppuccin.Mocha.Text.argb)
        offset = if (initial) CascadeGeometricOffset(14f, 0f) else CascadeGeometricOffset.ZERO
        interact = false
    }

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
        size = FixedSizeConstraint(28f, 14f)
        radius = CascadeGeometricRadius(4f)
        color = CascadeGeometricColor(if (active) Catppuccin.Mocha.Lavender.argb.brighten(0.75f) else Catppuccin.Mocha.Surface0.argb)

        effect(OutlineEffect {
            color = CascadeGeometricColor(Catppuccin.Mocha.Surface1.argb)
            inset = false
        })

        on<MouseEvent.Press> {
            cancel()

            set(!active)
            block(active)
        }

        on<MouseEvent.Move.Enter> {
            if (active) return@on

            animate(150.milliseconds) {
                ::color to CascadeGeometricColor(Catppuccin.Mocha.Surface1.argb)
            }
        }

        on<MouseEvent.Move.Exit> {
            if (active) return@on

            animate(150.milliseconds) {
                ::color to CascadeGeometricColor(Catppuccin.Mocha.Surface0.argb)
            }
        }

        adopt(knob)
    }

    fun set(state: Boolean, animated: Boolean = true) {
        if (active == state) return
        active = state

        val color1 = CascadeGeometricColor(if (active) Catppuccin.Mocha.Lavender.argb.brighten(0.75f) else Catppuccin.Mocha.Surface0.argb)
        val offset1 = if (active) CascadeGeometricOffset(14f, 0f) else CascadeGeometricOffset.ZERO

        if (animated) {
            animate(250.milliseconds, EaseOutEasingInterpolator) {
                ::color to color1
            }

            knob.animate(250.milliseconds, EaseOutEasingInterpolator) {
                ::offset to offset1
            }

            return
        }

        color = color1
        knob.offset = offset1
    }

    companion object {
        inline fun switch(block: UpdateUISwitch.() -> Unit): UpdateUISwitch {
            return UpdateUISwitch().apply(block)
        }
    }
}
