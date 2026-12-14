# Section library

The recipe of every section id in `sections.md`. This file holds what every recipe assumes and an
index of the recipes by job; the full recipe (the numbers at 1440 and 390, the copy with an
example, the visual, the motion and the mistakes the checker or a reviewer catches) lives in the
detail files listed at the end. Read only the recipes you use. A place page follows `sections.md`
section 4 wherever it differs.

## What every recipe assumes

- **Frame.** `system.css` at 1440: `.wrap` 1280 at x 80 (a place 1200 at x 120), gutter 24, h1 72,
  h2 48; at 390: 342 at x 24. Every section is one or two screens, its h2 first, `--padt` under its
  top (`layout-v4.md`). Never add a number the system lacks; a missing value becomes a token.
- **Splits** are the page's one split pair, text left and the visual right, top-aligned
  (`.grid`, never `.grid--middle` on a split), never mirrored; on a phone text first.
- **Cards.** `cards.md` builds the card, its panel, the ground and the UI on it, and wins over
  anything in a recipe except the depth rule: two boxes at most. A card whose panel holds UI is
  `.card--open` (no box: its words on the page ground, the panel under them with four round
  corners) or runs its panel flush (`.panel--flush`); an inset panel holds only a picture. From 640
  to 1023 a card with a panel takes the full row; from 1024 to 1279 span-4 cards with a panel go
  two-up, so a span-4 panel is never under 304px.
- **Grounds in frames (tech).** The page has one effect and one card group's still grounds
  (`effects-usage.md`). Where a recipe says "the card ground", it means that group's dealt id
  with its own seed per panel; "the effect" means the page's one effect, only in the hero or the one
  `[data-visual]` frame. Every other frame takes the lit ground plain (`.frame--lit`), a flat
  `--g-alt` panel, a photograph or a diagram. Product, service and place frames hold photographs on
  flat colour: never a code ground.
- **Fragments** are pasted from `assets/ui/<name>/fragment.html` into their slot and rewritten:
  every name, number, subject, app and logo becomes the client's (`data-ui-load` shows the kit's
  sample text: drafts only). They sit in a `.stage` at their true size (`meta.json` `size`,
  `fluid`), never scaled, at the place the recipe names (else `meta.json`'s `place`). A `.fit` slot
  takes only a fragment whose minimum width fits it (`cards.md`): 324 in a 2x2 card at 1024, 256 in
  a span-4 card. The edge rule (every edge 24px clear, or cut by 24px or more with a fade) holds at
  1440, 1280, 1024 and 768; move `--ax`/`--ay` until it does. On the phone cards.css places each
  fragment 16px in, its top at `--ay-sm` (24px unless set).
- **Motion.** Fragments hold their finished picture; the one loop of a card group, split or wide
  frame carries `data-ui-loop` and its pause button; below the hero two loops are never on one
  screen; nothing moves because the page scrolled. Every timing: `motion.md`. Other kinds: no loops.
- **Classes.** Only the system's, cards.css's and the kit's. Where a recipe needs one more rule it
  says "page CSS"; that only ever sits inside a visual, plus a place's visit panel (`sections.md` section 4).
- **Photographs** lead every main section of a product, place or service page: the client's own,
  else picked with `photos.mjs` (`photos.md`), one look, shown plain, credited in the one footer
  line. No caption, name, price or link line under a bare picture: a sold item's name and price sit
  inside its card's padding.
- **Names** in the examples (Ferrow, Rotaro, Kestrow, Ledgewick, Clausewise, Fenn, Halden...) are
  invented to show the form. Copy how they are written, never the words. Proof, quotes, customers
  and figures come only from the brief (`copy.md`).
- **Logo, buttons, links.** `.nav__logo` holds the client's SVG, else the dealt mark and the name
  (the same in the footer). Buttons take the dealt look from `<html data-buttons>`; the nav's main
  action is `.btn.btn--primary` at the one button height (`system.md` Nav). Nav words, buttons and footer links go to `#ids`, the logo
  to `#top`, Contact to `#contact`; Privacy and Imprint to pages you write, or left out.

## Navigation

All four share the bar in `system.md`: fixed, opaque, 72px (56 on a phone), a 1px hairline, the
same at every depth; a panel opens after 150ms of hover with a fade and a 6px drop, a click on the
word goes to its section, never `preventDefault`. system.js adds the phone sheet, Esc and
`aria-expanded`; never write a second handler.

- `nav-mega` — the company's map one hover away: the product grouped by what the visitor wants,
  each link named and explained in one grey line, the newest release in one picture card. Software
  with 6 to 12 feature pages, or a company with several product lines.
- `nav-cards` — two to four distinct products as picture cards with a plain name and one line;
  resources as plain link columns. A company with two to four products that each have a screen or a
  real photograph, a studio with three service lines and real work, or a place's offer (four
  photograph cards).
- `nav-centre` — the quietest bar: the words in the middle, the logo on the left line, the main
  action on the right line. Software and services with four or five plain words.
- `nav-split` — a place, shop, restaurant or studio people visit: the name in the middle, three
  short words on the left, the main action on the right. One word (Rooms, Menu, Classes, Shop)
  opens the panel with photograph cards of what is offered.

## Heroes

The ten heroes and the place hero, with their numbers at 1440 and 390, are in `layout-v4.md`
section 3; paste the dealt one from `assets/layout/hero-<id>.html` and rewrite its words and
pictures. What the recipes add: the copy (h1
names category and buyer or place in 2 to 8 words; sub-line 15 to 30 words with one hard fact, a
place 80 characters with today's hours; the primary a verb and an object, word for word in the nav,
the close and the phone bar, and one quieter action, a place none), the pictures (photograph,
app phone `.device` 280x570, one window, a technical product's object; app buttons in text, never
store badges), window heroes (at most two pieces, main may loop, never tilted, scaled, sample text
or a lone centred fragment) and the drawing (only a dimension figure beside a product's specs on a
page whose photographs already show the product; never the hero, the only picture, on hardware, or
on a page without photographs).

## Proof

Proof only from the brief: real customers, quotes, reviews, press and figures (`copy.md`). Without
it, leave proof out; never invent it.

- `logo-row` — real organisations that use the product, docked under the hero's content (software
  and product only), only the client's real customers whose logos may be shown. Still: no marquee.
- `quote-stat` — a named customer the brief gives says what changed, beside one number that backs
  it up. Merged into the section above when it would hold under 495px (`sections.md`).
- `customer-proof-row` — three named customers from the brief, one measured result each. B2B
  software, studios, products sold to businesses.

## Features

- `product-statement` — one plain paragraph on what the product is and what makes it different,
  then the product in one wide picture with three facts. Products (never on a place), never
  straight after a hero frame of the same width. A product or hardware with no photograph shows a
  stand-in photograph of its kind; its product render only when the brief asks for 3D.
- `features-2x2` — what it does, in one screen: four features of equal weight, each with its own
  small working visual. When one feature matters more, use the bento. Not `calendar`, `doc` or
  `code` in its cards.
- `bento` — one main feature large and four small. Software with one lead feature, or a product
  with real photographs of its main part and four details. Never two loops in one bento.
- `split-text-left` — one thing the product does, in a few sentences and three facts, beside a
  picture that shows exactly that. The workhorse for software, products and studios; a product or
  service frame holds the photograph, never UI.
- `tabs-tour` — software only: three to six jobs, one at a time, in a frame that stays still.
  Click only, never timed.
- `chapter` — one feature area in depth: a paragraph, a link, a wide frame of the product doing
  it, four feature names. Two to four in a row for a platform; usually a two-screen section.
- `app-frame` — the product itself, big, the way Linear, Cursor and Vercel show it: one real app
  window across the `.wrap`, the list (`window`, always) beside the open item, the app's own
  chrome. Every software page has one, in the hero or within the first three sections. Never on
  gaming, product, service or place. The detail file holds the pane pairing per product kind, the
  markup and the whole page CSS.
- `steps` — how the product is used, in order, each step's result shown. Only with three real
  steps; no arrows or lines between the cards.

## Photographs, rooms, services and people

- `photo-band` — the page's media section (rhythm `media-band`, product and service, never a
  place): one photograph across the screen as the section's layer, a headline on its calm, dark
  part. No scrim, gradient or box; never two bands on a page.
- `photo-pair` — two photographs side by side (inside and out, a detail and the whole, two cases
  of work), one ratio, one light, nothing under them.
- `line-up` — the models or sizes of a product, picture first, each with a price from. No line-up
  without pictures of every model, all at one scale or one camera angle.
- `rooms-list` — rooms, cabins or studios to rent. On a place the rooms are `sections.md` section
  4; a service or product with rooms uses the same tiles, price from with its season.
- `services-list` — what a clinic, firm or trade does, each service with one line and a price
  from: a list beside one photograph of the work, never a grid of icon cards, at most eight rows.
- `peek-list` — a short list beside one photograph that changes to the row under the pointer, the
  focus or a tap. Every row needs its own photograph; with fewer, use `services-list`.
- `people-row` — the people a client will meet, a portrait each, for a service or a small maker,
  only the real team the brief gives, at most eight.

## Sections for a kind of content

- `integrations-grid` — which tools and file types the product works with, by their real
  full-colour icons. Up to eight tools: four cards; the big grid only for 9 or more tools the
  brief lists.
- `calendar-frame` — the dates the product deals with, on the client's real month, beside what
  they are for. Tech only, with real dates; the month shows whole, never scaled or cut.
- `timeline-rail` — four dated moments in order on one line, each with a small panel: releases, a
  history. Software and product only, never a place; nothing on the rail moves.
- `menu-in-type` — a menu or price list in readable type beside a photograph. On a place it is
  `sections.md` section 4 (open groups, no tabs); never only a PDF or an image.
- `visit-map` — where the place is, when it opens and how to get there, with the practical facts
  as two to six rows. On a place the visit section is `sections.md` section 4 and this recipe gives
  only the map: `fx-map` baked from OpenStreetMap only for a street the brief gives, otherwise a
  photograph of the shopfront; never a map embed or screenshot.
- `booking-form` — the one task of a place or service page: send a booking request, at most six
  fields, labels you can see. When the client books through a system, its link is the button
  instead. It posts to `data-endpoint` when the brief gives one; else a `mailto:` on `.example`
  stand-in the report lists.
- `client-slots` — the client's own trailer, key art, in-engine screenshots, CAD renders, exploded
  model or motion video, when the brief says the client has them: each gets a frame that reads
  finished now (a stand-in photograph kept from a live search, or a product-render still only when
  the brief asks for 3D; never mood stock, a drawing or an empty or grey frame) and takes the
  client's file later with one line changed. Every slot opens with one searchable comment naming
  the client's file, and the report lists each slot; nothing on the page says it is a stand-in.

## Price and questions

- `pricing-three` — software: three plans side by side, the middle one recommended, an optional
  monthly or yearly switch; every price carries `data-monthly` and `data-yearly`.
- `pricing-two` — a free and a paid plan, or two fixed prices for a service; what both include
  said once.
- `comparison-table` — plans or models, or the product against how the job is done today, row by
  row; nothing sticky, never sideways scroll on the phone.
- `faq` — the buyer's last questions (price, data, cancelling, formats), 5 to 8, every answer
  open, no accordion. Merged into the section above under 495px.

## Closes

The close is row 1 of `footer.closing` (`layout-v4.md`), on the footer's own ground, never a band of
its own. It asks for the main action once more, word for word.

- `close-type` — one big line and one big primary button. Any kind; no picture: the button is the
  picture. The big button nowhere else on the page.
- `close-photo` — the close for a place, a product or a service: the main action beside a
  photograph of the place or the product in use, never used above, never with words on it. Always
  the close on a place.
- `close-word` — the h2 and the button, then the client's name set across the `.wrap` in the
  display face. Software, product and service (never on a place's `colour-band`).

## Footers

Row 2 of `footer.closing`: the directory on one ground and the legal row (`system.md`).

- `footer-columns` — the quiet footer on the base ground: the company in one plain line, the
  sitemap named and ordered as the nav, the legal row. Software, products, services.
- `footer-dark` — Figma's and x.ai's footer: a dark ground, the name set large, the link columns.
  Software and product (the one dark band at the end).
- `footer-visit` — a place's or a local firm's footer: where it is, set large, with the way there
  and the hours (`dl.hours` with `data-tz`), so a visitor needs nothing else. No button, no map.
- `footer-statement` — the close and the footer as one designed slab on the page's lit ground: one
  big line, one full-width button, then the columns. Tech only.

## Page plans

Five worked deals, one per kind (a game apart from software): software (Fernbill), product
(Brinwood, plus Pellum with no photographs yet), gaming (Kelpmoor, plus the no-art-files variant),
place (Fenn) and service (Halden Dental), each with its dealt values and section order. Yours comes
from the dealers, so the same kind looks different every time.

## Detail Files

Open a detail file with `muse.read` when you use one of its recipes; each recipe file holds the
full recipe — job and use, the numbers at 1440, 1024 to 1279, 768 and 390, copy with its example,
visual, motion and mistakes — under the assumptions and shared rules above.

- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-navigation-heroes-proof.md`
  — `nav-mega`, `nav-cards`, `nav-centre`, `nav-split`; what the hero recipes add (copy, pictures,
  window heroes, the drawing); `logo-row`, `quote-stat`, `customer-proof-row`. Open when the page's
  nav, hero or proof section is being built.
- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-features.md`
  — `product-statement`, `features-2x2`, `bento`, `split-text-left`, `tabs-tour`, `chapter`,
  `app-frame` (including its pane table, markup and page CSS) and `steps`. Open for any feature
  section.
- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-photos-services-people.md`
  — `photo-band`, `photo-pair`, `line-up`, `rooms-list`, `services-list`, `peek-list` and
  `people-row`. Open for photograph, room, service and people sections.
- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-content-sections.md`
  — `integrations-grid`, `calendar-frame`, `timeline-rail`, `menu-in-type`, `visit-map`,
  `booking-form` and `client-slots` (trailer, screenshot strip, CAD/exploded frame, key art). Open
  for those content kinds and whenever the brief names client files.
- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-pricing-closes-footers.md`
  — `pricing-three`, `pricing-two`, `comparison-table`, `faq`; `close-type`, `close-photo`,
  `close-word`; `footer-columns`, `footer-dark`, `footer-visit`, `footer-statement`. Open for
  price, question, close and footer sections.
- `~/workspace/custom-skills/design-taste-frontend/references/sections-library-page-plans.md`
  — the five worked page plans (software, product, gaming, place, service) with dealt values and
  section orders, including the no-photographs and no-art-files variants. Open when planning a
  page's section order.
