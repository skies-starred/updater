package foo.starred.updater.ui.impl.pre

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
import foo.starred.cascade.primitives.impl.TextPrimitive
import foo.starred.cascade.primitives.impl.TextPrimitive.Companion.text
import foo.starred.cascade.screen.CascadeScreen
import foo.starred.cascade.wrappers.text.impl.CascadeTextWrapper
import foo.starred.kontext.abstraction.client.impl.MinecraftClient
import foo.starred.kontext.api.text.parser.impl.parse
import foo.starred.updater.Main
import foo.starred.updater.logic.core.UpdaterJsonStore
import foo.starred.updater.logic.impl.UpdateDownloader
import foo.starred.updater.logic.source.data.UpdateSourceData
import foo.starred.updater.ui.theme.impl.catppuccin.MochaColorScheme
import foo.starred.updater.ui.utils.ChangelogUtils
import java.util.concurrent.CompletableFuture
import kotlin.time.Duration.Companion.milliseconds

internal class PreUpdateScreen(
    private val updates: List<UpdateSourceData> = Main.pre
) : CascadeScreen("Mod Updates", CascadeGeometricResolution.FHD.of(2f)) {
    private lateinit var update: TextPrimitive
    private lateinit var skip: TextPrimitive
    private var skipping = false
    private var downloading = false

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
                text = "<bold><${MochaColorScheme.Lavender.argb}>Mod Updates".parse()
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
                text = "<bold><${MochaColorScheme.Lavender.argb}>Available Updates: <${MochaColorScheme.Subtext0.argb}>${updates.size} ${if (updates.size == 1) "mod" else "mods"}".parse()
                textSize = 8.5f
                position = CenterPositionConstraint()
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 38f)
            size = FixedSizeConstraint(220f, 26f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Green.alpha(0.6f))
                inset = false
            })

            on<MouseEvent.Press> {
                if (downloading) return@on

                downloading = true
                update.text = "<${MochaColorScheme.Green.argb}>Downloading...".parse()

                val futures = updates.map { UpdateDownloader.get(it) }
                CompletableFuture.allOf(*futures.toTypedArray()).thenAccept {
                    downloading = false
                    update.text = if (futures.all { runCatching { it.join() }.getOrDefault(false) }) "<${MochaColorScheme.Green.argb}>Downloaded! (Restart)".parse() else "<${MochaColorScheme.Red.argb}>Download Failed!".parse()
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
                val bool = updates.any { it.download != null }

                wrapper = CascadeTextWrapper
                text = "<bold><${MochaColorScheme.Green.argb}>${if (bool) "Update Now" else "Download Releases"}".parse()
                textSize = 9.5f
                position = CenterPositionConstraint()
            }.also { update = it })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 70f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Peach.alpha(0.4f))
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
                text = "<${MochaColorScheme.Peach.argb}>Remind Later".parse()
                textSize = 9f
                position = CenterPositionConstraint()
            })
        }

        roundedRectangle {
            position = FixedPositionConstraint(8f, 100f)
            size = FixedSizeConstraint(220f, 24f)
            color = CascadeGeometricColor(MochaColorScheme.Base.argb)
            radius = CascadeGeometricRadius(5f)

            effect(OutlineEffect {
                color = CascadeGeometricColor(MochaColorScheme.Red.alpha(0.4f))
                inset = false
            })

            on<MouseEvent.Press> {
                if (skipping) {
                    for ((id, _, _, new) in updates) UpdaterJsonStore.skipped.update { put(id, new) }
                    onClose()
                    return@on
                }

                skipping = true
                skip.text = "<${MochaColorScheme.Red.argb}>Confirm Skip?".parse()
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
                text = "<${MochaColorScheme.Red.argb}>Skip Versions".parse()
                textSize = 9f
                position = CenterPositionConstraint()
            }.also { skip = it })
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
