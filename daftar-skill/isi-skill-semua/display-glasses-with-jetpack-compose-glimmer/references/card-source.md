# Glimmer Card source (`Card.kt`) — distilled

When creating a Glimmer Card component, refer to this summary of `Card.kt`
(package `androidx.xr.glimmer`; Copyright 2025 The Android Open Source
Project, Apache License 2.0). The verbatim source is split across the detail
files at the end — open one only when exact KDoc, body wiring, or private
layout code matters.

A card groups related information into one digestible unit, from a simple
text blurb to a complex summary, and fills the maximum width available by
default. It contains text `content` (recommended limit: 10 lines) and may
add `title` above `subtitle` above `content`. Cards can also be combined
with a `TitleChip`.

## Choosing a variant

- `Card` without `onClick` — informational, focusable by default. Set
  `focusable = false` to keep it out of focus navigation, e.g. when a
  `ButtonGroup` handles focus instead.
- `Card(onClick = ...)` — whole card is the trigger; focusable and clickable.
- `ActionCard` — one primary `action` (should be a `Button`) placed inside
  the card along the bottom edge, filling the card's width. The card itself
  is not focusable; the action takes focus. For more than one action, use
  an unfocusable `Card` with a `ButtonGroup` instead. `ActionCard` has no
  `focusable` or `interactionSource` parameter, and its `modifier` applies
  to the outer layout containing card and action.
- `ImageCard` — primary `image` at the top, title/subtitle/content below it.
  The image should typically fill the max width (e.g.
  `ContentScale.FillWidth`); it is constrained to a maximum aspect ratio of
  1.6 (width/height), so `fillMaxSize` fills that maximum ratio rather than
  growing taller.
- `LeadingImageCard` / `TrailingImageCard` — image before/after the text,
  allocated 30% of the card width. These two have no leading/trailing icon
  slots.
- `ImageCard`, `LeadingImageCard`, and `TrailingImageCard` each have a
  focusable overload (`focusable = true` by default) and a clickable
  overload (`onClick` first parameter, no `focusable` parameter).

## Shared parameters

The parameters below recur across overloads in this relative order, after
each variant's leading parameters (`onClick`, `action`, and/or `image`);
exceptions are noted per bullet. Exact order per overload is under
Signatures:

- `modifier: Modifier = Modifier`
- `title`, `subtitle`: optional `@Composable (() -> Unit)? = null` slots,
  stacked title over subtitle over content.
- `leadingIcon`, `trailingIcon` (not on the side-image cards): optional
  slots before/after the content, typically an `Icon` tinted with
  `contentColor` by default.
- `shape: Shape` — clips the card and draws its background and border.
- `color: Color` — background color.
- `contentColor: Color` — colors content, title, subtitle, and icons
  (side-image cards: content, title, subtitle).
- `contentPadding: PaddingValues` — outermost internal spacing only;
  additional padding is applied inside around the content, text, and
  icons or image.
- `interactionSource: MutableInteractionSource? = null` (not on
  `ActionCard`) — hoist it to observe/emit interactions, change appearance,
  or preview states; `null` still interacts internally.
- `content: @Composable () -> Unit` — trailing body slot.

## Signatures

Parameter order and defaults are exact.

```kotlin
@Composable public fun Card(
    modifier: Modifier = Modifier,
    focusable: Boolean = true,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = CardDefaults.shape,
    color: Color = CardDefaults.color,
    contentColor: Color = CardDefaults.contentColor(color),
    contentPadding: PaddingValues = CardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
)

@Composable public fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = CardDefaults.shape,
    color: Color = CardDefaults.color,
    contentColor: Color = CardDefaults.contentColor(color),
    contentPadding: PaddingValues = CardDefaults.contentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
)

@Composable public fun ActionCard(
    action: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    title: @Composable (() -> Unit)? = null,
    subtitle: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    shape: Shape = ActionCardDefaults.shape,
    color: Color = ActionCardDefaults.color,
    contentColor: Color = ActionCardDefaults.contentColor(color),
    contentPadding: PaddingValues = ActionCardDefaults.contentPadding,
    content: @Composable () -> Unit,
)

@Composable public fun ImageCard(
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
)

@Composable public fun ImageCard(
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
)

@Composable public fun LeadingImageCard(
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
)

@Composable public fun LeadingImageCard(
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
)

@Composable public fun TrailingImageCard(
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
)

@Composable public fun TrailingImageCard(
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
)
```

## Defaults values

`CardDefaults` (all `@Composable`):

- `contentPadding = PaddingValues(GlimmerTheme.componentSpacingValues.medium)`
- `shape = GlimmerTheme.shapes.medium`
- `color = GlimmerTheme.colors.surface`
- `contentColor(color = CardDefaults.color) = calculateContentColor(color)`

`ActionCardDefaults`, `ImageCardDefaults`, `LeadingImageCardDefaults`, and
`TrailingImageCardDefaults` delegate every value to `CardDefaults`;
their `contentColor(color)` defaults `color` to their own `color`.

## Layout and wiring behavior

- Non-`ActionCard` overloads resolve
  `interactionSource ?: remember { MutableInteractionSource() }` and pass
  that one instance to both `Modifier.surface(shape, color, contentColor,
  interactionSource)` and `.focusable(enabled = focusable, ...)` or
  `.clickable(..., onClick)`. `ActionCard` applies only
  `modifier.surface(shape, color, contentColor)`.
- `Card`/`ActionCard`/`ImageCard` delegate to private `CardImpl`;
  side-image cards delegate to private `SmallImageCardImpl`
  (`isLeading = true/false`).
- Minimum height is 80.dp. Text slots get theme styles automatically:
  title `typography.bodyMedium`, subtitle `typography.caption`, content
  `typography.bodySmall`, stacked with 3.dp vertical spacing. Icons are
  sized `GlimmerTheme.iconSizes.large`, top-aligned, separated from the text
  by `componentSpacingValues.medium`; inner row padding is
  `componentSpacingValues.small` (on top of `contentPadding`).
- Images are clipped to `RoundedCornerShape(24.dp)`. The `ImageCard` header
  image is height-capped at width/1.6; side images take weight 0.3 of the
  row against 0.7 for the text, with `componentSpacingValues.medium`
  between image and text and `small` on the outer text side.
- In `Card`/`ImageCard` the body is vertically centered in the card; in
  an `ActionCard` the action is pinned to the bottom and the body centers
  in the space above it. Known quirk noted in source (b/436852852): in a list, the action
  button won't be focused until it crosses the focus line.

## Samples

In `androidx.xr.glimmer.samples`: `CardSample`,
`CardWithTrailingIconSample`, `CardWithTitleAndSubtitleAndLeadingIconSample`,
`NonFocusableCardWithButtonGroupSample`, `ClickableCardSample`,
`ClickableCardWithTrailingIconSample`,
`ClickableCardWithTitleAndSubtitleAndLeadingIconSample`,
`ActionCardWithTitleSample`, `ImageCardSample`,
`ImageCardWithTitleAndSubtitleAndLeadingIconSample`,
`ClickableImageCardSample`,
`ClickableImageCardWithTitleAndSubtitleAndLeadingIconSample`,
`LeadingImageCardSample`, `TrailingImageCardSample`. (The clickable
side-image overloads cite no sample.)

## Detail Files

Verbatim `Card.kt` source, split by section. Open with `muse.read` only
when the summary above is not enough:

- `~/workspace/custom-skills/display-glasses-with-jetpack-compose-glimmer/references/card-and-actioncard-source.md`
  — license header, package, imports, and both `Card` overloads plus
  `ActionCard` with full KDoc. Open for their exact docs or body wiring.
- `~/workspace/custom-skills/display-glasses-with-jetpack-compose-glimmer/references/imagecard-source.md`
  — both `ImageCard` overloads with full KDoc. Open for their exact docs
  or body wiring.
- `~/workspace/custom-skills/display-glasses-with-jetpack-compose-glimmer/references/leading-trailing-imagecard-source.md`
  — both `LeadingImageCard` and both `TrailingImageCard` overloads with
  full KDoc. Open for their exact docs or body wiring.
- `~/workspace/custom-skills/display-glasses-with-jetpack-compose-glimmer/references/card-impl-and-defaults-source.md`
  — private `CardImpl`/`SmallImageCardImpl`, `CardVerticalArrangement`,
  `constrainHeightToAspectRatio`, all five Defaults objects, and the
  private layout constants. Open to replicate or debug exact layout.
