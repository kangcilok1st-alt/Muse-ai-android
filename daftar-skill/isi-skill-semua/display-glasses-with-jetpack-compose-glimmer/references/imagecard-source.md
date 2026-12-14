# Glimmer ImageCard — verbatim source

Open when exact KDoc, parameter order, or body wiring of `ImageCard` (focusable and clickable overloads) matters.

Excerpted verbatim from `Card.kt` (`androidx.xr.glimmer`, Copyright 2025 The Android Open Source Project, Apache License 2.0; full license header and imports are in `card-and-actioncard-source.md`). The distilled API summary is in `card-source.md` in this folder.

```kotlin
/**
 * ImageCard is a version of a card that contains a primary [image] that is placed at the top of the
 * card.
 *
 * ImageCard is a component used to group related information into a single digestible unit. An
 * image card can adapt to display a wide range of content, from simple text blurbs to more complex
 * summaries with multiple elements. An image card contains an [image] and text [content], and may
 * also have any combination of [title], [subtitle], [leadingIcon], and [trailingIcon]. If
 * specified, [title] is placed on top of the [subtitle], which is placed on top of the [content],
 * below [image]. An image card fills the maximum width available by default.
 *
 * This ImageCard is focusable by default - see the other [ImageCard] overload for a clickable
 * ImageCard.
 *
 * For more documentation and samples of the other cards, see [Card].
 *
 * A simple ImageCard with just text:
 *
 * @sample androidx.xr.glimmer.samples.ImageCardSample
 *
 * An ImageCard with a title, subtitle, and a leading icon:
 *
 * @sample androidx.xr.glimmer.samples.ImageCardWithTitleAndSubtitleAndLeadingIconSample
 *
 * An example of usage when [focusable] is `false`, with focus handled by a [ButtonGroup] instead:
 *
 * @sample androidx.xr.glimmer.samples.NonFocusableCardWithButtonGroupSample
 * @param image image to be placed at the top of the card. This image should typically fill the max
 *   width available, for example using [androidx.compose.ui.layout.ContentScale.FillWidth]. Images
 *   are constrained to a maximum aspect ratio (1.6) to avoid taking up too much vertical space, so
 *   using a modifier such as [androidx.compose.foundation.layout.fillMaxSize] will result in an
 *   image that fills the maximum aspect ratio.
 * @param modifier the [Modifier] to be applied to this card
 * @param focusable whether this card is focusable. When `false`, this card will not receive focus
 *   or participate in focus navigation
 * @param title optional title to be placed above [subtitle] and [content], below [image]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param leadingIcon optional leading icon to be placed before [content]. This is typically an
 *   [Icon] tinted with [contentColor] by default.
 * @param trailingIcon optional trailing icon to be placed after [content]. This is typically an
 *   [Icon] tinted with [contentColor] by default.
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], [subtitle],
 *   [leadingIcon], and [trailingIcon].
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / icons inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun ImageCard(
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    focusable: Boolean = true,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = ImageCardDefaults.shape,
    color: Color = ImageCardDefaults.color,
    contentColor: Color = ImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = ImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    CardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .focusable(enabled = focusable, interactionSource = internalInteractionSource),
        title = title,
        subtitle = subtitle,
        image = image,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        action = null,
        contentPadding = contentPadding,
        content = content,
    )
}

/**
 * ImageCard is a version of a card that contains a primary [image] that is placed at the top of the
 * card.
 *
 * ImageCard is a component used to group related information into a single digestible unit. An
 * image card can adapt to display a wide range of content, from simple text blurbs to more complex
 * summaries with multiple elements. An image card contains an [image] and text [content], and may
 * also have any combination of [title], [subtitle], [leadingIcon], and [trailingIcon]. If
 * specified, [title] is placed on top of the [subtitle], which is placed on top of the [content],
 * below [image]. An image card fills the maximum width available by default.
 *
 * This ImageCard is focusable and clickable - see the other [ImageCard] overload for a
 * non-clickable variant with optional focus.
 *
 * For more documentation and samples of the other cards, see [Card].
 *
 * A simple clickable ImageCard with just text:
 *
 * @sample androidx.xr.glimmer.samples.ClickableImageCardSample
 *
 * A clickable ImageCard with a title, subtitle, and a leading icon:
 *
 * @sample androidx.xr.glimmer.samples.ClickableImageCardWithTitleAndSubtitleAndLeadingIconSample
 * @param onClick called when this card item is clicked
 * @param image image to be placed at the top of the card. This image should typically fill the max
 *   width available, for example using [androidx.compose.ui.layout.ContentScale.FillWidth]. Images
 *   are constrained to a maximum aspect ratio (1.6) to avoid taking up too much vertical space, so
 *   using a modifier such as [androidx.compose.foundation.layout.fillMaxSize] will result in an
 *   image that fills the maximum aspect ratio.
 * @param modifier the [Modifier] to be applied to this card
 * @param title optional title to be placed above [subtitle] and [content], below [image]
 * @param subtitle optional subtitle to be placed above [content], below [title]
 * @param leadingIcon optional leading icon to be placed before [content]. This is typically an
 *   [Icon] tinted with [contentColor] by default.
 * @param trailingIcon optional trailing icon to be placed after [content]. This is typically an
 *   [Icon] tinted with [contentColor] by default.
 * @param shape the [Shape] used to clip this card, and also used to draw the background and border
 * @param color background color of this card
 * @param contentColor content color used by components inside [content], [title], [subtitle],
 *   [leadingIcon], and [trailingIcon].
 * @param contentPadding the spacing values to apply internally between the container and the
 *   content. Note that there is additional padding applied around the content / text / icons inside
 *   a card, this only affects the outermost content padding.
 * @param interactionSource an optional hoisted [MutableInteractionSource] for observing and
 *   emitting Interactions for this card. You can use this to change the card's appearance or
 *   preview the card in different states. Note that if `null` is provided, interactions will still
 *   happen internally.
 * @param content the main content / body text to display inside this card. This is recommended to
 *   be limited to 10 lines of text.
 */
@Composable
public fun ImageCard(
    onClick: () -> Unit,
    image: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = ImageCardDefaults.shape,
    color: Color = ImageCardDefaults.color,
    contentColor: Color = ImageCardDefaults.contentColor(color),
    contentPadding: PaddingValues = ImageCardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val internalInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    CardImpl(
        modifier =
            modifier
                .surface(
                    shape = shape,
                    color = color,
                    contentColor = contentColor,
                    interactionSource = internalInteractionSource,
                )
                .clickable(interactionSource = internalInteractionSource, onClick = onClick),
        title = title,
        subtitle = subtitle,
        image = image,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        action = null,
        contentPadding = contentPadding,
        content = content,
    )
}
```
