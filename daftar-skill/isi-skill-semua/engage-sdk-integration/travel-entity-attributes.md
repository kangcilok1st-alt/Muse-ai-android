# Travel entity attributes

Attribute requirements for the Engage SDK travel and events vertical, with image specifications, timezone specifications, and content-category guidance. Open when building or validating entity data. The main guide is `references/android/guide/playcore/engage/travel.md`; verbatim per-entity tables are in the detail files listed at the end.

Eleven entities are supported: `GenericFeaturedEntity`, `ArticleEntity`, `EventEntity`, `LodgingEntity`, `StoreEntity`, `PointOfInterestEntity`, `RestaurantReservationEntity`, `EventReservationEntity`, `LodgingReservationEntity`, `TransportationReservationEntity`, and `VehicleRentalReservationEntity`.

UI figures from the source guide: [ArticleEntity](https://developer.android.com/static/images/guide/playcore/engage/article-entity-travel.png), [EventEntity](https://developer.android.com/static/images/guide/playcore/engage/event-entity-travel.png), [LodgingEntity](https://developer.android.com/static/images/guide/playcore/engage/lodging-entity-travel.png), [StoreEntity](https://developer.android.com/static/images/guide/playcore/engage/store-entity-travel.png), [PointOfInterestEntity](https://developer.android.com/static/images/guide/playcore/engage/poi-entity-travel.png), [RestaurantReservationEntity](https://developer.android.com/static/images/guide/playcore/engage/restaurant-reservation-entity-travel.png), [EventReservationEntity](https://developer.android.com/static/images/guide/playcore/engage/event-reservation-entity-travel.png), [LodgingReservationEntity](https://developer.android.com/static/images/guide/playcore/engage/lodging-reservation-entity-travel.png), [TransportationReservationEntity](https://developer.android.com/static/images/guide/playcore/engage/transportation-reservation-entity-travel.png), [VehicleRentalReservationEntity](https://developer.android.com/static/images/guide/playcore/engage/vehicle-rental-reservation-entity-travel.png), [Featured cluster](https://developer.android.com/static/images/guide/playcore/engage/featured-cluster-travel.png).

## Shared fields

Defined once here; the entity rosters below use these names and note every exception.

- **Action Uri** (Uri): deep link to the entity in the provider app. Deep links can be used for attribution; see the [FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution). Required on all eleven entities.
- **Title**: free text/string, recommended max 50 chars. Required except on `GenericFeaturedEntity` (optional, 50 chars) and `StoreEntity` (optional store name, under 45 chars; longer text may show ellipses).
- **Poster images**: only 1 image is shown when multiple are provided; recommended aspect ratio 16:9. If a badge is provided, keep 24 dp safe space at both the top and bottom of the image. See Image specifications below.
- **Description / Subtitle list**: description is a single paragraph, recommended 180 chars; subtitle list is up to 3 subtitles, each a single line, max 50 chars each. Either description or subtitle list is displayed, not both.
- **Badges**: each badge is free text (max 15 chars) or a small image, with special UX treatment as an overlay on the image/video (for example "Live update", article read duration). Badge text (max 15 chars) or badge image: either text or image is required for a badge.
- **Location**: structured subfields Country, City, Display Address, Street Address, State (or province), Zip code, Neighborhood — each free text, recommended max ~20 chars, except Display Address on `PointOfInterestEntity` and `LodgingReservationEntity` (max ~35 chars). Display Address is the address/venue shown to the user; where noted below, keep it succinct with abbreviations ("St" for "Street", "Ave" for "Avenue") and include the city name.
- **Localized time**: a pair — timestamp as Joda-Time `Instant`, timezone as Joda-Time `DateTimeZone` (see Timezone specifications).
- **AvailabilityTimeWindow**: optional localized start and end times for when a lodging/point of interest is expected to be open/available.
- **Rating**: Max value and Current value are numbers ≥ 0.0 and must be provided together (each is required if the other is). Count is a display string the app controls (abbreviate, e.g. 1,000,000 as "1M", so it is not truncated on smaller displays); Count Value is a `Long` for when the app does not want to handle abbreviation. If both Count and Count Value are present, Count is displayed.
- **Price**: CurrentPrice (free text) is conditionally required — it must be provided if StrikethroughPrice (the original price, struck through in the UI) is provided. Price Callout (free text, under 45 chars; longer may show ellipses) features a promo, event, or member discount.
- **Service Provider**: name (free text) or logo/image; either text or image is required for the service provider.
- **Content Categories**: list of enums; see Content Category below for eligibility.
- **DisplayTimeWindow** (optional on all eleven entities): Start Timestamp and End Timestamp, each an epoch timestamp in milliseconds. Content is shown on the surface after the start and no longer shown after the end; if a bound is not set, content is eligible to be shown.

## Entities

### `GenericFeaturedEntity`

- **Required:** Action Uri, Poster images.
- **Optional:** Title, Description/Subtitle list, Badges, Content Categories (any category eligible), DisplayTimeWindow.

### `ArticleEntity`

- **Required:** Action Uri, Title.
- **Optional:** Poster images (highly recommended), Source Title (author/organization/reporter name, under 25 chars), Source Image, Description/Subtitle list, Badges, Content Publish Time (epoch ms when published/updated), Last Engagement Time (epoch ms of last interaction), Progress Percentage (int 0–100 inclusive, percentage of full content consumed), Content Categories (any eligible), DisplayTimeWindow.

### `EventEntity`

- **Required:** Action Uri, Title, Localized Start time, Event mode (enum `VIRTUAL`, `IN_PERSON`, or `HYBRID`), Poster images (highly recommended).
- **Conditionally required:** Location Country, City, and Display Address (address or venue name) for `IN_PERSON` or `HYBRID` events; Price CurrentPrice if strikethrough price is provided.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; End time (epoch timestamp in milliseconds, not a localized pair); Description/Subtitle list; Badges; Price StrikethroughPrice, Price Callout; Content Categories (eligible subset below); DisplayTimeWindow.
- **Eligible content categories:** `TYPE_MOVIES_AND_TV_SHOWS` (cinema), `TYPE_DIGITAL_GAMES` (eSports), `TYPE_MUSIC` (concert), `TYPE_TRAVEL_AND_LOCAL` (tour, festival), `TYPE_HEALTH_AND_FITENESS` (yoga class), `TYPE_EDUCATION` (class), `TYPE_SPORTS` (football game), `TYPE_DATING` (meetup).

### `LodgingEntity`

- **Required:** Action Uri, Title, Poster images, Location Country, City, and Display Address. For Display Address, include the city name and possibly state or country for most use cases; include street address or neighborhood only if the user is near the location, is familiar with it, or the city is in the cluster title, and abbreviate ("St", "Ave").
- **Conditionally required:** Price CurrentPrice if strikethrough price is provided.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; Badges; Description/Subtitle list; AvailabilityTimeWindow; Rating; Price StrikethroughPrice, Price Callout; DisplayTimeWindow. No Content Categories field.

### `StoreEntity`

Represents an individual store partners want to publish, such as a popular dining place or eatery relevant to one's travel experience. Its text fields are all free text under 45 chars (longer may show ellipses) unless noted, and it has no badges, price, or subtitle list.

- **Required:** Poster images (at least one image must be provided; square 1x1 preferred for `StoreEntity`, see Image specifications), Action Uri.
- **Optional:** Title (store name), Location (single free-text field, not the structured Location), Callout (promo, event, or update), Callout fine print, Description (under 90 chars), Category (for dining, cuisine such as "french", "new american", "ramen", "fine dining"), Rating, DisplayTimeWindow.

### `PointOfInterestEntity`

- **Required:** Action Uri, Title.
- **Conditionally required:** Poster images and Location Country, City, and Display Address if the entity is part of a recommendation cluster (Display Address max ~35 chars, succinct with abbreviations, include the city name; may be truncated depending on device and settings); Last Engagement Time (Joda-Time `Instant`) if part of a continue search cluster; Price CurrentPrice if strikethrough price is provided.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; AvailabilityTimeWindow; Badges; Description/Subtitle list; Rating; Price StrikethroughPrice, Price Callout; Content Categories (eligible subset below); DisplayTimeWindow.
- **Eligible content categories:** `TYPE_TRAVEL_AND_LOCAL`, `TYPE_MOVIES_AND_TV_SHOWS` (theater), `TYPE_MEDICAL` (hospital), `TYPE_EDUCATION` (school), `TYPE_SPORTS` (stadium).

### `RestaurantReservationEntity`

- **Required:** Action Uri, Title, Localized Reservation Start Time, Location Country, City, and Display Address.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; Poster images; Description/Subtitle list; Table Size (integer > 0, number of people in the reservation group); DisplayTimeWindow. No badges, rating, or price.

### `EventReservationEntity`

- **Required:** Action Uri, Title, Localized Start time, Event mode (`VIRTUAL`, `IN_PERSON`, or `HYBRID`).
- **Conditionally required:** Location Country, City, and Display Address (address or venue name) for `IN_PERSON` or `HYBRID` events; Price CurrentPrice if strikethrough price is provided.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; Poster images (highly recommended); Localized End time; Service Provider (e.g. event organizer/tour name); Description/Subtitle list; Badges; Reservation ID (free text); Price StrikethroughPrice, Price Callout; Rating; Content Categories (same eligible subset as `EventEntity`); DisplayTimeWindow.

### `LodgingReservationEntity`

- **Required:** Action Uri, Title (e.g. "Your Stay from Dec 12th"), Localized Check-in Time, Localized Check-out Time, Location Country, City, and Display Address (max ~35 chars, succinct with abbreviations, include the city name; may be truncated depending on device and settings).
- **Conditionally required:** Price CurrentPrice if strikethrough price is provided.
- **Optional:** Location Street Address, State, Zip code, Neighborhood; Poster images; Description/Subtitle list; Reservation ID; Rating; Price StrikethroughPrice, Price Callout; DisplayTimeWindow.

### `TransportationReservationEntity`

- **Required:** Action Uri, Title (e.g. "SFO to SAN"), Transportation Type (enum `FLIGHT`, `TRAIN`, `BUS`, or `FERRY`), Localized Departure Time, Localized Arrival Time, Transportation Number (flight/bus/train/ferry-cruise number, free text), Localized Boarding Time (described as "if applicable" but listed Required).
- **Conditionally required:** Price CurrentPrice if strikethrough price is provided.
- **Optional:** Departure Location and Arrival Location, each with all seven structured subfields (Country, City, Display Address, Street Address, State, Zip code, Neighborhood); Service Provider (e.g. airline name); Poster images; Description/Subtitle list; Reservation ID; Price StrikethroughPrice, Price Callout; DisplayTimeWindow.

### `VehicleRentalReservationEntity`

- **Required:** Action Uri, Title (e.g. "Avis Union Square SF"), Localized Pickup Time.
- **Conditionally required:** Price CurrentPrice if strikethrough price is provided.
- **Optional:** Localized Return Time (source describes it as the check-out time); Pickup Address and Return Address, each with all seven structured subfields; Service Provider (e.g. "Avis Car Rental"); Poster images; Description/Subtitle list; Confirmation ID (free text; not called Reservation ID here); Price StrikethroughPrice, Price Callout; DisplayTimeWindow.

## Image specifications

| Aspect ratio | Supported cluster(s) | Minimum pixels | Recommended pixels |
|---|---|---|---|
| Landscape (16:9, 1.91x1) | Featured, reservation, continue search, and recommendation (16:9 preferred) | 640x360 (16:9) / 600x314 (1.91x1) | 1264x712 (16:9) / 1200x628 (1.91x1) |
| Square (1x1) | All clusters (preferred for `StoreEntity`; required for service provider and badge images) | 300x300 | 1200x1200 |
| Portrait (4x5) | Recommendation | 480x600 | 960x1200 |

Images must be hosted on public CDNs so Google can access them. File formats: PNG, JPG, static GIF, WebP. Maximum file size: 5120 KB. Put important content in the center 80% of the image (safe area), and use a transparent background so the image displays properly in dark and light theme settings.

## Timezone specifications

Prefer ID (for example, "America/Los_Angeles") over offset (for example, "-07:00"). Sample usage: `DateTimeZone.forID("America/Los_Angeles")`.

## Content Category

Apps can publish content belonging to multiple predefined categories: `TYPE_EDUCATION`, `TYPE_SPORTS`, `TYPE_MOVIES_AND_TV_SHOWS`, `TYPE_BOOKS`, `TYPE_AUDIOBOOKS`, `TYPE_MUSIC`, `TYPE_DIGITAL_GAMES`, `TYPE_TRAVEL_AND_LOCAL`, `TYPE_HOME_AND_AUTO`, `TYPE_BUSINESS`, `TYPE_NEWS`, `TYPE_FOOD_AND_DRINK`, `TYPE_SHOPPING`, `TYPE_HEALTH_AND_FITENESS` (spelling as in the source), `TYPE_MEDICAL`, `TYPE_PARENTING`, `TYPE_DATING`.

Guidelines:

1. `ArticleEntity` and `GenericFeaturedEntity` are eligible for any content categories; `EventEntity`, `EventReservationEntity`, and `PointOfInterestEntity` only for the subsets listed with those entities. Check the eligible list for an entity type before populating it.
2. Prefer the specific entity type over generic entities plus ContentCategory for: `TYPE_MOVIES_AND_TV_SHOWS` — check the [Watch integration guide](https://developer.android.com/guide/playcore/engage/watch) first; `TYPE_BOOKS` — [EbookEntity](https://developer.android.com/guide/playcore/engage/read#ebookentity); `TYPE_AUDIOBOOKS` — [AudiobookEntity](https://developer.android.com/guide/playcore/engage/read#audiobookentity); `TYPE_SHOPPING` — [ShoppingEntity](https://developer.android.com/guide/playcore/engage/shopping#shoppingentity); `TYPE_FOOD_AND_DRINK` — the [Food Integration guide](https://developer.android.com/guide/playcore/engage/food).
3. The ContentCategory field is optional; leave it blank if the content belongs to none of the categories.
4. If multiple categories are provided, order them by relevance, most relevant first.

## Detail Files

Verbatim original attribute tables, split by entity group. Open with `muse.read` when validating an entity field by field or when exact source wording matters:

- `~/workspace/custom-skills/engage-sdk-integration/travel-entity-attributes-featured-article-event.md` — `GenericFeaturedEntity`, `ArticleEntity`, `EventEntity` tables.
- `~/workspace/custom-skills/engage-sdk-integration/travel-entity-attributes-lodging-store-poi.md` — `LodgingEntity`, `StoreEntity`, `PointOfInterestEntity` tables.
- `~/workspace/custom-skills/engage-sdk-integration/travel-entity-attributes-reservations.md` — `RestaurantReservationEntity`, `EventReservationEntity`, `LodgingReservationEntity` tables.
- `~/workspace/custom-skills/engage-sdk-integration/travel-entity-attributes-transport-vehicle.md` — `TransportationReservationEntity`, `VehicleRentalReservationEntity` tables.
