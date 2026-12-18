package foo.starred.updater.ui.impl.incompatible

import com.mojang.blaze3d.platform.InputConstants
import foo.starred.cascade.animation.extension.impl.animate
import foo.starred.cascade.constraints.impl.data.PositionAlignment
import foo.starred.cascade.constraints.impl.data.PositionAnchor
import foo.starred.cascade.constraints.impl.position.AlignPositionConstraint
import foo.starred.cascade.constraints.impl.position.AnchorPositionConstraint
import foo.starred.cascade.constraints.impl.position.CenterPositionConstraint
import foo.starred.cascade.constraints.impl.position.FixedPositionConstraint
import foo.starred.cascade.constraints.impl.size.FixedSizeConstraint
import foo.starred.cascade.constraints.impl.size.MixedSizeConstraint
import foo.starred.cascade.constraints.impl.size.PercentSizeConstraint
import foo.starred.cascade.effects.impl.OutlineEffect
import foo.starred.cascade.events.impl.MouseEvent
import foo.starred.cascade.graphics.geometry.CascadeGeometricColor
import foo.starred.cascade.graphics.geometry.CascadeGeometricOffset
import foo.starred.cascade.graphics.geometry.CascadeGeometricRadius
import foo.starred.cascade.graphics.geometry.CascadeGeometricResolution
import foo.starred.cascade.primitives.base.impl.IPrimitiveElement
import foo.starred.cascade.primitives.impl.ContainerPrimitive.Companion.container
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.screen.CascadeScreen
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.updater.Main
import foo.starred.updater.logic.core.UpdaterJsonStore
import foo.starred.updater.logic.incompatible.data.IncompatibleModData
import foo.starred.updater.ui.theme.impl.catppuccin.MochaColorScheme
import net.minecraft.network.chat.Component
import kotlin.time.Duration.Companion.milliseconds

internal class IncompatibleModScreen(
    conflicts: List<IncompatibleModData> = Main.incompatible
) : CascadeScreen("Incompatible Mods", CascadeGeometricResolution.FHD.of(2f)) {
    init {
        val main = roundedRectangle {
            position = CenterPositionConstraint()
            size = FixedSizeConstraint(650f, 350f)
            color = CascadeGeometricColor(MochaColorScheme.Crust.argb)
            radius = CascadeGeometricRadius(8f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(scene)
        }

        val header = roundedRectangle {
            position = FixedPositionConstraint(0f, 0f)
            size = FixedSizeConstraint(650f, 32f)
            color = CascadeGeometricColor(MochaColorScheme.Mantle.argb)
            radius = CascadeGeometricRadius(8f, 8f, 0f, 0f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(main)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<bold><${MochaColorScheme.Red.argb}>Incompatible Mods".parse()
                textSize = 14f
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(14f, 0f)
                color = CascadeGeometricColor(MochaColorScheme.Red.argb)
            })
        }

        val left = roundedRectangle {
            position = AnchorPositionConstraint({ header }, PositionAnchor.BELOW)
            size = FixedSizeConstraint(414f, 318f)
            color = CascadeGeometricColor(MochaColorScheme.Crust.argb)
            radius = CascadeGeometricRadius(0f, 0f, 8f, 0f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(main)
        }

        val scroll = scrollable {
            position = CenterPositionConstraint()
            size = FixedSizeConstraint(398f, 302f)
            attach(left)
        }

        var last0: IPrimitiveElement<*>? = null
        for (conflict in conflicts) {
            val last = last0
            val lines = lines(conflict)
            val i0 = lines.size * CascadeTextWrapper.height(8.5f) + (lines.size - 1) * 2f

            val card = roundedRectangle {
                position = if (last == null) FixedPositionConstraint(7f, 1f) else AnchorPositionConstraint({ last }, PositionAnchor.BELOW)
                offset = if (last == null) CascadeGeometricOffset.ZERO else CascadeGeometricOffset(0f, 10f)
                size = FixedSizeConstraint(384f, 41f + i0)
                color = CascadeGeometricColor(MochaColorScheme.Base.argb)
                radius = CascadeGeometricRadius(5f)

                effect(OutlineEffect {
                    color = CascadeGeometricColor(MochaColorScheme.Red.alpha(0.35f))
                    inset = false
                })

                attach(scroll)
            }

            container {
                position = FixedPositionConstraint(0f, 0f)
                size = MixedSizeConstraint(PercentSizeConstraint(100f, 0f), FixedSizeConstraint(0f, 24f))

                attach(card)
                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = "<bold><${MochaColorScheme.Red.argb}>${conflict.name}".parse()
                    textSize = 9.5f
                    position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                    offset = CascadeGeometricOffset(10f, 0f)
                })

                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = "<${MochaColorScheme.Peach.argb}>${conflict.mods.size} ${if (conflict.mods.size == 1) "conflict" else "conflicts"}".parse()
                    textSize = 8.5f
                    position = AlignPositionConstraint(PositionAlignment.END, PositionAlignment.CENTER)
                    offset = CascadeGeometricOffset(-10f, 0f)
                })
            }

            roundedRectangle {
                position = FixedPositionConstraint(0f, 24f)
                size = MixedSizeConstraint(PercentSizeConstraint(100f, 0f), FixedSizeConstraint(0f, 1f))
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)

                attach(card)
            }

            container {
                position = FixedPositionConstraint(0f, 25f)
                size = FixedSizeConstraint(384f, i0 + 16f)

                attach(card)
                adopt(text {
                    wrapper = CascadeTextWrapper
                    texts = lines
                    textSize = 8.5f
                    position = FixedPositionConstraint(8f, 8f)
                    color = CascadeGeometricColor(MochaColorScheme.Text.argb)
                })
            }

            last0 = card
        }

        if (last0 != null) {
            container {
                size = FixedSizeConstraint(384f, 8f)
                position = AnchorPositionConstraint({ last0 }, PositionAnchor.BELOW)

                attach(scroll)
            }
        }

        val right = roundedRectangle {
            position = AnchorPositionConstraint({ left }, PositionAnchor.RIGHT)
            size = FixedSizeConstraint(236f, 318f)
            color = CascadeGeometricColor(MochaColorScheme.Mantle.argb)
            radius = CascadeGeometricRadius(0f, 0f, 0f, 8f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(main)
        }

        val total = conflicts.sumOf { it.mods.size }
        roundedRectangle {
            position = FixedPositionConstraint(8f, 8f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<bold><${MochaColorScheme.Red.argb}>Detected Conflicts: <${MochaColorScheme.Subtext0.argb}>$total ${if (total == 1) "mod" else "mods"}".parse()
                textSize = 8.5f
                position = CenterPositionConstraint()
            })
        }

        button(right, 38f, 24f, "<${MochaColorScheme.Subtext0.argb}>Continue anyway", MochaColorScheme.Surface0.argb, 9f) {
            onClose()
        }

        button(right, 68f, 24f, "<${MochaColorScheme.Peach.argb}>Don't show gain", MochaColorScheme.Peach.alpha(0.4f), 8.5f) {
            UpdaterJsonStore.ignored.update {
                for ((id, _, mods) in conflicts) {
                    put(id, (this[id].orEmpty() + mods.map { it.id }).distinct())
                }
            }

            onClose()
        }

        button(right, 98f, 24f, "<${MochaColorScheme.Red.argb}>Quit game", MochaColorScheme.Red.alpha(0.4f), 9f) {
            MinecraftClient.instance.stop()
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 128f)
            size = FixedSizeConstraint(220f, 46f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>- Remove conflicting mods to resolve".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 7f)
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>- Continuing may cause crashes or bugs".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 19f)
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>- You may not receive support for bugs".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 31f)
            })
        }

        button(right, 282f, 24f, "<${MochaColorScheme.Mauve.argb}>Join Discord", MochaColorScheme.Mauve.alpha(0.4f), 9f) {
            MinecraftClient.url("https://discord.gg/starred")
        }
    }

    private fun lines(conflict: IncompatibleModData): List<Component> {
        val result = mutableListOf(
            "<${MochaColorScheme.Text.argb}>One of your mods is incompatible with <bold><${MochaColorScheme.Red.argb}>${conflict.name}</bold><${MochaColorScheme.Text.argb}>:".parse()
        )

        for (entry in conflict.mods) {
            val suffix = if (entry.name.equals(entry.id, true)) "" else " <${MochaColorScheme.Subtext0.argb}>(${entry.id})"
            result += "<${MochaColorScheme.Text.argb}> • <${MochaColorScheme.Lavender.argb}>${entry.name}$suffix".parse()
        }

        return result
    }

    private fun button(parent: RoundedRectanglePrimitive, y0: Float, height: Float, label: String, outline: Int, scale: Float, action: () -> Unit) {
        roundedRectangle {
            position = FixedPositionConstraint(8f, y0)
            size = FixedSizeConstraint(220f, height)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(outline)
                inset = false
            })

            on<MouseEvent.Press> {
                if (button != InputConstants.MOUSE_BUTTON_LEFT) return@on
                cancel()
                action()
            }

            on<MouseEvent.Move.Enter> {
                animate(150.milliseconds) {
                    ::color to CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                }
            }

            on<MouseEvent.Move.Exit> {
                animate(150.milliseconds) {
                    ::color to CascadeGeometricColor(MochaColorScheme.Base.argb)
                }
            }

            attach(parent)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = label.parse()
                textSize = scale
                position = CenterPositionConstraint()
            })
        }
    }
}
