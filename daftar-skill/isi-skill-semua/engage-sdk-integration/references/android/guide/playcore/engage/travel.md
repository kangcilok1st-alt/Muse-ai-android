# Engage SDK for travel and events

Integrate Engage SDK to deliver personalized recommendations and continuation
content on [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store, for travel and events content. Adds <50 KB (compressed) to
the average APK; about a week of developer time. Business site:
<http://play.google.com/console/about/programs/EngageSDK>.

Install the Engage SDK Android skill (integrate, debug, resolve issues) with
the Android CLI: `android skills add engage-sdk-integration`
([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration),
[Android skills](https://developer.android.com/tools/agents/android-skills),
[Android CLI](https://developer.android.com/tools/agents/android-cli)).

## Eligibility and surfaces

Surface eligibility is based on your app's content category.

| Status | Content category or use case | Supported surfaces |
|---|---|---|
| Supported (all surfaces) | All Travel & local (except unsupported subcategories); Events (all subcategories); pet activity, monitoring, sitting, walking | Collections; Play Store Apps tab; Play Store You tab; Play Store store listing page |
| Not supported | Flight trackers | — |

## Setup

Minimum API level: 19. The design is a
[bound service](https://developer.android.com/guide/components/bound-services).

```groovy
dependencies {
    // Also include that repository in your project's build.gradle file.
    implementation 'com.google.android.engage:engage-core:1.6.0'
}
```

## Clusters

Four cluster types: **Recommendation**, **Featured**, **Reservation**, and
**Continue Search**.

| Cluster | What it shows | Limits |
|---|---|---|
| Recommendation | Personalized or generalized (e.g. trending) suggestions from one developer partner: articles, events, lodging, places of interest. Entities are `ArticleEntity`, `EventEntity`, `LodgingEntity`, `PointOfInterestEntity`, or `StoreEntity` — never mixed in one cluster. | At most 7 clusters, 1–50 entities each |
| Featured | Entities from multiple partners in one grouping; a single cluster near the top, above all Recommendation clusters. Each partner may broadcast up to 10 entities. `GenericFeaturedEntity` is the partner's single most important, relevant item. | At most 1 cluster, 1–20 entities |
| Reservation | Content recently engaged by users, from multiple partners in one grouping. Each partner may broadcast at most 10 entities: `RestaurantReservationEntity`, `EventReservationEntity`, `LodgingReservationEntity`, `TransportationReservationEntity`, or `VehicleRentalReservationEntity`. | At most 1 cluster, 1–20 entities |
| Continue Search | Recent travel searches across the user's travel apps, to resume the search journey. Pinned second, after reservations and before featured and recommendation clusters. Each partner may broadcast up to 3 entities (`PointOfInterestEntity` the user previously searched for). | At most 1 cluster, 1–3 entities |

## Entities

Supported entities: `GenericFeaturedEntity`, `ArticleEntity`, `EventEntity`,
`LodgingEntity`, `StoreEntity`, `PointOfInterestEntity`,
`RestaurantReservationEntity`, `EventReservationEntity`,
`LodgingReservationEntity`, `TransportationReservationEntity`,
`VehicleRentalReservationEntity`. Full attribute tables are in the
entity-attributes detail file below. Required and conditional fields:

- **`GenericFeaturedEntity`** (featured): action Uri and poster images
  required. Optional: title (50 chars recommended), description (180) or
  subtitle list, badges, content categories (any), display time window.
- **`ArticleEntity`** (article, blogpost, marketing, news snippet): action Uri
  and title (max 50) required; poster images optional but highly recommended.
  Optional: source title (under 25) and source image, description or
  subtitles, badges, content publish time and last engagement time (epoch
  ms), progress percentage (0–100), content categories (any), display window.
- **`EventEntity`** (future event; start time is critical): action Uri, title
  (max 50), localized start timestamp + timezone, event mode (`VIRTUAL`,
  `IN_PERSON`, `HYBRID`), and poster images required. Location country, city,
  and display address are required for `IN_PERSON`/`HYBRID`. Optional: street
  address, state, zip, neighborhood, end time (epoch ms), description or
  subtitles, badges, price, content categories (subset below), display window.
- **`LodgingEntity`** (hotel, apartment, vacation home, short/long-term
  rental): action Uri, title (max 50), poster images, and location country,
  city, and display address required. Display address: include city and
  possibly state/country; street/neighborhood only if the user is near or
  familiar, or the city is in the cluster title; abbreviate ("St", "Ave").
  Optional: street, state, zip, neighborhood, badges, description or
  subtitles, availability window (start/end timestamp + timezone), rating,
  price, display window.
- **`StoreEntity`** (store, restaurant, cafe): poster images (at least one)
  and action Uri required. Optional: title, location, callout, callout fine
  print, category (for dining, cuisine like "french", "ramen") — all under 45
  recommended — description (under 90), rating, display window.
- **`PointOfInterestEntity`** (gas station, venue, theme park, museum,
  attraction, trail; location is critical — not for lodging, stores, or
  dining): action Uri and title (max 50) required. In a Recommendation
  cluster, poster images and location country, city, and display address
  (max ~35, succinct, include city) are also required; in Continue Search,
  last engagement time is required. Optional: street, state, zip,
  neighborhood, availability window, badges, description or subtitles,
  rating, price, content categories (subset below), display window.
- **`RestaurantReservationEntity`**: action Uri, title (max 50), localized
  reservation start timestamp + timezone, and location country, city, and
  display address required. Optional: street, state, zip, neighborhood,
  poster images, description or subtitles, table size (integer > 0), display
  window.
- **`EventReservationEntity`** (sports, eSports, cinema/concert/theater,
  tours/museum tickets, seminars/conferences, training): action Uri, title
  (max 50), localized start timestamp + timezone, and event mode required; location country, city, and display
  address required for `IN_PERSON`/`HYBRID`. Optional: street, state, zip,
  neighborhood, poster images (highly recommended), localized end timestamp +
  timezone, service provider, description or subtitles, badges, reservation
  ID, price, rating, content categories (subset below), display window.
- **`LodgingReservationEntity`** (hotel/vacation rental stay): action Uri,
  title (max 50, e.g. "Your Stay from Dec 12th"), localized check-in and
  check-out timestamps + timezones, and location country, city, and display
  address (max ~35, succinct, include city) required. Optional: street,
  state, zip, neighborhood, poster images, description or subtitles,
  reservation ID, rating, price, display window.
- **`TransportationReservationEntity`** (flight, ferry, train, bus,
  ride-hailing, cruise): action Uri, title (max 50, e.g. "SFO to SAN"), type
  (`FLIGHT`, `TRAIN`, `BUS`, `FERRY`), localized departure, arrival, and
  boarding timestamps + timezones, and transportation number required.
  Optional: departure and arrival location (country, city, display address, street, state, zip,
  neighborhood), service provider, poster images, description or subtitles,
  reservation ID, price, display window.
- **`VehicleRentalReservationEntity`**: action Uri, title (max 50, e.g. "Avis
  Union Square SF"), and localized pickup timestamp + timezone required.
  Optional: localized return timestamp + timezone, pickup and return address
  (country, city, display address, street, state, zip, neighborhood),
  service provider, poster images, description or subtitles, confirmation ID,
  price, display window.

Shared rules:

- Action Uri is the deep link to the entity in the provider app; deep links
  can carry attribution ([FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution)).
- Poster images: only 1 is shown when several are provided; 16:9 recommended.
  If a badge is provided, keep 24 dp safe space at the top and bottom.
- Description (180 chars recommended) or subtitle list (up to 3 subtitles,
  max 50 each) is displayed, never both.
- Badges (where supported) are free text (max 15 chars, e.g. "Live update",
  read duration) or a small image, overlaid on the image; a badge needs text
  or image.
- Location text fields: max ~20 chars recommended unless noted above.
  Localized times are Joda-Time `Instant` + `DateTimeZone`; prefer a timezone
  ID (`DateTimeZone.forID("America/Los_Angeles")`) over an offset ("-07:00").
- Price: current price (free text) is required if a strikethrough price is
  provided; price callout under 45 chars recommended (promo/member discount).
- Ratings: max and current value (each ≥ 0.0) must be provided together.
  Rating count: give the String form (abbreviated, e.g. `1M`) if the app
  controls display, or the Long count value if it does not; if both are
  present, the String count is displayed.
- Service provider (where supported): name or image is required — e.g.
  organizer/tour name, airline name, "Avis Car Rental".
- Display time window: optional start/end epoch-ms timestamps bound when
  content shows; unset means eligible.

### Image specifications

| Aspect ratio | Supported cluster(s) | Minimum | Recommended |
|---|---|---|---|
| Landscape 16:9 / 1.91:1 | Featured, reservation, continue search, recommendation (16:9 preferred) | 640×360 / 600×314 | 1264×712 / 1200×628 |
| Square 1:1 | All (preferred for `StoreEntity`; required for service provider and badge images) | 300×300 | 1200×1200 |
| Portrait 4:5 | Recommendation | 480×600 | 960×1200 |

Images must be hosted on public CDNs so Google can access them. Formats: PNG,
JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important content in
the center 80%; use a transparent background for light/dark themes.

### Content categories

`TYPE_EDUCATION`, `TYPE_SPORTS`, `TYPE_MOVIES_AND_TV_SHOWS`, `TYPE_BOOKS`,
`TYPE_AUDIOBOOKS`, `TYPE_MUSIC`, `TYPE_DIGITAL_GAMES`, `TYPE_TRAVEL_AND_LOCAL`,
`TYPE_HOME_AND_AUTO`, `TYPE_BUSINESS`, `TYPE_NEWS`, `TYPE_FOOD_AND_DRINK`,
`TYPE_SHOPPING`, `TYPE_HEALTH_AND_FITENESS`, `TYPE_MEDICAL`, `TYPE_PARENTING`,
`TYPE_DATING`.

- `ArticleEntity` and `GenericFeaturedEntity` may use any category.
  `EventEntity`/`EventReservationEntity` only: `TYPE_MOVIES_AND_TV_SHOWS`
  (cinema), `TYPE_DIGITAL_GAMES` (eSports), `TYPE_MUSIC` (concert),
  `TYPE_TRAVEL_AND_LOCAL` (tour, festival), `TYPE_HEALTH_AND_FITENESS` (yoga
  class), `TYPE_EDUCATION` (class), `TYPE_SPORTS` (football game),
  `TYPE_DATING` (meetup). `PointOfInterestEntity` only:
  `TYPE_TRAVEL_AND_LOCAL`, `TYPE_MOVIES_AND_TV_SHOWS` (theater), `TYPE_MEDICAL`
  (hospital), `TYPE_EDUCATION` (school), `TYPE_SPORTS` (stadium).
- Prefer specific entities over generic + category: Watch entities for
  `TYPE_MOVIES_AND_TV_SHOWS`, `EbookEntity` for `TYPE_BOOKS`, `AudiobookEntity`
  for `TYPE_AUDIOBOOKS`, `ShoppingEntity` for `TYPE_SHOPPING`, Food entities
  for `TYPE_FOOD_AND_DRINK` (see the respective integration guides).
- The field is optional; leave it blank if no category fits. Order multiple
  categories by relevance, most relevant first.

## Publishing cluster data

Run the publish job in the background (e.g.
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)),
regularly or on events (e.g. every app open).
`AppEngageTravelClient` publishes travel clusters. Full Kotlin/Java examples
for every call are in the publishing detail file below.

**Publish APIs are upserts**: each replaces the existing content of its cluster
in one transaction (old data removed, new data parsed and stored). Never call
delete then publish to replace content. On error the whole request is rejected
and existing state is maintained.

| API | Publishes |
|---|---|
| `isServiceAvailable` | — (availability check, below) |
| `publishRecommendationClusters` | List of `RecommendationCluster` (entities + title, e.g. "Top Picks For You") |
| `publishFeaturedCluster` | `FeaturedCluster` |
| `publishReservationCluster` | `ReservationCluster` (typed add methods per reservation entity) |
| `publishContinueSearchCluster` | `ContinueSearchCluster` (`addPointOfInterestEntity`) |
| `publishUserAccountManagementRequest` | Sign-in card (below) |
| `updatePublishStatus` | Publish status (below) |
| `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteReservationCluster`, `deleteUserManagementCluster` | Delete that cluster's content (v1.1.0+) |
| `deleteContinueSearchCluster` | Delete Continue Search content (v1.5.6+) |
| `deleteClusters` | Delete all clusters of the given `ClusterType`s (one or many) |

Delete APIs: call only when there is no content to publish, and contact
engage-developers@google.com before using them.

### `isServiceAvailable` (v1.6.0+, recommended)

Check availability per cluster type you intend to publish. Pass a
`ServiceAvailabilityRequest`; the result maps cluster type to Boolean. If the
IPC call itself fails, handle the error (e.g. retry).

```kotlin
val request = ServiceAvailabilityRequest.Builder()
    .addIntendedClusterType(ClusterType.TYPE_CONTINUATION)
    .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
    .build()
client.isServiceAvailable(request).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        if (task.result[ClusterType.TYPE_CONTINUATION] == true) { /* publish */ }
        if (task.result[ClusterType.TYPE_RECOMMENDATION] == true) { /* publish */ }
    } // else IPC failure: error handling / retry
}
```

`ClusterType` values: `TYPE_UNKNOWN` 0, `TYPE_RECOMMENDATION` 1,
`TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_ENGAGEMENT` (user management)
8, `TYPE_SUBSCRIPTION` 12, `TYPE_CONTINUE_SEARCH` 13, `TYPE_RESERVATION` 14.

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, which hurts users (stale content is not presented, some
surfaces unserved). From v1.6.0, continuation clusters (Reservation, Continue
Search) stay enabled by default on all supported devices, while other types
(e.g. Recommendations) toggle intermittently. If that default does not suit
you, contact engage-developers@google.com.

Keep a periodic job checking availability: it changes with Android/app
upgrades, installs, and uninstalls, and data should publish once the service
becomes available. The pre-1.6.0 no-argument form is deprecated (see detail
file).

### Sign-in card

`publishUserAccountManagementRequest` publishes a sign-in card directing users
to the app's sign-in page so the app can publish (or personalize) content.
Action Uri (deep link to sign-in) required; image (16:9, 1264×712) and title
are each optional only if the other is provided; action text (e.g. "Sign in")
and subtitle optional.

### `updatePublishStatus`

Strongly recommended whenever no cluster is published — and report
`PUBLISHED` when content is published, since dashboards use the explicit
status for integration health; an expected not-published status avoids false
alerts and lets Google nudge users toward actions that unblock content. Codes (`AppEngagePublishStatusCode`):
`PUBLISHED`, `NOT_PUBLISHED_REQUIRES_SIGN_IN`,
`NOT_PUBLISHED_REQUIRES_SUBSCRIPTION`, `NOT_PUBLISHED_INELIGIBLE_LOCATION`,
`NOT_PUBLISHED_NO_ELIGIBLE_CONTENT`,
`NOT_PUBLISHED_FEATURE_DISABLED_BY_CLIENT` (v1.3.1),
`NOT_PUBLISHED_CLIENT_ERROR` (v1.3.1), `NOT_PUBLISHED_SERVICE_ERROR` (v1.3.1),
`NOT_PUBLISHED_OTHER` (contact engage-developers@ before using). If the user
is not signed in, publish the sign-in card; if you cannot, report
`NOT_PUBLISHED_REQUIRES_SIGN_IN`.

### Error handling

Listen to the publish task result so failures can be recovered and resubmitted.
Errors arrive as `AppEngageException` with an `AppEngageErrorCode`:

| Code | Name | Meaning |
|---|---|---|
| 1 | `SERVICE_NOT_FOUND` | Service not available on this device |
| 2 | `SERVICE_NOT_AVAILABLE` | Service present but unavailable now (e.g. explicitly disabled) |
| 3 | `SERVICE_CALL_EXECUTION_FAILURE` | Threading failure; can be retried |
| 4 | `SERVICE_CALL_PERMISSION_DENIED` | Caller not allowed to make the call |
| 5 | `SERVICE_CALL_INVALID_ARGUMENT` | Invalid data (e.g. too many clusters) |
| 6 | `SERVICE_CALL_INTERNAL` | Service-side error |
| 7 | `SERVICE_CALL_RESOURCE_EXHAUSTED` | Calls made too frequently |

## Broadcast intents

Besides the publish job, a `BroadcastReceiver` is required to receive publish
requests. Broadcasts serve reactivation and forced sync; they are infrequent,
sent when content may be stale (e.g. a week old), so content stays fresh even
if the app has not run for a long time. Register **both** ways:

- Dynamically via `Context.registerReceiver()` on the application context
  (app live in memory), with permission
  `BROADCAST_REQUEST_DATA_PUBLISH_PERMISSION` and a null scheduler.
- Statically with a `<receiver>` in `AndroidManifest.xml` (app not running):
  `android:permission="com.google.android.engage.REQUEST_ENGAGE_DATA"`,
  `android:exported="true"`, `android:enabled="true"`, one intent-filter per
  action below.

Full Kotlin/Java registration code and manifest XML are in the broadcast detail
file below.

| Broadcast action | Start |
|---|---|
| `com.google.android.engage.action.PUBLISH_RECOMMENDATION` | `publishRecommendationClusters` |
| `com.google.android.engage.action.PUBLISH_FEATURED` | `publishFeaturedCluster` |
| `com.google.android.engage.action.travel.PUBLISH_CONTINUE_SEARCH` | `publishContinueSearchCluster` |
| `com.google.android.engage.action.travel.PUBLISH_RESERVATION` | `publishReservationCluster` |

Dynamic-registration intent constants: `ACTION_PUBLISH_RECOMMENDATION` and
`ACTION_PUBLISH_FEATURED` are in `com.google.android.engage.service.Intents`;
`ACTION_PUBLISH_CONTINUE_SEARCH` and `ACTION_PUBLISH_RESERVATION` are in
`com.google.android.engage.travel.service.Intents`.

## Verification and launch

- Verify the integration with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Questions: engage-developers@google.com.
- Next steps: email engage-developers@google.com your integrated,
  test-ready APK. Google verifies and reviews it and contacts you if changes
  are needed. When testing passes, Google tells you to publish the updated APK
  to the Play Store; after Google confirms publication, your Recommendation,
  Featured, Reservation, and Continue Search clusters become visible to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/travel-entity-attributes.md`
  — full attribute tables for all eleven travel/events entities, UI figure
  links, image specifications, timezone specifications, and content-category
  guidance. Open with `muse.read` when building or validating entity data
  field by field.
- `~/workspace/custom-skills/engage-sdk-integration/travel-publishing-examples.md`
  — full `AppEngageTravelClient` reference: Kotlin and Java examples for
  availability (including the deprecated pre-1.6.0 form), every publish call,
  the sign-in card, publish-status codes, delete APIs, and error handling.
  Open with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/travel-broadcast-registration.md`
  — full Kotlin and Java dynamic-registration code and the static manifest
  receiver declaration. Open with `muse.read` when implementing
  `AppEngageBroadcastReceiver`.
