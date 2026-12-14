# Content-kind section recipes

Detail file for `sections-library.md`: the full recipes below, with the numbers at 1440 and 390, copy examples, visuals, motion and mistakes. The assumptions and shared section rules in `sections-library.md` apply to every recipe here. Read only the recipes you use.

## Sections for a kind of content

### integrations-grid

**Job and use.** Which tools and file types the product works with, by their real full-colour icons
(house rule). When the point is what feeds the product, a `fanin-warehouse` or `hub-tools` diagram card
with the real icons on its spokes, inside a feature section. Up to eight tools: four cards. The big
grid only for 9 or more tools the brief lists.

**At 1440.** Four cards: `.section-head`, then four `article.card.card--row.span-6`, each a title
naming the tool ("Syncs with Notion and Dropbox"), two lines, and the panel (336px) holding one
fragment: `integrations` with its apps swapped for the client's real tools, `.at-rise.fit` low
(`--fit-max: 380px`, `--ay` and `--ay-sm` `calc(100% - 180px)`); `files` with the real files and
icons, `.at-corner.wide` (`--w: 680px`); or a hub diagram (`hub-tools`) with the product at the
centre and its real tools on the spokes. Big grid: `.frame` on `span-12` (48px padding) with eight
72px tiles across (24px column gap, 32px row gap), each a real icon over the tool's name in
`.t-label`; no "See all integrations" link (a one-page site has nowhere to send it).

**At 390.** Cards in one column; tiles four across at 64px.

**Visual.** Icons from `icons.mjs fetch` in their own colours (`icons.md`), never drawn or tinted.

**Motion.** Tech: the first card loops (or the hub pulses); the rest hold still.

**Mistakes.** Drawn or recoloured logos; tools the product does not support; more than five tiles
in a card.

### calendar-frame

**Job and use.** The dates the product deals with, on the client's real month, beside what they are
for. Tech only, with real dates.

**At 1440.** As split-text-left, with the frame one height at every width so the month shows whole
(page CSS `#dates .frame--split { --ratio: 0px; min-height: 600px }`), holding the pasted `calendar`
alone, `.at-rise.fit.to-edge` 48px down (`--fit-max: 440px; --ax: max(48px, 50% - 220px)`). No
second piece.

**At 390.** Text first; the frame 600 tall, the calendar in its phone layout.

**Copy.** A heading that says what the dates are for. Example, Keelday (booking for sailing
schools): "Plan the season's courses".

**Visual.** Set the month label, `data-month`, the leading `.is-out` days for the weekday of the 1st,
`data-d` on every real day, `data-start`/`data-end`, one `is-mark`, the three `[data-ev]` rows, as
the calendar's `meta.json` says; `is-today` only in the current month.

**Mistakes.** The wrong weekday for the 1st; the kit's sample month; the calendar scaled or cut
through its rows.

### timeline-rail

**Job and use.** Four dated moments in order on one line, each with a small panel: releases, a
history. Software and product only, never a place.

**At 1440.** `.section-head--row` with the h2 and a `.link`. 48px below, `ol.grid.rail`: four
`li.span-3`, each with a `.panel` on top (200px), then the rail row (page CSS: a 1px line to the
next column, an 8px still dot, the newest in `--accent`), the date in `.t-label`, the title in
`.t-card`, one sentence of at most 10 words.

**At 390.** One column; the rail vertical.

**Motion.** At most one loop, in the newest panel (tech). Nothing on the rail moves.

**Mistakes.** Points zig-zagging; a pulsing dot; panels of different heights.

### menu-in-type

**Job and use.** A menu or price list in readable type beside a photograph. On a place it is
`sections.md` section 4 (Menu or prices: open groups, no tabs). A product sold by weight or size
reads the same way ("250 g · €14").

**Mistakes.** Ragged prices or two currency formats; each dish in its own card; the menu only as a
PDF or an image; tabs or an accordion.

### visit-map

**Job and use.** Where the place is, when it opens and how to get there, with the practical facts
(parking, dogs, step-free access, check-in) as two to six rows. Showrooms, studios, services with a
door; on a place the visit section is `sections.md` section 4 (Visit) and this recipe gives only
the map.

**At 1440.** The page's split: the text (h2, the `<address>` as street and district (no street in the brief: the district, `copy.md`), the hours as
`dl.hours` with `data-tz`, the phone and email only when the brief gives them, the main action and
Get directions (with a street from the brief; a district only: "See the area"; a town only: no map link)); on the right the street map: `fx-map` baked from OpenStreetMap
(`effects-creative.md`) only for a street the brief gives, the pin on the street line, still on
other kinds; otherwise a photograph of the shopfront.

**At 390.** Text first; the map or photograph 342 wide.

**Copy.** Example, Fenn (a pottery studio): "Visit the studio"; "Book a class", "Get directions".

**Mistakes.** A map embed or screenshot; a map of a street the brief does not give; a moving route
on an other page; the credit on the map (it joins the footer line); today from the visitor's clock.

### booking-form

**Job and use.** The one task of a place or service page: send a booking request. When the client
books through a system, its link is the button instead.

**At 1440.** The page's split: text on the left (h2 "Book a room", what happens next, the phone
and email only when the brief gives them); on the right the form on `--g-alt` (48px padding, never
over a photograph, texture or glass), beside or under a photograph of the room or counter on a
place (`sections.md`, Booking): dates, guests, name, email, at most six fields, the `.btn-row` with
the primary, the status line and the reply line: `starter.html` `booking-form`, run by system.js
(`system.md`, Forms). It posts to `data-endpoint`, the client's form address, when the brief gives
one; else its `action` is a `mailto:` on `.example`, a stand-in the report lists. Labels you can
see, each error under its field, the type and autocomplete each field needs. Text fields, not
`type="date"`, on a page not in English.

**At 390.** Text first, the form full width, one field a row.

**Copy.** Labels say what goes in ("Arrival", "Guests"); the button is the main action word for
word; a line says when the reply comes ("We reply within a day").

**Mistakes.** A form that sends nowhere; more than six fields; a success message with no send
behind it; a placeholder as the only label; an error shown only in red or only at the top; a modal.

### client-slots

**Job and use.** The client's own trailer, key art, in-engine screenshots, CAD renders, exploded
model or motion video, when the brief says the client has them (`sections.md` section 1): each
gets a frame that reads finished now and takes the client's file later with one line changed. Tech
pages (software, gaming, hardware); a product page's CAD frame too. The stand-in is a photograph
kept from a live search (`photos.mjs search`, `photos.md`: the game's setting, the product's kind
in use), or a product-render still of the client's own spec when the brief asks for 3D; never mood
stock, a drawing or an empty or grey frame; nothing on the page says it is a stand-in, and the
report lists it.

**The comment.** Every slot opens with one comment the client's team can search for:
`<!-- CLIENT FILE trailer: assets/client/trailer.mp4 (1920x1080, H.264, the 60 s trailer) and
assets/client/trailer.jpg (its poster); stand-in poster: <spec>-<view>.webp -->`. The report lists
each slot: its name, file, ratio and stand-in.

**Trailer or motion video frame.** Its own section after the hero (or the world's section), the
h2 above it, the frame across the wrap: `figure.frame.frame--photo.fit-screen` (page CSS `--ratio: 56.25%`; at 16:9 the frame across
the wrap is about 700px tall at 1440x900, taller than one screen with its heading, so `fit-screen` (`layout.css`: the height one
screen leaves under the heading, 720px at most, `auto` under 1024px so a tablet and a phone keep 16:9) or a `max-height` on the
frame keeps the section one screen; the contained poster then sits letterboxed on the dark ground)
holding `<video class="frame__img" playsinline preload="none" poster="<the stand-in still>">`, the
poster a stand-in photograph that already reads as the film's first frame (a game: the widest
photograph of its setting; hardware: the same kind of machine at work). The play control is real or absent, never
dead. With the file: `controls`, `preload="metadata"`, `<source src="assets/client/trailer.mp4"
type="video/mp4">`, the client's poster. Without it: no `<source>` and no `controls` (a missing
file or a dead control bar is a broken frame); a photograph poster covers the frame. A render
still (only when the brief asks for 3D) is transparent, so the video
also takes `.slot__poster` and page CSS `.frame > .frame__img.slot__poster { object-fit: contain }`
(the kit's `cover` crops the still to a fragment of the product), the frame the world's or the
page's dark ground, its stills made on that ground (`make-posters.mjs --grounds dark`: a light-ground still keeps a pale floor patch on dark). The play control is `<a
class="ly-play" href="<the trailer's page the brief gives: the store page>"
aria-label="Watch the trailer">` with its `.ly-play__disc`: the `.frame` is a centring flex box, but system.css's rule `.frame > :not(canvas, .stage, .loop-pause, .frame__fx, .frame__img, [data-print], [data-scene], .print3d)` makes the
control `position: relative`, so `.ly-play`'s `left` and `bottom` (`--s-6` each) move the disc 32px right and up of dead centre, not
to a corner; page CSS `.frame > .ly-play { left: auto; bottom: auto }` centres it; with no such page,
no control: the poster stands as the section's still until the file lands. With its file, a
motion video on tech may play muted and looped instead (`autoplay muted loop`), with its pause
button (`motion.md`), the poster alone under reduced motion and on a phone; never with sound.

**Screenshot strip.** The world shown as the game is played: three to five frames framed like
captures, 16:9, the same size (a `trio` or a row of four on the `.wrap`; a phone: one column), square
corners or the page radius, no device chrome, no shadow, no caption. With the files: each
`<img class="frame__img">` in `figure.frame.frame--photo`. Without them: each frame holds one
stand-in photograph of the game's setting from a live search (`sections.md`, Gaming; `photos.md`,
Live search), one grade across the strip, no two of one place or one series, cropped 16:9 with
`object-fit: cover`. When the brief asks for 3D, each frame instead holds one job scene of the
world spec, the frame itself the `[data-product]` element (`div.frame.slot`, page CSS
`.frame.slot[data-product] { --ratio: 56.25%; background: <the world's water, fog or night colour> }`:
`layout.css` clears a `.frame[data-product]`'s ground, so a weaker selector leaves the render on
white), a still, never `data-product-fill` over 1 (in testing the frame drew empty). As the "what
you do" cards it is three to five open cards, each a verb over its capture.

**CAD or render frame.** The client's CAD render of the whole product: the product section's
split frame (`frame--split`) or a `bleed`, the render on a light flat ground, square corners. Its
stand-in is a stand-in photograph of the product's kind no other section uses (a render view only
when the brief asks for 3D), and it counts as one of the object's three sections. **Exploded
frame:** the parts section's picture, the client's exploded model, else close-up photographs of the
parts (`sections.md`, Product).

**Key art.** The hero's picture (the `photo` hero's photograph, the `film` hero's poster, or the
`product` stage) and the world's band: the stand-in photograph of the setting there (a render only
when the brief asks for 3D), the comment naming `assets/client/key-art.jpg`.

**Mistakes.** A slot the brief names and the page leaves out; an empty, grey or black frame; a
play button that does nothing; a `<source>` pointing at a file that is not there; a caption saying
the file is coming; one stand-in photograph in every slot.
