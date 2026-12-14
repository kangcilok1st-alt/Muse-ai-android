# Sections detail: Place sections, trade order and look

Detail for `sections.md` section 4 (Place): the sections at the 1200 column, order by
trade, and look (palette, grounds, accent, type, motion). Read it before building a place
page; the count, deal and compositions are in `sections-place.md`, the short page in
`sections-place-short.md`. References to "section 1", "section 2" and "section 4" below
are to `sections.md`; "Designed variety" is in `sections-place.md`.

### The sections (1200 column, x 120 to 1320)

- **Hero:** the place hero (`layout-v4.md` section 3). What, where and one fact: h1 "Bakery on Mill
  Street, Leith" (40 characters at most); sub-line "Sourdough, rye and cardamom buns from 7:30,
  Tuesday to Sunday." (80 at most); one button, the main action.
- **Visit, always screen 2,** marked `data-place="visit"` and `id="visit"`, directly after the hero:
  a panel on `--g-alt` (page CSS: `.visit { background: var(--g-alt); padding: 48px }`, on span-6
  only: a ground box 80% of the section or wider is a band and FAILs `one-section`) and a 1:1 or 4:3 photograph of the shopfront straight-on or the
  room from the door, 6/6, the panel left. With the `address` type moment the h2 and the street
  set large run across the `.wrap` above the split (the photograph then 4:3) and the panel opens
  with the open-now line; else the panel's top line is the h2 "Visit", the open-now line
  (`[data-open-now]`) at its right, never a 13px eyebrow; the open-now line only with hours the brief gives (assumed
  hours carry `data-assumed` and no such line, `copy.md`). 16px below, two columns 24 apart: the address on two lines at
  20/30, linked to the map search, the phone as a `tel:` link only when the brief gives one, then
  one secondary button: "Get directions" when the main action is something else and the brief gives the street ("See
  the area" with a district only; no map link with only a town), "Call" only when
  the brief gives a phone, else none; and
  the week's hours (days left, times right in tabular figures, one line per day or range, one size;
  a holiday change as one line above). Under both, at most two 44px rows: access, a florist's
  delivery (area, price, cut-off), a guesthouse's check-in and check-out, a bike shop's repair
  turnaround, or "By appointment" for a studio. At 390 the panel first (24px padding, address
  18/28), then the photograph at 342, which grows from its ratio to 4:5 at most into what the
  panel leaves of the screen (system.css), so the screen ends in the photograph, not an empty band:
  keep it a `.pl-photo`, the last child of the split. Hours, address and directions are never only in the footer.
- **Map** only when the brief gives the street: `fx-map` baked still (`effects-creative.md`) in the
  photograph's frame, the pin on the street line; never an embed, a contour or a dot pattern.
- **The offer** opens with a head row: the h2 on the left line, one line, 40 characters at most
  (32/40; 24/30 at 390); at its right, on its baseline, one 16px line and a link ("Full menu", "See
  all"); 56px to the content.
  - **Menu or prices** (drinks, a bakery counter, repairs, bouquet sizes, classes): the groups with
    the offer's dealt composition (Designed variety): `strip`: three groups on span-4, the strip of
    four details under them; `pair` or `tall-small`: two groups on span-3 at the left, the
    photographs on the right span-6, their top level with the group labels; the two groups hold
    the same number of rows (4 against 5 fails `row-lines`, SR-7: 245/303px). A group: a 13px label
    (`.t-label`, weight 500, ink), 12px of air under it and no rule (a rule under a label fails
    `section-air`, SR-3: parts are told apart by air and weight), then `.rows` (each row closes
    with its own 1px rule, none above the first): the name at 16/24/500 left, the price right in tabular
    figures, an optional description at 16/24 muted; rows 44px (64 with a description), at most 6
    with descriptions or 8 without, the rest behind the head row's link. Always text, whole, prices
    visible: never an image, a PDF, tabs or an accordion. At 390 one column, the photographs after
    the first group.
  - **Rooms:** h2 "Rooms and prices", the side line "Breakfast 8 to 10. Check-in from 15, check-out
    by 11." Each room: a 4:3 photograph of the whole room, straight-on, window light; 20px; the name
    (`h3.t-card`, 20/28); the facts at 16/24 muted ("2 guests · 18 m² · garden side"); the price
    from with its season at 16/24; a "Book this room" link. `row`: three rooms on span-4 (384x288)
    or four on span-3 (282x212); two rooms always `side`. `side`: the head as the first cell at the
    left line, top-aligned with the tiles (two rooms span-4; three span-3; four: rooms 2x2 on span-4,
    `--h: 2`). Five or six rooms: rows of three on span-4 in a two-screen section. At 390 one column,
    342x256, 48px apart.
  - **Goods** (beans, bread, books, parts, bouquets): four linked cards on span-3, 1:1 at 282x282
    (bouquets 4:5 at 282x352), one ratio per grid, one backdrop, angle and light. Each card a flat
    fill one step off the ground or a 1px hairline, no shadow, radius or pill; inside its padding
    under the photograph only the name (a two-line slot, 16/500) and the price; an outline Add
    button aligned across the row where it sells online. One or two full rows. At 390 two-up at 165,
    four or six, then a full-width button to the range; no swipe row.
- **The place** (dealt): one of the five compositions under the head row (Designed variety), `wall`
  (the head row, then a wall of photographs from line to line, gap 0 or 2px) or `story` (6/6, text
  left: the h2 on one or two lines, three to six lines at 20/30 on who runs it, since when and what
  exactly, one link; a 4:3 photograph of people at work right, 588x441). One story row a page. No
  names under the photographs. At 390 `wall` two-up, `story` text first.
- **Orders** (cakes, a bike service, weddings, classes): three kinds on span-4 under the head row,
  or two beside the head in the first span-4. Each: a 4:3 photograph of this business's own goods
  (384x288), a 1px hairline, a 13px label, the title at 20/28, one or two sentences at 16/26 with the
  lead time, where to collect and the price from, one text link with an arrow. A florist's events
  kind says what to send: date, venue, guests, budget.
- **Booking** (rooms, or classes with dates): the head row ("Book a room"; "We reply within a
  day."), then a 4:3 photograph on span-6 (588x441) and beside it the form on `--g-alt`, the same
  height, 48px padding: arrival and departure on one row, guests and name on the next, email, the
  main action, the reply line at 14px. Text fields, not `type=date`, on a page not in English. Never
  a photograph, texture or glass under the form. A booking system the brief names replaces the form.
- **Close:** `close-photo`: the h2 (eight words at most), one line ("Open today 7:30 to 16:00"), the
  main action, a 1:1 photograph never used above and never with words on it. On `colour-band` it
  sits on `.ground-brand`, every word at 7:1 (`backgrounds.md`), the button inverted.
- **Footer:** `footer-visit` (the address at 32/40 on span-7, linked to the map search, with one
  line on the way there and no button, the hours from the split line with today marked, the nav
  row, the legal row with the one credits line; then the name set wide across the `.wrap` in the
  display face at 400, at most `12vw`, except on `colour-band` or with the `name` moment) or
  `footer-columns` (Visit, Contact as given, the nav's words, delivery or check-in or the
  newsletter; the legal row).
- **Phone bar** (`nav.actionbar`, required): the order or booking as one full-width button; without
  either, Get directions (primary; "See the area" when the brief gives no street) and Call (secondary, only with a
  phone the brief gives). system.js keeps it off the phone's first screen until the hero's button has scrolled away,
  and away from any screen that already shows one of its actions (`system.md`, Nav; `copy.md` rule 5).
- **Notice line** (a florist's delivery cut-off, changed or holiday hours): one still 14px line with
  a number above the h1 (`layout-v4.md`), repeated where the fact belongs; never rotating.
- **Splits** 6/6, text left, top-aligned, never mirrored; on a phone the text first.

### Order by trade

Each starts hero, visit; the rest in this order, 4 to 6 screens:
- **Cafe:** menu as text with its composition; the place (its composition or a story row); beans
  or goods only if sold.
- **Bakery:** what it bakes (goods with prices); orders (one card per kind); the process (its
  composition, a `strip` or `trio`, one screen at most). Several shops: a ruled list, each with its street.
  Under 8 frames (the library deals a bakery 4) it is the short page (`sections-place-short.md`).
- **Guesthouse or small hotel:** the hero is the landscape of its region when the brief names one
  (a remote house is sold by where it stands, as Fogo Island Inn is); location as the visit (how to
  arrive, the `address` moment fits); rooms; the house (shared spaces and breakfast in its
  composition, `bleed` for the land around it, no labels); booking. Check-in and check-out beside the rooms and in the footer.
- **Shop or bookshop:** new in (goods with Add); categories as a plain text list; one story row; the
  footer with each shop's address and hours and the newsletter. Nav: four to six category words (`system.md` Nav; four on nav-split).
- **Bike shop:** visit and workshop (usual repair turnaround); workshop prices as ruled rows with
  "Book a service"; new in (cut-outs on white, name and price); brands as a plain text list; story.
- **Florist:** a notice line with delivery area, cut-off and price; delivery and visit as screen 2;
  bouquets (four 4:5 tiles, each with a price from); weddings and events (three photographs of real
  installations, what to send); workshops as ruled rows.

### Look

- **Palette, dealt by trade:** `start.mjs deal --page place --trade <trade>` deals three palettes
  made for the trade (`library/palettes.json`, `trades`: a cafe, a bakery, a guesthouse, a yoga
  studio and a bike shop each have their own), away from the last builds, so two cafes never share
  a ground and an accent. Only grounds that fit a place come (light, low saturation: the `--g-main`
  rule in `backgrounds.md`). Take the first, then `start.mjs css --page place --palette <id> --type
  <pairing>`; the next only when the first clashes with the client's own logo or photographs.
  Plan line 2 names it with one sentence on why it fits the trade, from what the palette answers
  in it ("flour-terracotta: a flour-white ground and the terracotta of a bread oven's tiles"),
  never a fact the brief does not give. The client's own colours (a painted shopfront, a logo, a
  bag label the brief gives) replace the deal: `start.mjs brand --bg "#.." --ink "#.." --accent
  "#.." --type <pairing>`, the ground from its walls, paper or shopfront (colours quoted: a bare `#`
  starts a shell comment).
- **Grounds:** the palette's ground and surface, one full surface band at most; one brand band
  (`backgrounds.md`); no dark section except that band (the nav bar may take the dark ink). Flat
  colour only (`backgrounds.md`).
- **Accent:** the palette's one accent on the primary button, the focus ring and the `colour-band`
  close, as `start.mjs` prints it (`--p-action` and its label). A client's own colour through
  `brand`: darken it in steps until its label passes 4.5:1 and it passes 3:1 on both grounds.
- **Type:** the first pairing `start.mjs deal --page place --trade <trade>` prints (it puts the
  trade's group first), display 400, text 400 and 500: a serif head with a plain sans for a bakery,
  restaurant or guesthouse; one plain sans in two weights for a shop, bike shop, florist or studio;
  a soft sans for a cafe or a yoga studio. Sizes in `layout-v4.md` section 5.
- **Motion:** the hover layer only (`motion.md`), and it must show: the nav words and links draw
  their underline, a linked photograph zooms 1.03 inside its frame while its card lifts 2px,
  buttons step and press, arrows move 3px. On load the hero enters once (`motion.md`); on scroll only
  the dealt moment's own section moves (`moments.md`); nothing else moves by itself.

