# Glimmer Card implementation and Defaults — verbatim source

Open when replicating or debugging exact layout: private `CardImpl`/`SmallImageCardImpl`, `CardVerticalArrangement`, `constrainHeightToAspectRatio`, the five Defaults objects, and the private constants.

Excerpted verbatim from `Card.kt` (`androidx.xr.glimmer`, Copyright 2025 The Android Open Source Project, Apache License 2.0; full license header and imports are in `card-and-actioncard-source.md`). The distilled API summary is in `card-source.md` in this folder.

```kotlin
@Composable
private fun CardImpl(
    modifier: Modifier,
    title: @Composable (() -> Unit)?,
    subtitle: @Composable (() -> Unit)?,
    image: @Composable (() -> Unit)?,
    leadingIcon: @Composable (() -> Unit)?,
    trailingIcon: @Composable (() -> Unit)?,
    action: @Composable (() -> Unit)?,
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    val iconSize = GlimmerTheme.iconSizes.large
    val typography = GlimmerTheme.typography
    val componentSpacingValues = GlimmerTheme.componentSpacingValues
    val innerPadding = componentSpacingValues.small
    val iconSpacing = componentSpacingValues.medium

    Column(
        modifier = modifier.defaultMinSize(minHeight = MinimumHeight).padding(contentPadding),
        verticalArrangement = CardVerticalArrangement,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            image?.let {
                Box(
                    Modifier.constrainHeightToAspectRatio(HeaderImageMaximumAspectRatio)
                        .clip(ImageShape),
                    contentAlignment = Alignment.Center,
                ) {
                    it()
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(innerPadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    Box(
                        modifier = Modifier.align(Alignment.Top).padding(end = iconSpacing),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        CompositionLocalProvider(
                            LocalIconSize provides iconSize,
                            content = leadingIcon,
                        )
                    }
                }
                Column(
                    Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(TextVerticalSpacing),
                ) {
                    if (title != null) {
                        CompositionLocalProvider(
                            LocalTextStyle provides typography.bodyMedium,
                            content = title,
                        )
                    }

                    if (subtitle != null) {
                        CompositionLocalProvider(
                            LocalTextStyle provides typography.caption,
                            content = subtitle,
                        )
                    }

                    CompositionLocalProvider(
                        LocalTextStyle provides typography.bodySmall,
                        content = content,
                    )
                }
                if (trailingIcon != null) {
                    Box(
                        modifier = Modifier.align(Alignment.Top).padding(start = iconSpacing),
                        contentAlignment = Alignment.TopEnd,
                    ) {
                        CompositionLocalProvider(
                            LocalIconSize provides iconSize,
                            content = trailingIcon,
                        )
                    }
                }
            }
        }
        // b/436852852 - in a list the button won't be focused until it crosses the focus line.
        action?.let {
            Box(modifier = Modifier.fillMaxWidth(), propagateMinConstraints = true) { it() }
        }
    }
}

@Composable
private fun SmallImageCardImpl(
    modifier: Modifier,
    image: @Composable () -> Unit,
    title: @Composable (() -> Unit)?,
    subtitle: @Composable (() -> Unit)?,
    contentPadding: PaddingValues,
    isLeading: Boolean,
    content: @Composable () -> Unit,
) {
    val typography = GlimmerTheme.typography
    val componentSpacingValues = GlimmerTheme.componentSpacingValues
    val innerPadding = componentSpacingValues.small
    val imageSpacing = componentSpacingValues.medium

    Row(
        modifier =
            modifier
                .defaultMinSize(minHeight = MinimumHeight)
                .fillMaxWidth()
                .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isLeading) {
            Box(
                modifier =
                    Modifier.align(Alignment.Top).weight(ImageWidthFraction).clip(ImageShape),
                contentAlignment = Alignment.TopStart,
            ) {
                image()
            }
        }

        Column(
            modifier =
                Modifier.weight(1f - ImageWidthFraction)
                    .padding(
                        start = if (isLeading) imageSpacing else innerPadding,
                        end = if (isLeading) innerPadding else imageSpacing,
                    ),
            verticalArrangement = Arrangement.spacedBy(TextVerticalSpacing),
        ) {
            if (title != null) {
                CompositionLocalProvider(
                    LocalTextStyle provides typography.bodyMedium,
                    content = title,
                )
            }

            if (subtitle != null) {
                CompositionLocalProvider(
                    LocalTextStyle provides typography.caption,
                    content = subtitle,
                )
            }

            CompositionLocalProvider(
                LocalTextStyle provides typography.bodySmall,
                content = content,
            )
        }

        if (!isLeading) {
            Box(
                modifier =
                    Modifier.align(Alignment.Top).weight(ImageWidthFraction).clip(ImageShape),
                contentAlignment = Alignment.TopStart,
            ) {
                image()
            }
        }
    }
}

/**
 * A custom [Arrangement.Vertical] used by [CardImpl] that pins the action to the bottom of the card
 * and centers the body content in the remaining space above it.
 *
 * For regular cards (single child), it vertically centers the body within the card. For action
 * cards (two children), it places the action at the bottom of the available space and centers the
 * body in the remaining space above the action.
 */
private object CardVerticalArrangement : Arrangement.Vertical {
    override fun Density.arrange(totalSize: Int, sizes: IntArray, outPositions: IntArray) {
        if (sizes.isEmpty()) return
        if (sizes.size == 1) {
            outPositions[0] = CenterVertically.align(sizes[0], totalSize)
            return
        }

        val bodyHeight = sizes[0]
        val actionHeight = sizes[1]
        val availableBodyHeight = totalSize - actionHeight

        // Sets outPositions[0] using CenterVertically on the available space
        outPositions[0] = CenterVertically.align(size = bodyHeight, space = availableBodyHeight)
        outPositions[1] = totalSize - actionHeight
    }
}

/**
 * Constrains the content's height to a maximum aspect ratio, based on the maximum width.
 *
 * This modifier is similar to [androidx.compose.foundation.layout.aspectRatio], but it only
 * enforces a maximum size, allowing the content to be smaller than the bounds defined by the aspect
 * ratio. It also only constrains the height based on the width, it does not constrain the width
 * based on the height.
 *
 * @param widthToHeightRatio the maximum aspect ratio allowed for the height. This is defined as the
 *   ratio of width / height
 */
private fun Modifier.constrainHeightToAspectRatio(widthToHeightRatio: Float): Modifier {
    require(widthToHeightRatio > 0) { "Ratio must be positive" }
    return this.layout { measurable, constraints ->
        // We only want to constrain height, based on width. If width is unbounded and there is a
        // bounded height, we don't want to constrain the width based on height. So do nothing if
        // we don't have a constrained width
        if (!constraints.hasBoundedWidth) {
            val placeable = measurable.measure(constraints)
            return@layout layout(placeable.width, placeable.height) {
                placeable.placeRelative(0, 0)
            }
        }

        val height =
            (constraints.maxWidth / widthToHeightRatio)
                .roundToInt()
                // Handle the case where the width is more than ratio times larger than available
                // height
                .coerceAtMost(constraints.maxHeight)

        val newConstraints =
            constraints.copy(
                // Relax minimum height to let the content be smaller than constraints.minHeight if
                // the aspect ratio results in a height smaller than min height
                minHeight = 0,
                maxHeight = height,
            )

        val placeable = measurable.measure(newConstraints)

        // We relaxed the constraints earlier, but we still need to respect the incoming constraints
        // ourselves.
        val layoutHeight = placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)

        layout(placeable.width, layoutHeight) {
            // Center the content within the final layout height if needed
            val y = (layoutHeight - placeable.height) / 2
            placeable.placeRelative(0, y)
        }
    }
}

/** Default values used for [Card] */
public object CardDefaults {
    /**
     * Default content padding used for a [Card]
     *
     * This affects the outermost content padding applied around the content container. Note that
     * there is additional padding applied around the content / text / icons inside a card, this
     * only represents the outer padding for the entire content.
     */
    public val contentPadding: PaddingValues
        @Composable get() = PaddingValues(GlimmerTheme.componentSpacingValues.medium)

    /** The default shape of [Card], which determines its corner radius. */
    public val shape: Shape
        @Composable get() = GlimmerTheme.shapes.medium

    /** The default background color of [Card]. */
    public val color: Color
        @Composable get() = GlimmerTheme.colors.surface

    /**
     * Calculates the default content color for a [Card] based on the provided [color].
     *
     * @param color the background color of the card
     * @return the calculated content color
     */
    @Composable
    public fun contentColor(color: Color = CardDefaults.color): Color {
        return calculateContentColor(color)
    }
}

/** Default values used for [ActionCard] */
public object ActionCardDefaults {
    /**
     * Default content padding used for an [ActionCard]
     *
     * This affects the outermost content padding applied around the content container. Note that
     * there is additional padding applied around the content / text / icons inside an action card,
     * this only represents the outer padding for the entire content.
     */
    public val contentPadding: PaddingValues
        @Composable get() = CardDefaults.contentPadding

    /** The default shape of [ActionCard], which determines its corner radius. */
    public val shape: Shape
        @Composable get() = CardDefaults.shape

    /** The default background color of [ActionCard]. */
    public val color: Color
        @Composable get() = CardDefaults.color

    /**
     * Calculates the default content color for an [ActionCard] based on the provided [color].
     *
     * @param color the background color of the action card
     * @return the calculated content color
     */
    @Composable
    public fun contentColor(color: Color = ActionCardDefaults.color): Color {
        return CardDefaults.contentColor(color)
    }
}

/** Default values used for [ImageCard] */
public object ImageCardDefaults {
    /**
     * Default content padding used for an [ImageCard]
     *
     * This affects the outermost content padding applied around images and the content container.
     * Note that there is additional padding applied around the content / text / icons inside an
     * image card, this only represents the outer padding for the entire content.
     */
    public val contentPadding: PaddingValues
        @Composable get() = CardDefaults.contentPadding

    /** The default shape of [ImageCard], which determines its corner radius. */
    public val shape: Shape
        @Composable get() = CardDefaults.shape

    /** The default background color of [ImageCard]. */
    public val color: Color
        @Composable get() = CardDefaults.color

    /**
     * Calculates the default content color for an [ImageCard] based on the provided [color].
     *
     * @param color the background color of the image card
     * @return the calculated content color
     */
    @Composable
    public fun contentColor(color: Color = ImageCardDefaults.color): Color {
        return CardDefaults.contentColor(color)
    }
}

/** Default values used for [LeadingImageCard] */
public object LeadingImageCardDefaults {
    /**
     * Default content padding used for a [LeadingImageCard]
     *
     * This affects the outermost content padding applied around the image and the content
     * container. Note that there is additional padding applied around the content / text / image
     * inside a leading image card, this only represents the outer padding for the entire content.
     */
    public val contentPadding: PaddingValues
        @Composable get() = CardDefaults.contentPadding

    /** The default shape of [LeadingImageCard], which determines its corner radius. */
    public val shape: Shape
        @Composable get() = CardDefaults.shape

    /** The default background color of [LeadingImageCard]. */
    public val color: Color
        @Composable get() = CardDefaults.color

    /**
     * Calculates the default content color for a [LeadingImageCard] based on the provided [color].
     *
     * @param color the background color of the leading image card
     * @return the calculated content color
     */
    @Composable
    public fun contentColor(color: Color = LeadingImageCardDefaults.color): Color {
        return CardDefaults.contentColor(color)
    }
}

/** Default values used for [TrailingImageCard] */
public object TrailingImageCardDefaults {
    /**
     * Default content padding used for a [TrailingImageCard]
     *
     * This affects the outermost content padding applied around the image and the content
     * container. Note that there is additional padding applied around the content / text / image
     * inside a trailing image card, this only represents the outer padding for the entire content.
     */
    public val contentPadding: PaddingValues
        @Composable get() = CardDefaults.contentPadding

    /** The default shape of [TrailingImageCard], which determines its corner radius. */
    public val shape: Shape
        @Composable get() = CardDefaults.shape

    /** The default background color of [TrailingImageCard]. */
    public val color: Color
        @Composable get() = CardDefaults.color

    /**
     * Calculates the default content color for a [TrailingImageCard] based on the provided [color].
     *
     * @param color the background color of the trailing image card
     * @return the calculated content color
     */
    @Composable
    public fun contentColor(color: Color = TrailingImageCardDefaults.color): Color {
        return CardDefaults.contentColor(color)
    }
}

/** Default minimum height for a [Card] */
private val MinimumHeight = 80.dp

/** Spacing between title / subtitle / body text */
private val TextVerticalSpacing = 3.dp

/** Shape used to clip the image in a card */
private val ImageShape = RoundedCornerShape(24.dp)

/**
 * Width / height aspect ratio for the image used in [ImageCard], to prevent it from taking up too
 * much vertical space
 */
private const val HeaderImageMaximumAspectRatio = 1.6f

/** Maximum width fraction for leading and trailing images in a card */
private const val ImageWidthFraction = 0.3f
```
