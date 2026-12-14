# Engage SDK for other verticals

Integrate Engage SDK to deliver personalized recommendations and continuation
content on [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store. This guide covers content that does not belong to a
dedicated vertical: reservations, events, lodging, places of interest, people,
and other categories. It adds less than 50 KB (compressed) to the average APK
and takes most apps about a week of developer time. Business site:
<http://play.google.com/console/about/programs/EngageSDK>.

Install the Engage SDK Android skill (integrate, debug, resolve issues) with
the Android CLI: `android skills add engage-sdk-integration`
([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration),
[Android skills](https://developer.android.com/tools/agents/android-skills),
[Android CLI](https://developer.android.com/tools/agents/android-cli)).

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

Three cluster types: **Recommendation**, **Featured**, and **Continuation**.

| Cluster | What it shows | Limits |
|---|---|---|
| Recommendation | Personalized suggestions from one developer partner, grouped in one UI view. Entities: `ArticleEntity`, `EventEntity`, `LodgingEntity`, `StoreEntity`, `PointOfInterestEntity`, `PersonEntity`. | At most 7 clusters, 1–50 entities each |
| Continuation | Content the user recently engaged with, from multiple partners in one UI grouping. Entities: `ArticleEntity`, `RestaurantReservationEntity`, `EventReservationEntity`, `LodgingReservationEntity`, `TransportationReservationEntity`, `VehicleRentalReservationEntity`. | At most 1 cluster, 1–20 entities, at most 10 per partner (Google's limit table omits `RestaurantReservationEntity` from this cluster's entity list) |
| Featured | Chosen hero `GenericFeaturedEntity` cards from many partners in one grouping; a single cluster near the top, above all Recommendation clusters. Each partner broadcasts a single entity. | At most 1 cluster, 1–20 entities |

## Entities

Twelve entities are supported. Full attribute tables are in the detail files
below; required and conditional fields are summarized here.

Recommendation and Featured entities:

- **`GenericFeaturedEntity`** (Featured only; the single most important top
  content from a developer): action Uri and poster images required. Optional:
  title, description or subtitle list, badges, content categories.
- **`ArticleEntity`** (text content spanning categories, e.g. marketing
  content or a news snippet; more metadata than `GenericFeaturedEntity`; in
  Continuation, unfinished content to resume): action Uri and title required.
  Optional: poster images (highly recommended), source title (<25 chars
  recommended) and source image, description or subtitle list, badges,
  content publish time, content categories. In Continuation, last engagement
  time and progress percentage (int 0–100) are required.
- **`EventEntity`** (a future event; start time is critical): action Uri,
  title, start time, event mode (`VIRTUAL`, `IN_PERSON`, or `HYBRID`), and
  poster images required. Location country/city/display address are required
  for `IN_PERSON`/`HYBRID`. Optional: remaining location fields, end time,
  description or subtitle list, badges, price, content categories.
- **`LodgingEntity`** (hotel, apartment, vacation home, short- or long-term
  rental): action Uri, title, poster images, and location
  country/city/display address required. Optional: remaining location fields,
  badges, description or subtitle list, availability time window, rating,
  price.
- **`StoreEntity`** (store, restaurant, cafe): poster images (at least one)
  and action Uri required. Optional: title, location, callout, callout fine
  print (all <45 chars recommended), description (<90), rating.
- **`PointOfInterestEntity`** (gas station, event venue, theme park, museum,
  tourist attraction, hiking trail — not lodging, a store, or a dining
  venue): action Uri, title, poster images, and location
  country/city/display address required. Optional: remaining location fields,
  availability time window, badges, description or subtitle list, rating,
  price, content categories.
- **`PersonEntity`** (a person, e.g. in health and fitness, sports, dating):
  action Uri, profile name, profile avatar (square 1:1), and rating max and
  current value required. Optional: profile additional text (max 15 chars)
  and additional image, header image, popularity count/count value/label/
  visual (visual square 1:1), location, badges, description or subtitle list,
  content categories.

Reservation entities (Continuation cluster):

- **`RestaurantReservationEntity`**: action Uri, title, reservation start
  time, and location country/city/display address required. Optional:
  remaining location fields, poster images, description or subtitle list,
  table size (integer > 0).
- **`EventReservationEntity`** (sports, gaming/eSports, movies, concerts,
  theater, book signings, guided tours, museum tickets, social/seminar/
  conference, education/training): action Uri, title, start time, and event
  mode required; location country/city/display address required for
  `IN_PERSON`/`HYBRID`. Optional: remaining location fields, poster images,
  end time, service provider, description or subtitle list, badges,
  reservation ID, price, rating, content categories.
- **`LodgingReservationEntity`**: action Uri, title, check-in time, check-out
  time, and location country/city/display address required. Optional:
  remaining location fields, poster images, description or subtitle list,
  reservation ID, rating, price.
- **`TransportationReservationEntity`** (flight, ferry, train, bus,
  ride-hailing, cruise): action Uri, title, transportation type (`FLIGHT`,
  `TRAIN`, `BUS`, or `FERRY` — no ride-hailing/cruise values), departure
  time, arrival time, transportation number, and boarding time required.
  Optional: departure and arrival locations, service provider, poster images,
  description or subtitle list, reservation ID, price.
- **`VehicleRentalReservationEntity`**: action Uri, title, and pickup time
  required. Optional: return time, pickup and return addresses, service
  provider, poster images, description or subtitle list, confirmation ID,
  price.

Shared rules:

- Action Uri is required on every entity: the deep link to the entity in the
  provider app. Deep links can carry attribution
  ([FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution)).
- Titles: max 50 chars recommended (`StoreEntity` title optional, <45;
  `GenericFeaturedEntity` title optional).
- Only 1 poster image is shown when several are provided; 16:9 recommended.
  If a badge is provided, keep 24 dp safe space at the top and bottom of the
  image.
- Description (~180 chars recommended) or subtitle list (up to 3, max 50
  chars each) is displayed, never both.
- Each badge is free text (max 15 chars) or a small image; one of the two is
  required per badge.
- Location blocks: country, city, display address, plus optional street
  address, state, zip code, neighborhood — each max ~20 chars recommended.
  Required or conditional as noted per entity; all-optional for `PersonEntity`
  and for transportation departure/arrival and vehicle pickup/return.
- Ratings: max and current value (each ≥ 0.0) must be provided together.
  Rating count: give the String form (abbreviated, e.g. `1M`) if the app
  controls display, or the Long count value if it does not; if both are
  present, the String count is displayed.
- Price: current price is required if strikethrough price is provided;
  price callout <45 chars recommended (longer text may show ellipses).
- Service provider (where supported): name or image — one is required if the
  provider is given.
- All timestamps are epoch milliseconds.

### Image specifications

| Aspect ratio | Supported cluster(s) | Minimum | Recommended |
|---|---|---|---|
| Landscape 16:9 / 1.91:1 | Featured, Continuation, Recommendation (16:9 preferred) | 640×360 / 600×314 | 1264×712 / 1200×628 |
| Square 1:1 | All (preferred for `StoreEntity`; required for avatar, popularity, service provider, and badge images) | 300×300 | 1200×1200 |
| Portrait 4:5 | Recommendation | 480×600 | 960×1200 |

Images must be hosted on public CDNs so Google can access them. Formats: PNG,
JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important content in
the center 80%; use a transparent background for light/dark themes.

### Content categories

`TYPE_EDUCATION`, `TYPE_SPORTS`, `TYPE_MOVIES_AND_TV_SHOWS`, `TYPE_BOOKS`,
`TYPE_AUDIOBOOKS`, `TYPE_MUSIC`, `TYPE_DIGITAL_GAMES`, `TYPE_TRAVEL_AND_LOCAL`,
`TYPE_HOME_AND_AUTO`, `TYPE_BUSINESS`, `TYPE_NEWS`, `TYPE_FOOD_AND_DRINK`,
`TYPE_SHOPPING`, `TYPE_HEALTH_AND_FITENESS` (spelled this way in the SDK),
`TYPE_MEDICAL`, `TYPE_PARENTING`, `TYPE_DATING`.

- `ArticleEntity` and `GenericFeaturedEntity` may use any category; other
  entities only an eligible subset (listed in their attribute tables) — check
  eligibility before populating.
- Prefer the specific vertical's entities over generic entities plus a
  category: [Watch](https://developer.android.com/guide/playcore/engage/watch)
  for `TYPE_MOVIES_AND_TV_SHOWS`,
  [EbookEntity](https://developer.android.com/guide/playcore/engage/read#ebookentity)
  for `TYPE_BOOKS`,
  [AudiobookEntity](https://developer.android.com/guide/playcore/engage/read#audiobookentity)
  for `TYPE_AUDIOBOOKS`,
  [ShoppingEntity](https://developer.android.com/guide/playcore/engage/shopping#shoppingentity)
  for `TYPE_SHOPPING`, and the
  [Food guide](https://developer.android.com/guide/playcore/engage/food) for
  `TYPE_FOOD_AND_DRINK`.
- The field is optional; leave it blank if no category fits. Order multiple
  categories by relevance, most relevant first.

## Publishing cluster data

Run the publish job in the background (e.g.
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)),
regularly or on events (app open, item added to cart).
`AppEngagePublishClient` publishes clusters. Full Kotlin/Java examples for
every call are in the publishing detail file below.

**Publish APIs are upserts**: each replaces the existing content of its cluster
in one transaction (old data removed, new data parsed and stored). Never call
delete then publish to replace content. On error the whole request is rejected
and existing state is maintained.

| API | Publishes |
|---|---|
| `isServiceAvailable` | — (availability check, below) |
| `publishRecommendationClusters` | List of `RecommendationCluster` (entities plus a title, e.g. "Top Picks For You") |
| `publishFeaturedCluster` | `FeaturedCluster` |
| `publishContinuationCluster` | `ContinuationCluster` |
| `publishUserAccountManagementRequest` | Sign-in card (below) |
| `updatePublishStatus` | Publish status (below) |
| `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteContinuationCluster`, `deleteUserManagementCluster` | Delete that cluster's content (v1.1.0+) |
| `deleteClusters` | Delete all clusters of the given `ClusterType`s (one or many) |

Delete APIs: call only when there is no content to publish, and contact
engage-developers@google.com before using them.

### `isServiceAvailable` (v1.6.0+, recommended)

Check availability per cluster type you intend to publish. Pass a
`ServiceAvailabilityRequest`; the result maps cluster type to Boolean. If the
IPC call itself fails, handle the error (e.g. retry). Migration prompt for an
AI assistant: "Use the engage-sdk-integration skill to use Engage SDK 1.6.0
and refactor isServiceAvailable to pass ServiceAvailabilityRequest for
publishing all cluster types."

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
`TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_SHOPPING_CART` 4,
`TYPE_FOOD_REORDER` 5, `TYPE_FOOD_SHOPPING_CART` 6,
`TYPE_FOOD_SHOPPING_LIST` 7, `TYPE_ENGAGEMENT` (user management) 8,
`TYPE_SHOPPING_LIST` 9, `TYPE_SHOPPING_REORDER` 10,
`TYPE_SHOPPING_ORDER_TRACKING` 11, `TYPE_SUBSCRIPTION` 12,
`TYPE_CONTINUE_SEARCH` 13, `TYPE_RESERVATION` 14.

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, which hurts users (stale content is not presented, some
surfaces unserved). From v1.6.0, continuation clusters (such as Continue
Reading and Reservations) stay enabled by default on all supported devices,
while other types (e.g. Recommendations) toggle intermittently. If that
default does not suit you, contact engage-developers@google.com.

Keep a periodic job checking availability: it changes with Android/app
upgrades, installs, and uninstalls, and data should publish once the service
becomes available. The pre-1.6.0 no-argument form is deprecated (see detail
file).

### Sign-in card

`publishUserAccountManagementRequest` publishes a sign-in card directing users
to the app's sign-in page so the app can publish (or personalize) content.
Action Uri (deep link to sign-in) required; image (16:9, 1264×712) and title
are each optional only if the other is provided; action text and subtitle
optional.

### `updatePublishStatus`

Strongly recommended whenever no cluster is published — and report
`PUBLISHED` when content is published, since dashboards use the explicit
status for integration health. An expected not-published status avoids false
alerts, shows when data is/isn't published, and lets Google nudge users toward
actions that unblock content. Codes (`AppEngagePublishStatusCode`):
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
| `com.google.android.engage.action.PUBLISH_CONTINUATION` | `publishContinuationCluster` |

## Verification and launch

- Verify the integration with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Questions: engage-developers@google.com.
- Next steps: email engage-developers@google.com your integrated,
  test-ready APK. Google verifies and reviews it and contacts you if changes
  are needed. When testing passes, Google tells you to publish the updated APK
  to the Play Store; after Google confirms publication, your Recommendation,
  Featured, and Continuation clusters become visible to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/otherverticals-entity-attributes.md`
  — full attribute tables for `GenericFeaturedEntity`, `ArticleEntity`,
  `EventEntity`, `LodgingEntity`, `StoreEntity`, `PointOfInterestEntity`, and
  `PersonEntity`, plus image specifications and content-category rules. Open
  with `muse.read` when building or validating those entities field by field.
- `~/workspace/custom-skills/engage-sdk-integration/otherverticals-reservation-attributes.md`
  — full attribute tables for `RestaurantReservationEntity`,
  `EventReservationEntity`, `LodgingReservationEntity`,
  `TransportationReservationEntity`, and `VehicleRentalReservationEntity`.
  Open with `muse.read` when building or validating reservation entities field
  by field.
- `~/workspace/custom-skills/engage-sdk-integration/otherverticals-publishing-examples.md`
  — full `AppEngagePublishClient` reference: Kotlin and Java examples for
  availability (including the deprecated pre-1.6.0 form), every publish call,
  the sign-in card, publish-status codes, delete APIs, and error handling.
  Open with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/otherverticals-broadcast-registration.md`
  — full Kotlin and Java dynamic-registration code and the static manifest
  receiver declaration. Open with `muse.read` when implementing
  `AppEngageBroadcastReceiver`.
