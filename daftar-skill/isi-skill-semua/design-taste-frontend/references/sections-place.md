# Sections detail: Place plan, deal and variety

Detail for `sections.md` section 4 (Place): plan and length, the deal, and designed
variety without effects. Read it before building a place page; the definition, Never list,
lengths and deal summary stay in `sections.md`. The section-by-section specs, order by
trade and look are in `sections-place-sections.md`; the short page (under 8 photographs)
is in `sections-place-short.md`. References to "section 1", "section 2" and "section 4"
below are to `sections.md`, except the subsections of this file.

### Plan and length

The lengths themselves are in `sections.md` section 4; what decides between them is the count.

- **No client photographs (the draft path):** `photos.mjs pick --trade <trade> --sections <words>
  --draft-lead --pictures 12` lifts the 1-in-3 cap, and the page is a whole place page that leads
  with photographs when it reaches 8 frames. `pick` deals one frame per word: repeat a word for each
  row or detail (`bar,bar,coffee,coffee,beans,beans`; `rooms,rooms,rooms,breakfast,breakfast`)
  until it returns 8 or more (a cafe 8 to 12, a guesthouse 9). **The hero is always a photograph
  when any frame fits:** the lead `pick` returns (a cafe's bar); a place whose trade leads with land
  (a guesthouse, a lodge, a remote inn) and whose brief names its region (Westfjords, Lofoten, the
  Lake District, a town) passes that region as `--place "<region as written>"`, and the landscape
  of that region leads, because a remote place is sold by where it stands (in testing: a remote
  guesthouse shown as a type band scored 3.5). The `statement` hero on `.ground-brand` only when
  the library holds no frame of the region and no lead. Every frame is listed in the report as a
  stand-in to replace; nothing on the page says so. **The count decides, not the trade:** after
  the words are repeated until `pick` answers "no new motif left" and a live search
  (`photos.mjs search --trade <trade>`, `photos.md`) has added the frames it finds that pass the
  full-size look, under 8 frames in all (the client's own included) is the short page, whatever
  the trade (the library holds a bakery 4, a florist 3, pottery or a restaurant none: examples,
  not a list); 8 to 12 is the compact page, 12 or more the full page.

- **Photographs by section,** all distinct: hero 1; visit 1 (0 with a map); menu or prices 1; rooms
  2 to 6; goods 4; the place 3 (row), 1 (story) or a wall; orders 2 or 3, or booking 1; close 1. Nav
  panel photographs do not count.

### The deal

Never by taste; the hero and the splits are never dealt, the close is `close-photo` while a
photograph is left to show (else the re-deal of section 2):

```bash
node -e "for(const l of process.argv.slice(1)){const o=l.split('|');console.log(o[Math.floor(Math.random()*o.length)])}" "nav-split|nav-cards" "footer-visit|footer-columns" "surface-pairs|space|colour-band" "block|solid|arrow" "dots|arc|ring|petal|leaf|stack" "pair|strip|tall-small" "bleed|trio|strip|pair|wall|story" "address|name" "row|side"
```

Read them in order: nav, footer, rhythm, buttons, mark, the offer's composition, the place's
composition (deal it again while it equals the offer's), the type moment, the rooms layout. Rhythm:
`surface-pairs` (the offer on one full `--g-alt` band; the visit section on the page ground with its
panel on `--g-alt`), `space` (one ground throughout, sections parted by space), `colour-band` (the
close on `.ground-brand`, a flat fill in the place's own colour; then the footer has no name across
it).

### Designed variety without effects

A place earns its creativity from photographs, their arrangement and one moment of type, never
from an effect (in testing: correct cafe and guesthouse pages scored creativity 2.5 to 4 and motion 3
to 4.5 because every section was text beside one picture and nothing answered the pointer).

- **Never two sections built round one picture.** The visit keeps its 6/6 split with one
  photograph; every other photographed section takes a composition, the offer and the place each a
  different one, neighbours never the same. Text beside a single photograph happens once a page
  besides the visit (`story`, or the booking form).
- **The five compositions** (1200 column, gap 24; grid widths span-3 282, span-4 384, span-5 486,
  span-6 588; square corners, one grade, no words on any photograph):

  | id | at 1440 | at 390 |
  |---|---|---|
  | `bleed` | the head row on the `.wrap` (its line at the right), then one photograph across the whole viewport, 1440x560, nothing on it; once a page, never right after the hero | 390x488 (4:5 crop) |
  | `pair` | two photographs on span-6, the same ratio (4:3 at 588x441 or 4:5 at 588x735 in a 2-screen section), tops level; the head row above | stacked, 342 wide, 24 apart |
  | `trio` | the offset trio: three photographs on span-5 (4:5, 486x607), span-4 (1:1, 384x384) and span-3 (4:3, 282x212), tops on one line, three sizes of one subject family (the room, its table, a cup) | the first 342 wide, the other two two-up at 165 |
  | `strip` | the detail strip: four 1:1 details on span-3 (282x282) or six on span-2 (180x180) from line to line, hands, tools and materials of one trade, under the section's text or groups | two-up at 165, four at most |
  | `tall-small` | a tall 4:5 photograph on span-6 (588x735) at the left line; on span-5 at the right the h2, its lines and link at the top and a 1:1 on span-3 (282x282) at the bottom, its foot level with the tall one's | text, the tall one at 342, the small one at 165 |

  The offer deals `pair`, `strip` or `tall-small`: `strip` runs under the menu's groups, `pair`
  and `tall-small` take the photograph slot beside them (the groups narrow to span-6). The place
  deals `bleed`, `trio`, `strip`, `pair`, `wall` or `story` (`wall`/`story`: `sections-place-sections.md`, The place). Rooms keep their own grid.
- **One display-type moment** (dealt `address|name`): `address` sets the street and district large (no street in the brief: the
  district alone, never an invented street, `copy.md`) right under the visit section's h2 ("Find us" at the page's h2 size, so the heading scale holds):
  `<p class="type-moment"><a href="<map search>">Mill Street, Leith</a></p>`, page CSS
  `.type-moment { font: var(--display-weight) clamp(48px, 7vw, 104px)/1.02 var(--font-display);
  letter-spacing: -0.03em }`, one or two lines on the `.wrap`'s left line, the drawn underline on
  hover; `name` makes the
  close `close-word` (the h2 and the button, then the name across the `.wrap`), its photograph
  going to the place's composition. Ink on the ground or on the brand
  band, never outline, pale, rotated or on a photograph. One a page; the footer's name set wide is
  then capped at `12vw` (about 170px at 1440) or left out.
- **Hover you can see:** every photograph that leads somewhere is a link (a room to its booking, a
  goods photograph to its card, the place to its story) and zooms 1.03 inside its frame while its
  card lifts 2px; the head row's link carries the arrow; the nav words draw their underline
  (`motion.md`). Each section after the hero holds at least one such link.
- **One main action a screen:** a transaction (Book a room, Order a cake) is the nav's button and
  the hero's, as on any page, and nowhere else but the booking or close and the phone bar. Get
  directions is never repeated: the hero's one button and the phone bar's (and the nav's button on a desktop: two on a
  screen at most, `action-repeat`); the nav says "Visit"
  as a word to `#visit`, the visit block adds no second button for it, and the footer gives the
  address linked to the map, never a button (in testing: Get directions in the bar, the hero and the
  footer read as clutter).
- **List text at 16px:** menu rows, descriptions, room facts and hours at 16/24 at least (the muted
  colour, never a smaller size, marks a description); 13px only for a group label.
- **Credits:** the one footer line that links the credits list (`photos.md`, Credits), never one
  link per photograph in the footer.

