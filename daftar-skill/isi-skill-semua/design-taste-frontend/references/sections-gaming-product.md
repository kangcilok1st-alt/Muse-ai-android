# Sections detail: Gaming and Product

Detail for `sections.md` section 3 (Gaming, Product). Read it before building a gaming or
product page; the plan order, deal lists and Never lists stay in `sections.md`. References to
"section 1" and "section 2" below are to `sections.md`; "section 4's five" compositions are in
`sections-place.md` (Designed variety without effects).

## Gaming

- **The hero names the game:** the h1 is its name and genre ("Northline, a co-op survival game",
  40 characters at most on the `product` stage, 32 on the `photo` hero), or its wordmark (the client's logo file) over an
  h1 naming the genre. The lead or a line under it carries the launch date or status the brief
  gives ("Out 12 March on Steam", "Early access now"); with no date, the status ("Coming to PC"),
  never an invented date.
- **Key art in the hero and the world sections, full bleed:** the client's trailer (a film hero),
  key art and in-engine shots, one grade, as layers or on the column lines. Deal the hero with
  `deal.mjs --type software --kind gaming --has film,photo` when the art is supplied.
- **The world and the crew carry the page, not the hero object** (section 1, One object): the
  hero object whole in the hero and two more sections at most; the world, the crew at their jobs,
  the trailer frame and the screenshot strip carry the rest. Art the brief names gets its slot
  either way (section 1, client slots): a trailer frame, the screenshot strip, key art on the
  stage.
- **No art files** (the brief names art it does not supply, or none): the hero is **type-led over
  a photograph of the game's setting**, never an effect or a random object in its place. Search the
  place its world is set in, in plain words (`photos.mjs search "flooded coastal town at dusk"`, a
  harbour at night, a desert mining town, a city in rain), keep three to five frames of one light
  and grade with nothing readable on them, and deal `deal.mjs --type software --kind gaming --has
  setting`: it prints the `photo` hero, the game's name as the h1 set large in the box (or straight
  on a dark, empty part of the frame, `data-box="none"`), the status line under it. The world
  section takes the widest of the frames full bleed in a `media-band` or `dark-band`, the h2 above
  it; the trailer frame's poster and the screenshot strip are client slots holding the other
  frames (section 1, client slots), each named in a comment for the client's file. One shader
  effect may sit behind the words in a section of its own, never on the photographs. Every frame
  is a stand-in: the report lists each one and the art to replace it. A rendered hero object or
  world (`effects-objects.md`, Product renders) only when the brief asks for 3D or a render.
- **Platforms:** the real Steam, PlayStation and Epic Games marks (`icons.mjs apps --tag gaming`);
  Xbox and Nintendo named in type, never a drawn mark.

## Product

- **The product is the hero, not every frame.** The bar is Figure and 1X: where the product is
  shown whole it fills the frame at large scale, and its use, parts and place carry the rest. In testing, a rendered product page scored 5.5,
  creativity 4.5 ("a safe grey template"), because every visual was a mid-size product in a grey
  rounded panel on a grey ground, five pictures in three poses, one structure three times. With
  photographs or with the render alike:
  1. **Big.** In the hero and at least one more section the product fills most of its frame (its
     long side 80 to 100% of the frame's width, or cropped so it runs off an edge) or stands on the
     section's own ground at anchor scale (8 or more of the 12 columns at 1440, the full column at
     390). The `product` hero does it by itself (`layout.css` 3b): a render or a cut-out stands
     on the page's ground across the wrap, no box, no gradient, no radius, the stage down to 24px
     above the fold and the product as tall as the stage, so its widest view spans 80% or more of
     the wrap at 1440 (the kit's city bike: its `side` 1046 of 1280; its `three-quarter` only
     818, under 8 columns); a product photograph runs edge to edge down to the fold, cropped
     (`--ly-pos`) so the product spans 80% of the wrap. Never a mid-size product inside a grey
     rounded `.panel` on a grey ground: a render is transparent and stands on the ground itself
     (`layout.css` takes the fill, border and padding off every `.frame[data-product]`), a
     cut-out the same; a photograph is the frame.
  2. **The whole product in three sections at most, a different picture in every section.** The
     product whole (any angle, any colour) in the hero and two more; the rest carried by its use
     (loaded, at the bench, at home: the setting fills the frame), close-ups of its parts, an
     exploded view, people with it, a diagram card held still or a type moment (section 1, One
     object). Never one view twice: a smaller file (`-700`), a recolour or a mirror of a view is
     the same view. Each plan line names its section's picture and its kind; no two alike.
  3. **Every promise in a headline is shown in a picture.** A family bike shows the child bench
     with its belts; a lamp shows the light it throws on the table; "takes four crates" shows four
     crates, readable at the section's size. A promise with no picture: add the picture or cut
     the promise.
  4. **Dealt compositions, one contrasting ground.** Each picture section deals its composition
     from section 4's five (`bleed`, `pair`, `trio`, `strip`, `tall-small`), plus `split` (text
     beside one big picture, once a page, never right after a `bleed`) and the order
     section (the order card beside the product, last, a form, never counted as the split);
     neighbours never the same, no structure (heading,
     panel, picture) twice. For the product: `bleed` the product at anchor scale across the
     viewport; `pair` two views at one ratio; `trio` the whole, a part, a detail; `strip` four
     close-ups of the parts the rows name; `tall-small` the product in use tall, a detail small.
     One section stands on a contrasting ground (the dealt rhythm, `dark-band` or `brand-band`)
     and holds the strongest view; the rest share one flat ground. Frames take the page radius,
     never a panel inside a panel.
  5. **The colour choice changes the picture.** The order card's swatches swap the product's
     picture beside it (a render: each swatch, a button or radio, carries `data-product-swatch="#<frame
     id>"` and `value="<colour id>"` (an id of the spec's `colors`), and `auto.js` swaps the frame's
     still with no page script, `effects-objects.md`, Views; photographs: one per colour, the swatch
     swaps the `src` and `alt`), and every colour offered is shown at least once on the
     page (one colour per section: the hero, the split, the use scene and the order frame each in
     another colour). A colour offered and never shown is a fault.
  6. **No fact twice.** A stat strip never repeats the spec rows below it: the strip takes the
     three figures that sell (load, range, price), the rows the rest (sizes, weight, motor,
     battery, warranty). One fact, one place, one wording.
  7. **Buttons step on hover and press on click.** The motion layer does it (`motion.md`,
     Button); no page CSS sets a `.btn`'s `transform` or `transition`. A feature card that leads
     somewhere is a linked card (it lifts 2px, its picture zooms 1.03).
- **No photographs: the product is shown, never hidden, in photographs** (in testing: a cargo
  bike's page that never showed the bike scored 3 of 10, and pages carried by renders and their
  props read as random 3D objects). A picture the brief gives (a cut-out, a CAD view, its own
  render) goes on the hero's stage. Else **stand-ins**: `photos.mjs pick --product-without-photos`
  prints the search, and `photos.mjs search "<the thing in plain words>"` (a cargo bicycle, a desk
  lamp, a robot arm), then its parts and the places it is used, finds licensed photographs. Keep a
  frame only when it shows the same kind of thing whole or in use (a cargo bike for a cargo bike,
  never a wheel for a bicycle), with no maker's name, logo or badge readable (crop it out or drop
  the frame), no face passed off as a customer, and one light and grade across the set. Deal the
  hero with `deal.mjs --type product --has photo` (hardware adds `--kind tech`). The page is the
  **full product page**, never the short page: the plan gives each section one picture of its own
  kind (the product whole, its use, parts close up, people with it, where it lives), the product
  whole in three sections at most (rule 2), the hero first and the order card last, no other fixed
  order. A colour the stand-ins cannot show stays a named swatch in the order card and goes on the
  report's shot list (rule 5 waits for the client's photographs). Every frame is a stand-in: the
  report lists each one with the photograph to shoot in its place (`photos.md`); nothing on the page
  says so. **Hardware without photographs goes here too** (in testing: a robot arm's page with a
  silk shader and an order form lost): stand-ins of the same kind of machine at work; CAD renders,
  an exploded model or a film the brief names but does not supply each get their slot (section 1,
  client slots). Never a `split` hero holding only an order form or the effect in place of the
  product; the order card is its own section, last.
- **A render only when the brief asks for 3D or a render** (a configurator, "show it in 3D", a
  product that exists only as a model): one crafted studio render of this product with the objects
  kit's product-render helper (`effects-objects.md`, Product renders): a short JSON spec of its own
  parts, sized from the brief's figures, in its own materials and colours (never a kit spec shipped
  as the client's), its posters made with `make-posters.mjs`, mounted on the `product` stage
  (`deal.mjs --type product --has object`), each section a different view (`effects-objects.md`,
  Views). Stills by default, live only when asked, at most one live context, on the page's flat
  ground; props only where a headline's promise needs them (the four crates of "takes four
  crates"), never a set added for mood. The heading and the text say what the thing is; no line
  calls it a render, model or illustration (house rule 1). Never a drawn SVG, a model of loose
  primitives the helper did not compose, mood stock, a photograph of another maker's product
  passed off as the client's, or an object of another kind.
