# Photograph, room, service and people recipes

Detail file for `sections-library.md`: the full recipes below, with the numbers at 1440 and 390, copy examples, visuals, motion and mistakes. The assumptions and shared section rules in `sections-library.md` apply to every recipe here. Read only the recipes you use.

## Photographs, rooms, services and people

### photo-band

**Job and use.** The page's media section (rhythm `media-band`, product and service, never a place):
one photograph across the screen as the section's layer, a headline on its calm, dark part.

**At 1440.** `section.photo-band.photo-band--bleed` in `main`, one screen: the `img` as the layer,
then `div.photo-band__text` in a `.wrap`: an h2 of at most eight words, one line, an optional
`.link`, on the photograph's calm side (`--left`, or `--light` with dark words on a pale crop). No
scrim, gradient or box. A muted film (tech only) plays with a pause button.

**At 390.** The photograph's phone crop with a calm area, or the words under it on the ground.

**Copy.** Example, Brinwood (standing desks made in Porto): "Built to order in Porto"; "Each desk is
cut, oiled and tested in our workshop before it ships."

**Mistakes.** Two bands on a page; words over the subject or a busy area; the hero's photograph
again.

### photo-pair

**Job and use.** Two photographs side by side: inside and out, a detail and the whole, two cases of
work. A light section between heavier ones.

**At 1440.** The h2 and one line above, then `.grid` with two photographs on `span-6`, 4:5 or 4:3,
one ratio, one light. Nothing under them; what they show is said in the line above.

**At 390.** One column.

**Mistakes.** Two photographs in different light; captions or titles under the pictures; three or
more (use a row of three).

### line-up

**Job and use.** The models or sizes of a product, picture first, each with a price from, so the
buyer can choose (8 of 15 good product sites show the range early).

**At 1440.** `.section-head.section-head--row` (h2 "Three sizes", `.link` "Compare sizes"), then
`.grid` with three `a.tile.span-4` (four `span-3` for four), each a card: the cut-out on `--g-alt`
(`object-fit: contain`, 32px in) or a photograph from one angle at the top, then inside the card's
padding the name in `h3`, "from €1,290" and one facts line ("Top 140 x 70 cm · 65 to 130 cm").

**At 390.** One column, or two-up at 165.

**Visual.** Every model at one scale on one backdrop, or one camera angle; a technical product may
show the client's render per size. No line-up without pictures of every model.

**Mistakes.** Plan cards with checks and a featured badge; a monthly price; mixed angles and scales.

### rooms-list

**Job and use.** Rooms, cabins or studios to rent. On a place the rooms are `sections.md` section 4
(Rooms: tiles, row or side). A service or product with rooms (a co-working space) uses the same
tiles: a 4:3 photograph of the whole room, the name, the facts, the price from with its season,
"Book this room".

**Mistakes.** Rooms as plan cards with checks or badges; a calendar standing in for the photographs;
a price without its season; rooms that alternate sides.

### services-list

**Job and use.** What a clinic, firm or trade does, each service with one line and a price from: a
list beside one photograph of the work, never a grid of icon cards.

**At 1440.** `.grid`, top-aligned: the h2, one line and `ul.rows` on `span-5` (per service
`span.rows__name`, a `<p>` line, `span.rows__value` "from €95"; a `.link` under the list), and the
photograph on `span-6 start-7` (`.frame.frame--photo`, 4:5 or 4:3).

**At 390.** The text and list first, the photograph 48px under it.

**Copy.** Example, Halden Dental: "Check-up and clean" / "Every six months, 40 minutes" / "from
€95".

**Mistakes.** Services as icon cards; prices missing; more than eight rows (link to a page).

### peek-list

**Job and use.** A short list beside one photograph that changes to the row under the pointer, the
focus or a tap: a studio's rooms, a clinic's treatments, a bakery's kinds of bread. Every row needs
its own photograph; with fewer, use services-list.

**At 1440.** `starter.html` `peek-list`: `.grid[data-peek]`, top-aligned: on `span-5` `ul.rows` of
three to six `li[data-peek-to][tabindex="0"]` (the name, one line in ink, the value right), and on
`span-6 start-7` the photograph frame holding one `img.frame__img[data-peek-for]` per row (all but
the first `hidden`, none lazy). system.js swaps the photograph (instant on other kinds; a 200ms
fade on tech) and marks the row in view.

**At 768 and 390.** The list first, the photograph 48px under it; a tap on a row changes it.

**Mistakes.** A row without its own photograph; the same photograph twice; a caption on the
photograph; more than six rows; the list on the right.

### people-row

**Job and use.** The people a client will meet, a portrait each, for a service or a small maker,
only the real team the brief gives.

**At 1440.** `.section-head`, then `.grid` with four `.tile.tile--portrait.span-3` cards: the
portrait (4:5) at the top, then inside the card's padding the name in `h3`, the role and one line
on what they do.

**At 390.** Two-up at 165, the names under in the card.

**Mistakes.** Stock or invented portraits; mixed light and grounds; more than eight people.
