package foo.starred.updater.ui.impl.post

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
import foo.starred.cascade.primitives.impl.RoundedRectanglePrimitive.Companion.roundedRectangle
import foo.starred.cascade.primitives.impl.ScrollablePrimitive.Companion.scrollable
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.screen.CascadeScreen
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.kontext.core.misc.DonatorTextReplacer
import foo.starred.updater.Main
import foo.starred.updater.logic.source.data.UpdateSourceData
import foo.starred.updater.ui.elements.toggle.UpdaterSwitchElement
import foo.starred.updater.ui.theme.impl.catppuccin.MochaColorScheme
import foo.starred.updater.ui.utils.ChangelogUtils
import kotlin.time.Duration.Companion.milliseconds

internal class PostUpdateScreen(
    private val updates: List<UpdateSourceData> = Main.post
) : CascadeScreen("What's New", CascadeGeometricResolution.FHD.of(2f)) {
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
                text = "<bold><${MochaColorScheme.Lavender.argb}>What's New".parse()
                textSize = 14f
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(14f, 0f)
                color = CascadeGeometricColor(MochaColorScheme.Lavender.argb)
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
        for ((_, name, _, version1, changelog) in updates) {
            val last = last0
            val lines = ChangelogUtils.parse(changelog)
            val i0 = lines.size * CascadeTextWrapper.height(8.5f) + (lines.size - 1) * 2f

            val card = roundedRectangle {
                position = if (last == null) FixedPositionConstraint(7f, 1f) else AnchorPositionConstraint({ last }, PositionAnchor.BELOW)
                offset = if (last == null) CascadeGeometricOffset.ZERO else CascadeGeometricOffset(0f, 10f)
                size = FixedSizeConstraint(384f, 41f + i0)
                color = CascadeGeometricColor(MochaColorScheme.Base.argb)
                radius = CascadeGeometricRadius(5f)

                effect(OutlineEffect {
                    color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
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
                    text = "<bold><${MochaColorScheme.Lavender.argb}>$name".parse()
                    textSize = 9.5f
                    position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                    offset = CascadeGeometricOffset(10f, 0f)
                })

                adopt(text {
                    wrapper = CascadeTextWrapper
                    text = "<${MochaColorScheme.Green.argb}>$version1".parse()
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
                text = "<bold><${MochaColorScheme.Lavender.argb}>Updated Mods: <${MochaColorScheme.Subtext0.argb}>${updates.size}".parse()
                textSize = 8.5f
                position = CenterPositionConstraint()
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 38f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            on<MouseEvent.Press> {
                onClose()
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

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>Exit".parse()
                textSize = 9f
                position = CenterPositionConstraint()
            })
        }

        val settings = roundedRectangle {
            position = FixedPositionConstraint(8f, 68f)
            size = FixedSizeConstraint(220f, 56f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            attach(right)
        }

        container {
            position = FixedPositionConstraint(0f, 0f)
            size = MixedSizeConstraint(PercentSizeConstraint(100f, 0f), FixedSizeConstraint(0f, 24f))

            attach(settings)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<bold><${MochaColorScheme.Lavender.argb}>Settings".parse()
                textSize = 9.5f
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
                offset = CascadeGeometricOffset(8f, 0f)
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(0f, 24f)
            size = MixedSizeConstraint(PercentSizeConstraint(100f, 0f), FixedSizeConstraint(0f, 1f))
            color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)

            attach(settings)
        }

        val toggles = container {
            position = FixedPositionConstraint(0f, 25f)
            size = FixedSizeConstraint(220f, 31f)

            attach(settings)
        }

        container {
            position = FixedPositionConstraint(8f, 5f)
            size = FixedSizeConstraint(204f, 20f)

            attach(toggles)
            adopt(UpdaterSwitchElement(DonatorTextReplacer.enabled.value) {
                DonatorTextReplacer.enabled.value = it
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Text.argb}>Show Donator Names".parse()
                textSize = 8.5f
                position = AlignPositionConstraint(PositionAlignment.START, PositionAlignment.CENTER)
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 130f)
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
                text = "<${MochaColorScheme.Subtext0.argb}>- Custom names can be obtained by donating".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 7f)
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>- Toggle with <${MochaColorScheme.Lavender.argb}>/snowbird name toggle".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 19f)
            })

            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>- Setting persisted across instances".parse()
                textSize = 8.5f
                position = FixedPositionConstraint(8f, 31f)
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 222f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Surface0.argb)
                inset = false
            })

            on<MouseEvent.Press> {
                for ((_, _, _, _, _, _, page) in updates) {
                    MinecraftClient.url(page)
                }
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

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Subtext0.argb}>View on Web".parse()
                textSize = 8.5f
                position = CenterPositionConstraint()
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 252f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Peach.alpha(0.4f))
                inset = false
            })

            on<MouseEvent.Press> {
                MinecraftClient.url("https://www.patreon.com/starredskies")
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

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Peach.argb}>Support on Patreon".parse()
                textSize = 9f
                position = CenterPositionConstraint()
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 282f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Mauve.alpha(0.4f))
                inset = false
            })

            on<MouseEvent.Press> {
                MinecraftClient.url("https://discord.gg/starred")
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

            attach(right)
            adopt(text {
                wrapper = CascadeTextWrapper
                text = "<${MochaColorScheme.Mauve.argb}>Join Discord".parse()
                textSize = 9f
                position = CenterPositionConstraint()
            })
        }
    }
}
