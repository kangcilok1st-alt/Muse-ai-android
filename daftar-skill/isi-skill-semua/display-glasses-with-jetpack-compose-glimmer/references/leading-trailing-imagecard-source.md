# Glimmer LeadingImageCard and TrailingImageCard — verbatim source

Open when exact KDoc, parameter order, or body wiring of `LeadingImageCard` or `TrailingImageCard` (focusable and clickable overloads) matters.

Excerpted verbatim from `Card.kt` (`androidx.xr.glimmer`, Copyright 2025 The Android Open Source Project, Apache License 2.0; full license header and imports are in `card-and-actioncard-source.md`). The distilled API summary is in `card-source.md` in this folder.

```kotlin
/**
 * LeadingImageCard is a component used to group related information into a single digestible unit,
 * featuring a leading [image]. A leading image card contains text [content], and may also have any
 * combination of [title] and [subtitle]. If specified, [title] is placed on top of the [subtitle],
 * which is placed on top of the [content]. A leading image card fills the maximum width available
 * by default.
 *
 * This LeadingImageCard is focusable by default - see the other [LeadingImageCard] overload for a
 * clickable LeadingImageCard.
 *
 * A LeadingImageCard with a title and subtitle:
 *
 * @sample androidx.xr.glimmer.samples.LeadingImageCardSample
 *
 * An example of usage when [focusable] is `false`, with focus handled by a [ButtonGroup] instead:
 *
 * @sample androidx.xr.glimmer.samples.NonFocusableCardWithButtonGroupSample
 * @param image the image to be placed before the text content. This image is allocated 30% of the
 *   card width.
 * @param modifier the [Modifier] to be applied to this card
 * @param focusable whether this card is focusable. When `false`, this card will not receive focus
 *   or participate in focus navigation
 * @param title optional title to be placed above [subtitle] and [content]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], and [subtitle]
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / image inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun LeadingImageCard(
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    focusable: Boolean = true,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    shape: Shape = LeadingImageCardDefaults.shape,
    color: Color = LeadingImageCardDefaults.color,
    contentColor: Color = LeadingImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = LeadingImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    SmallImageCardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .focusable(enabled = focusable, interactionSource = internalInteractionSource),
        image = image,
        title = title,
        subtitle = subtitle,
        contentPadding = contentPadding,
        isLeading = true,
        content = content,
    )
}

/**
 * LeadingImageCard is a component used to group related information into a single digestible unit,
 * featuring a leading [image]. A leading image card contains text [content], and may also have any
 * combination of [title] and [subtitle]. If specified, [title] is placed on top of the [subtitle],
 * which is placed on top of the [content]. A leading image card fills the maximum width available
 * by default.
 *
 * This LeadingImageCard is focusable and clickable - see the other [LeadingImageCard] overload for
 * a non-clickable variant with optional focus.
 *
 * @param onClick called when this card item is clicked
 * @param image the image to be placed before the text content. This image is allocated 30% of the
 *   card width.
 * @param modifier the [Modifier] to be applied to this card
 * @param title optional title to be placed above [subtitle] and [content]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], and [subtitle]
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / image inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun LeadingImageCard(
    onClick: () -> Unit,
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    shape: Shape = LeadingImageCardDefaults.shape,
    color: Color = LeadingImageCardDefaults.color,
    contentColor: Color = LeadingImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = LeadingImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    SmallImageCardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .clickable(interactionSource = internalInteractionSource, onClick = onClick),
        image = image,
        title = title,
        subtitle = subtitle,
        contentPadding = contentPadding,
        isLeading = true,
        content = content,
    )
}

/**
 * TrailingImageCard is a component used to group related information into a single digestible unit,
 * featuring a trailing [image]. A trailing image card contains text [content], and may also have
 * any combination of [title] and [subtitle]. If specified, [title] is placed on top of the
 * [subtitle], which is placed on top of the [content]. A trailing image card fills the maximum
 * width available by default.
 *
 * This TrailingImageCard is focusable by default - see the other [TrailingImageCard] overload for a
 * clickable TrailingImageCard.
 *
 * A TrailingImageCard with a title and subtitle:
 *
 * @sample androidx.xr.glimmer.samples.TrailingImageCardSample
 *
 * An example of usage when [focusable] is `false`, with focus handled by a [ButtonGroup] instead:
 *
 * @sample androidx.xr.glimmer.samples.NonFocusableCardWithButtonGroupSample
 * @param image the image to be placed after the text content. This image is allocated 30% of the
 *   card width.
 * @param modifier the [Modifier] to be applied to this card
 * @param focusable whether this card is focusable. When `false`, this card will not receive focus
 *   or participate in focus navigation
 * @param title optional title to be placed above [subtitle] and [content]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], and [subtitle]
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / image inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun TrailingImageCard(
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    focusable: Boolean = true,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    shape: Shape = TrailingImageCardDefaults.shape,
    color: Color = TrailingImageCardDefaults.color,
    contentColor: Color = TrailingImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = TrailingImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    SmallImageCardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .focusable(enabled = focusable, interactionSource = internalInteractionSource),
        image = image,
        title = title,
        subtitle = subtitle,
        contentPadding = contentPadding,
        isLeading = false,
        content = content,
    )
}

/**
 * TrailingImageCard is a component used to group related information into a single digestible unit,
 * featuring a trailing [image]. A trailing image card contains text [content], and may also have
 * any combination of [title] and [subtitle]. If specified, [title] is placed on top of the
 * [subtitle], which is placed on top of the [content]. A trailing image card fills the maximum
 * width available by default.
 *
 * This TrailingImageCard is focusable and clickable - see the other [TrailingImageCard] overload
 * for a non-clickable variant with optional focus.
 *
 * @param onClick called when this card item is clicked
 * @param image the image to be placed after the text content. This image is allocated 30% of the
 *   card width.
 * @param modifier the [Modifier] to be applied to this card
 * @param title optional title to be placed above [subtitle] and [content]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], and [subtitle]
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / image inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun TrailingImageCard(
    onClick: () -> Unit,
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    shape: Shape = TrailingImageCardDefaults.shape,
    color: Color = TrailingImageCardDefaults.color,
    contentColor: Color = TrailingImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = TrailingImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    SmallImageCardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .clickable(interactionSource = internalInteractionSource, onClick = onClick),
        image = image,
        title = title,
        subtitle = subtitle,
        contentPadding = contentPadding,
        isLeading = false,
        content = content,
    )
}
```
