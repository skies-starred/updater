package foo.starred.updater.ui.elements

import foo.starred.cascade.animation.data.AnimatableColor.Companion.animateColor
import foo.starred.cascade.animation.data.AnimatableFloat
import foo.starred.cascade.animation.enums.CascadeAnimations
import foo.starred.cascade.constraints.base.IPositionConstraint
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.snowbird.utils.brighten
import foo.starred.updater.ui.core.Catppuccin

internal class UpdateUISwitch(
    initial: Boolean = false,
    private val onToggle: (Boolean) -> Unit = {}
) : RoundedRectanglePrimitive() {
    private val knob = AnimatableFloat(if (initial) 16f else 2f)
    private var active: Boolean = initial

    init {
        position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER, 0f, 0f)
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
            onToggle(active)
        }

        on<MouseEvent.Move.Enter> {
            if (active) return@on
            animateColor(CascadeGeometricColor(Catppuccin.Mocha.Surface1.argb), 0.15f)
        }

        on<MouseEvent.Move.Exit> {
            if (active) return@on
            animateColor(CascadeGeometricColor(Catppuccin.Mocha.Surface0.argb), 0.15f)
        }

        adopt(roundedRectangle {
            position = object : IPositionConstraint {
                override fun x(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float = parent.x + knob.value
                override fun y(element: IPrimitiveElement<*>, parent: IPrimitiveElement<*>): Float = parent.y + 2f
            }
            size = FixedSizeConstraint(10f, 10f)
            radius = CascadeGeometricRadius(4f)
            color = CascadeGeometricColor(Catppuccin.Mocha.Text.argb)
            interact = false
        })
    }

    fun set(state: Boolean, animated: Boolean = true) {
        if (active == state) return
        active = state

        if (animated) {
            animateColor(CascadeGeometricColor(if (active) Catppuccin.Mocha.Lavender.argb.brighten(0.75f) else Catppuccin.Mocha.Surface0.argb), 0.25f, CascadeAnimations.EASE_OUT)
            val manager = root.animations
            if (manager != null) knob.animate(manager, if (active) 16f else 2f, 0.25f, CascadeAnimations.EASE_OUT) else knob.snap(if (active) 16f else 2f)
            return
        }

        color = CascadeGeometricColor(if (active) Catppuccin.Mocha.Lavender.argb.brighten(0.75f) else Catppuccin.Mocha.Surface0.argb)
        knob.snap(if (active) 16f else 2f)
    }

    companion object {
        inline fun switch(block: UpdateUISwitch.() -> Unit): UpdateUISwitch {
            return UpdateUISwitch().apply(block)
        }
    }
}
