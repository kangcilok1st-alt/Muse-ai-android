# Worked page plans

Detail file for `sections-library.md`: five worked page plans, one per kind, with their dealt values and section orders. The assumptions and shared section rules in `sections-library.md` apply to every plan here.

## Page plans

Five worked deals, one per kind (a game apart from software). Yours comes from the dealers, so the same kind looks different
every time. Neighbours never share a layout, splits keep one side, a calm section follows at most
two visual ones, a card layout shows at most twice.

### Software

*Fernbill: invoicing for agencies of 2 to 20 people.* Dealt: hero `split`, `nav-mega`,
`footer-dark`, close `close-type`, rhythm `dark-band`, buttons `pill`, mark `ring`; effect
`painterly-landscape` in the hero frame, card ground `grain-gradient`; one moment,
`word-highlight` (one statement section of its own).

Order: hero (the open invoice as a `doc`, `notify` "Invoice 2041 paid" over its edge),
app-frame (the invoice list in `window` beside the open invoice's thread with its client as `chat`),
features-2x2 (the card ground; `notify` payments matched, `toggles` reminder rules, a lanes
diagram for one invoice split to three ledgers, `chat` a client's question), the statement with
`word-highlight` (its own one-screen section), split-text-left (`files` with real receipts, the lit
ground plain), tabs-tour on the dark band, integrations (a `fanin-warehouse` diagram card with the real icons on its spokes, beside its text),
pricing-three, faq, footer.closing. No logo row: the brief names no
customers; no quote either.

### Product

*Brinwood: solid-oak standing desks, built to order in Porto.* Dealt: hero `photo`, `nav-cards`,
`footer-columns`, close `close-photo`, rhythm `media-band`, buttons `arrow`, mark `stack`.

Order: hero (the desk in a real room), product-statement (the cut-out and three facts: load 120 kg,
height 65 to 130 cm, delivery in 3 weeks), line-up (three sizes from €1,290), split-text-left (the
oak top: a photograph of the grain), photo-band ("Built to order in Porto"), split-text-left again
(the handset with its presets: a photograph, since a product never shows UI it does not have),
specs (`rows--spec` beside a photograph of the frame), proof (a review the brief gives, merged),
faq (four questions), footer.closing. Flat grounds, no effect; the hero's entrance and one dealt moment in its own section.

**With no photographs yet** (*Pellum, a desk lamp*): the lamp is shown in photographs, never
hidden and never a render by default. `photos.mjs search "desk lamp"` and `"desk lamp detail"`
give the stand-ins: a desk lamp of the same build whole, its dial or joint close up, a lamp lit on
a desk at dusk, no maker's name readable, one grade. The hero (`deal.mjs --type product --has
photo`) holds the lamp whole; product-statement shows the dial close up with three facts (parts);
what it does as a split (the warm pool of light on a desk, the lamp cut by the frame's edge; use);
how it is used as three steps; specs as `rows--spec` with the real icons of the component brands
the brief names; ordering as a live order card (the finishes as named swatches, delivery, the
price): the lamp whole twice, never in every section; faq; footer.closing. Flat grounds, no
effect, no drawing, no line about missing photographs; the report lists every stand-in and the
shots to take. Only a brief that asks for 3D (a configurator, "show it turning") gets its product
render (`effects-objects.md`, Product renders) on the `product` stage instead.

### Gaming

*Kelpmoor: a co-op sailing game on a drowned coast, coming to Steam.* Dealt: hero `film` (the
trailer the brief supplies), `nav-centre`, `footer-dark`, close `close-word`, rhythm `media-band`,
buttons `solid`, mark `wordmark`; effect none (the trailer is the hero's motion); one moment,
`letters-assemble` (a statement of its own).

Order: hero (the trailer's poster in the cinema frame, plays on a click; h1 "Kelpmoor, a co-op
sailing game"; "For 1 to 4 players. Coming to Steam in spring."; "Add to Steam wishlist"), the
world (two in-engine shots as a photo-pair, one grade), the statement with `letters-assemble`, what
you do (three open cards, one verb each with its in-engine shot: sail the drowned coast, salvage
the sunken towns, rebuild the harbour), the world again as the media band (key art full bleed, the
h2 on its calm sky), platforms and editions (the real Steam, PlayStation and Epic Games marks,
`icons.mjs apps --tag gaming`; Xbox and Nintendo are in no permitted set: name the console in
type, never a drawn mark; prices from), faq, footer.closing. No UI fragment, dashboard or widget
anywhere.

**With no art files** (named but not supplied, or none): the hero is type over a photograph of the
setting, never an effect or a random object in its place. `photos.mjs search "flooded village"`,
`"harbour at dusk"`, `"fishing boat at night"` give the stand-ins, kept at full size: one grade,
nothing readable, no faces. Dealt `deal.mjs --type software --kind gaming --has setting`: hero
`photo`, the widest calm frame (water at dusk under a dark sky) full bleed, h1 "Kelpmoor, a co-op
sailing game" set large in the box, "Coming to Steam in spring." and "Add to Steam wishlist" under
it. Then the trailer frame (client-slots: the harbour frame as the poster, the play control to the
trailer on the store page the brief gives); the world: a second frame full bleed on the dark band,
the h2 above it; what you do: the screenshot strip as three open cards, each a verb over one
stand-in frame, 16:9 (client-slots); a section holding the dealt moment; platforms with the real
store icons; faq; footer.closing. The one effect, when dealt, stands in a section of its own,
never on a photograph. Nothing says "stand-in"; each slot names the client's file in its comment.
The report names every stand-in and the art to replace it. A rendered sloop and pier
(`effects-objects.md`, Product renders) only when the brief asks for 3D.

### Place

*Fenn: a pottery studio and shop on Karl-Heine-Straße, Leipzig-Plagwitz.* Dealt: `nav-split`,
`footer-visit`, rhythm `surface-pairs`, buttons `block`, mark `arc`, the offer `tall-small`, the place
`trio`, the type moment `address`, rooms none.

Order: the place hero (the workshop in morning light; "Pottery classes in Leipzig-Plagwitz";
"Wheel classes on Saturdays, open studio Tuesday to Sunday from 10."; "Book a class"), visit
(screen 2: "Karl-Heine-Straße, Plagwitz" set large across the `.wrap`, linked to the map; the week's
hours; step-free entrance; the shopfront 4:3), the offer on the surface band (classes and prices as
two open groups beside `tall-small`: a class at the wheel tall, a glazed bowl small, each linking to
its class), the place (`trio`: the workshop, a shelf of drying pots, a hand trimming a foot ring,
tops on one line), booking (a photograph of the class room beside the form), footer.closing
(`footer-visit`, the name capped at 12vw, the one credits line, `data-tz="Europe/Berlin"`).
Fourteen photographs, all the studio's own; no effect; the hero's entrance and one dealt moment; every linked photograph zooms
1.03 under the pointer.

### Service

*Halden Dental: a dental clinic in central Malmö.* Dealt: hero `split`, `nav-mega`,
`footer-visit`, close `close-photo`, rhythm `surface-pairs`, buttons `tonal`, mark `dots`.

Order: hero (a treatment room, 4:5), services-list (six treatments from €95 beside a photograph of
the reception), steps (book online, the check-up, the plan: a photograph each), people-row (the four
dentists the brief names), pricing-two (Check-up and Check-up with cleaning as fixed prices), faq
(merged with a patient's quote the brief gives), booking-form with the address and hours,
footer.closing. Flat grounds, no effect.
