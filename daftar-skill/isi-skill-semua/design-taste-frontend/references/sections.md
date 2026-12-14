# Sections

A page is built from its kind's plan; a deal changes the parts a template would fix. Every id has a
recipe in `sections-library.md`. What each kind may carry: `SKILL.md` sections 1 to 3 and
`effects-usage.md`. Heights and edges: `layout-v4.md`. Kind-only detail is at the end.

## 1. Plan in screens

Write the plan first: line 1 the kind, line 2 the deal, then one line per section: its id, its one
idea, its picture, its screens (1 or 2, from the content height: `layout-v4.md` section 2) and,
on tech, the section that holds the effect, the scene or a moment.

- **Every section shows the real thing:** a photograph, a portrait, real icons, the client's UI, a
  diagram card or (tech only) the effect. A section without a picture is allowed only for a price
  list, an FAQ, a specs table, a booking form or a dealt statement moment's own section, once each,
  and two picture-less sections are never neighbours (the short page with no photograph, its
  statement hero, its statement moment and its one section, is the one exception, section 4). A
  quote needs a face or merges into the section above. The picture takes a real share: half a tile
  or more, 50/50 in a split, a whole screen as a layer. The close is its own picture (a photograph,
  the big button or the name set wide).
- **One object never carries the page** (in testing: a robot arm in six sections and a game's
  salvage rig in six, each "one object six times", both capped at 4 to 4.5). The object shown whole
  (the product's photograph, a game's key art) leads the hero and **at most two more sections**;
  every other picture section is carried by another kind of visual the brief supports, from its row
  below, no kind more than twice. A new angle, a recolour or a crop of the whole is the object
  again; a use photograph counts as use only when its setting fills the frame (the bench, the
  street, the room, half the picture or more; the object one thing in it). Write each plan line's
  kind; three object lines at most.

  | Kind | the object whole: hero + 2 | carries the other sections |
  |---|---|---|
  | Software | the `app-frame` | UI fragments of its subject, a diagram card, real tool icons, a type moment, a named quote with its face, the effect or scene |
  | Gaming | the client's key art (none: the setting's photograph under the game's name) | the world (in-engine shots, else setting photographs), the crew at work (screenshots), trailer frame, screenshot strip, a type moment, real platform marks |
  | Tech hardware | the product (photograph, the client's CAD render; a render only when the brief asks for 3D) | its use (at a bench or in its place), parts close up, motion video frame, a diagram card held still, a type moment (one figure large), a trade context photograph (workshop, lab) |
  | Product | the product (photograph; a render only when the brief asks for 3D) | its use (loaded, carried, at home), people with it, close-ups of its parts, a diagram card held still, a type moment, a context photograph of where it lives |

- **The client's own assets get designed slots.** A trailer, key art, in-engine screenshots, CAD
  renders, an exploded model or a motion video the brief names each gets a slot that reads finished
  now: the frame at the file's final ratio, holding a stand-in photograph (a kept live-search frame
  of the game's setting or the product's kind in use, `photos.md`; a kit render still only when the
  brief asks for 3D), named in a comment for the client's file, never empty, grey or broken and
  never a line saying the file is missing. The slots (`sections-library.md`, client-slots): the
  **trailer or motion video frame** (a real `<video>` with a stand-in poster, a play control only
  when there is a page or file to play), the **screenshot strip** (three to five stand-in
  photographs of the setting, framed like captures), the **CAD or render frame**, the **exploded
  frame**; key art fills the hero's stage. The report lists every slot, its file and its stand-in.
- **One idea per section,** one h2, one action at most besides the main one (a pair only in the
  hero, or where a product needs "compare" beside "buy"). A two-screen section holds one list,
  table or form, or one idea in two groups, never two ideas.
- **The main action** reads the same, word for word, in the nav, the hero, the close (or the
  booking) and the phone bar, and nowhere else as a filled button (a place whose action is Get
  directions keeps it out of the nav, section 4).
- **Merge short blocks:** a quote, logo row, stat row or FAQ that alone would hold under 495px (464
  at 390) goes into the section above as its last element, 64 to 96px under its content, with no
  heading or ground of its own. An FAQ that reaches 495px with its answers open is its own section.
- **Repeats:** a card layout (2x2, bento, three cards, split card, open tiles) at most twice a
  page, neighbours never the same; on software, product and service a calmer section (quote,
  prices, FAQ) after at most two visual ones, the back third calm before the close. Repeat the
  scaffold (head, padding, ground logic) so it is learned once.
- **Proof as small exact objects,** only from the brief: a named quote with a face, a footnoted
  figure, press lines, a rating line, real customer logos with permission. No big stat rows, filler
  strips, check-icon lists or logo walls.
- **Two boxes deep at most:** a card and its picture panel, or a panel and its UI. A card whose
  panel holds UI: `.card--open` (no box) or `.panel--flush`.
- **One page, real links:** every nav word, button and footer link to an `#id` on the page, the
  logo to `#top`. The main action goes where it is done: the booking or order id, `#visit` for Get
  directions, or, with no form or booking system, a `mailto:` on `.example` (`copy.md`). Never
  `#contact` from outside the footer (`footer.closing` carries it; the checker WARNs). Privacy,
  Terms and Imprint: small pages you write (Imprint only with the company's own details) or left
  out. Never `/contact`, `/[page]` or a bare `#`.
- **At 390** the page keeps the desktop's grounds, photographs and order, each photograph after its
  text.
- **At 768 and 820** (the judges' tablet, held upright) plan the screens again: each section's
  stacked content within its screens (832px a screen at 768x1024), else two screens there or less
  that stacks; the first screen ends on a whole picture or a clear bleed (`layout-v4.md` sections 2
  and 3). Write the tablet count on the plan line when it differs ("2 at 768").

## 2. The deal

Deal the parts a template fixes from your kind's lists, never by taste:

```bash
node -e "for(const l of process.argv.slice(1)){const o=l.split('|');console.log(o[Math.floor(Math.random()*o.length)])}" "<nav>" "<footer>" "<close>" "<rhythm>" "<buttons>" "wordmark|initial|arc|ring|stack|dots"
```

The hero comes from `assets/layout/deal.mjs` and the pairing from `start.mjs` (`layout-v4.md`),
never from this line; a place takes the place hero. Write the results on plan line 2 and in the
comment at the top of `<body>`, and build exactly those. Deal one part again only when its recipe's
"use" does not fit. With no photograph to show, these dealt parts do not fit, and each is dealt
again from its own list without them, never drawn: `nav-cards` (and any nav panel of photograph
cards) to `nav-split` with no panel, or `nav-centre`; `close-photo` to the head row of `close-word`
without the name (the h2 and one line on the left, the main button on the right, both on the
`.wrap` lines); `media-band` to `space` (a game without art keeps it: a photograph of its setting
is the layer); a place's hero to the `statement` hero on `.ground-brand`. Write the change and its
reason on plan line 2.

- **Nav** (one fixed, opaque bar on the `.wrap`; `system.md`): `nav-mega` (link columns and one
  picture card in the panel), `nav-cards` (three or four picture cards), `nav-centre` (the words in
  the middle), `nav-split` (the words left, the name in the middle). `nav--tone` puts the bar on
  the inverse ground (tech only).
- **Footer** (`footer.closing` row 2): `footer-columns`, `footer-dark`, `footer-statement` (the lit
  ground, tech only), `footer-visit` (a place or a service with a door).
- **Close** (`footer.closing` row 1): `close-type` (the h2, a line, the big button across the
  `.wrap`), `close-photo` (the head row, then the client's photograph down to the links),
  `close-word` (the h2 and the button, then the name set across the `.wrap`).
- **Rhythm:** `dark-band` (one `.ground-inverse` section at the page's middle or later, holding the
  strongest visual), `media-band` (one full-width photograph layer section mid-page, never on a
  place), `surface-pairs` (one `.ground-surface` band of one or two sections), `space` (one ground,
  sections parted by space only), `brand-band` (product: one section in the brand's own colour,
  `.ground-brand`, in the second half). No hairline rhythm.
- **Buttons** on `<html data-buttons>`: `solid`, `pill`, `tonal`, `arrow`, `block`.
- **Mark** beside the name in the nav and footer (`system.md`); a client's own logo replaces it.

## 3. The plans

Optional parts in brackets; each list is the page order. Tell it as a story: say it, show it, prove
it, let people explore. Tabs only on software, click only.

**Software** (and AI, developer tools, fintech). nav, hero, [logo-row docked in the hero],
**app-frame** (the product big: its list beside the open item in one app window across the
`.wrap`, as section 2 or 3; `sections-library.md`), two or three feature sections in different
layouts (features-2x2, bento, split-text-left, tabs-tour, chapter, steps), [integrations as a
`fanin-warehouse` or `hub-tools` diagram card; integrations-grid only for 9 or more tools the brief
lists], [quote-stat or customer-proof-row, from the brief; with neither, the calm section is
pricing or the FAQ], [pricing-three, pricing-two or comparison-table], faq, footer.closing.
Pictures: the client's screens as live HTML, else `assets/ui` fragments rewritten to its names,
each showing the product's own subject (`cards.md`: a code-review tool shows a red and green diff
with its Accept action); diagram cards; real icons. Effect, moments and scene: `effects-usage.md`.
Nav `nav-mega|nav-cards|nav-centre` · footer `footer-dark|footer-statement|footer-columns` · close
`close-type|close-word` · rhythm `dark-band|surface-pairs|space` · buttons `solid|pill|tonal|arrow`.
Never: stock people at screens; an object render in place of the product; a page whose product
shows only as small fragments centred on coloured panels (in testing: about 3.5 points under
Linear).

**Gaming** (a game, a studio launching its game; page type software, site-kind gaming). nav, hero
(the game, named), [the trailer frame], the world (one or two sections, full bleed), what you do
(the screenshot strip as three to five open cards, one verb each, sail, salvage, rebuild, each
with its capture), [a system of the game as a diagram card: matchmaking, saves, stores], platforms
and editions (the real store and platform icons, prices from), [press lines or a quote the brief
gives], [faq], footer.closing with the main action (Add to Steam wishlist, Pre-order). In testing,
an unnamed game with an abstract effect for key art lost 3.5 to 5.5 to one with a launch date, a
scene of its world, feature cards and real platform icons. Hero naming, key art, the no-art path
(type over a setting photograph, never an effect or random object) and platform marks:
`sections-gaming-product.md`.
Nav `nav-mega|nav-centre|nav-cards` · footer `footer-dark|footer-statement` · close
`close-word|close-type` · rhythm `dark-band|media-band|space` · buttons `solid|pill|block`.
Never: a hero that never names the game; an abstract effect, pattern or `statement` hero in place
of key art; UI fragments from `assets/ui` (no UI kit on gaming), a dashboard, SaaS widgets on
panels; a toy object of another kind, a drawn SVG or an empty panel in place of the world; stock
players at screens.

**Product.** nav, hero, the range or line-up within the first three sections, two or three feature
sections (one benefit each, each its own composition), specs (`rows--spec` or comparison-table),
proof (a review or press line the brief gives), [visit-map for a showroom], [faq, five questions
at most], footer.closing with the newsletter. Every main section shows the product's world, two or
three photographs a screen (one per feature section of the part it names; a grid of 4 to 8
cut-outs on one backdrop): the product whole in three sections at most (section 1, One object),
its use, its parts and the people with it in the rest. Prices are "from" prices on cards or in a
table, never a plan table or a monthly switch; only prices the brief gives (none given: "Price on
request" or no price, `copy.md`, What may be assumed). Photographs first: the client's, else
stand-ins. A technical product (site-kind tech) may take the effect; any other product takes no
effect; a render on either only when the brief asks for 3D or a render. The seven rules, the
no-photographs stand-in path and the render path: `sections-gaming-product.md`.
Nav `nav-cards|nav-split|nav-mega` · footer `footer-columns|footer-dark` · close
`close-photo|close-type|close-word` · rhythm `dark-band|brand-band` (one contrasting ground) ·
buttons `arrow|solid|block|pill`.
Never: a photograph of something else; screens of an app the product does not have; logo rows;
tabs; anything that apologises for what is missing; the product mid-size in a grey panel; the
product whole in more than three sections; one view twice; a promise not shown; a colour offered
and never shown; a fact twice.

**Service** (clinics, firms, agencies, studios, trades). nav, hero, services-list (one line and a
price from when given; a peek-list when each service has its own photograph), work (3 to 6 project
photographs, or photo-pair, one per case), steps, people-row, proof (a quote the brief gives),
[pricing-two or a `rows` price list], [faq], booking-form with the address, footer.closing.
Pictures: the work, the team at work, the rooms, one or two a screen; real icons for tools really
used.
Nav `nav-mega|nav-split|nav-centre` · footer `footer-visit|footer-dark|footer-columns` · close
`close-type|close-photo` · rhythm `surface-pairs|dark-band|space` · buttons
`solid|tonal|block|arrow`.
Never: product UI the firm does not run; stock handshakes; logos of invented clients; tabs.

## 4. Place

Cafes, bars, bakeries, restaurants, guesthouses and small hotels, shops, bookshops, florists, bike
shops, local studios (pottery, yoga; a creative agency stays service; a visited maker who also
teaches or sells online stays a place: the door decides, the web shop is its goods section).
`<html data-type="place">`, `<meta name="page-kind" content="place">`, place CSS under
`html[data-type="place"]`. Still photographs, type and flat colour carry the page; around them one
ground, one ink, hairlines, one button style. Where a recipe and this section differ, this wins.
References for the feel (never copy one): Daunt Books, Prufrock, Bourke Street Bakery, Gail's,
Tartine, Bonanza (a still where Bonanza has film).

**Never on a place:** an effect, WebGL, canvas, CSS gradient, grain, glass, print, scene, a moment
other than the one (two on a long page) `moments.mjs pick --page place` deals into its own section,
a loop, count, UI fragment or diagram; feature or plan cards, tabs, accordions, switches, logo
rows, timelines, fact strips (address or hours as labels), a calendar card, a map of a street the
brief does not give; a rating, review, figure or quote the brief does not give; words on a
photograph, a rounded or filtered photograph, a see-through or blurred nav; outline, pale, blurred
or rotated display type; SaaS furniture (a two-tone headline, a filled-plus-outline pair, a dotted
timeline rail, a carousel); a dark section except the one brand band.

**Lengths** (only these meanings everywhere in the skill; the count, the no-client-photographs
draft path and photographs by section: `sections-place.md`, Plan and length). The nav is not a
screen; `footer.closing` is one; a 2-screen section counts two.

- **Full page,** 12 to 20 photographs, 2 to 3 a screen, at most 6 screens: hero, visit, the offer
  (a second offer may follow: a roaster's beans after the menu), the place, then orders or booking
  when taken (last before the footer, its cards or form in place of the close), footer.closing.
  Over 6 screens drop the place, never the booking.
- **Compact page,** 8 to 12 photographs, 4 or 5 screens: hero, visit, the offer, [the place],
  footer.closing.
- **Short page,** under 8 usable photographs: 3 screens, 2,700px at most at 1440,
  `<html data-page-mode="short">`; its build is `sections-place-short.md`.

**The deal** is the whole place line in `sections-place.md` (The deal), read in its order: nav,
footer, rhythm, buttons, mark, the offer's composition, the place's composition, the type moment,
the rooms layout. The hero and the splits are never dealt; the close is `close-photo` while a
photograph is left to show (else the re-deal of section 2).

**Variety without effects:** never two sections built round one picture. The visit keeps its 6/6
split with one photograph; every other photographed section takes one of the five compositions
(`bleed`, `pair`, `trio`, `strip`, `tall-small`), offer and place different, neighbours never the
same; text beside a single photograph once a page besides the visit. One type moment
(`address|name`), visible hover, one main action a screen, list text at 16px, one credits line:
`sections-place.md`, Designed variety without effects.

**The sections** (hero, visit always screen 2, map, the offer as menu/prices, rooms or goods, the
place, orders, booking, close, footer, phone bar, notice line, splits), **order by trade** (cafe,
bakery, guesthouse, shop or bookshop, bike shop, florist) and **look** (palette dealt by trade,
grounds, accent, type, motion): `sections-place-sections.md`.

## 5. Visuals

- **UI** (`cards.md`): paste `assets/ui/<name>/fragment.html` into its recipe's slot; rewrite every
  name, number, subject and logo, and a loop's arriving text in `data-ui-opts` (its `meta.json`
  `edit`). A pasted sample mark `<img src="assets/ui/icons/x.svg">` becomes the client's tool,
  `<img data-icon="<id>" src="assets/icons/<id>.svg" alt="">` (`icons.mjs scan --colour` fetches
  it). The product UI shows its own subject, never a stand-in fragment. `data-ui-load` (kit sample
  text): drafts only. None on gaming.
- **Diagram cards** (`diagrams.md`): when the point is how things connect; tech 0 to 2 with pulses,
  product and service one held still, place none.
- **Real icons** (`icons.md`): every tool, app or file type the page names, in its own colours; on
  other pages only tools the client really uses.
- **Shader grounds** (tech only): the one effect and the card group's still grounds
  (`effects-usage.md`).
- **Photographs** (`photos.md`): the client's, else `photos.mjs pick`; every `<img>` carries
  `data-source` and `data-subject`.

## Detail Files

All in `~/workspace/custom-skills/design-taste-frontend/references/`. Open with `muse.read`.

- `sections-gaming-product.md` — Gaming hero naming, key art, no-art path, platform marks;
  Product seven rules, no-photographs stand-ins, render path. Open for a gaming or product page.
- `sections-place.md` — Place count and draft path, photographs by section, the deal line, and
  designed variety (five compositions with exact sizes, type moment, hover, action limits).
- `sections-place-sections.md` — Place sections at the 1200 column, order by trade, and look
  (palette, grounds, accent, type, motion). Open with `sections-place.md` for a place page.
- `sections-place-short.md` — The short place page under 8 photographs, its moment and tablet
  CSS. Open when the count makes the page short.
