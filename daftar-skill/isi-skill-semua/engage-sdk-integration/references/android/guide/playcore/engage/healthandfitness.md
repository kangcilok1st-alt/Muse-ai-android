# Engage SDK for health and fitness

Integrate Engage SDK to deliver personalized recommendations and continuation
content on [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store. This guide covers delivering health and fitness content to
Engage surfaces. It adds less than 50 KB (compressed) to the average APK and
takes most apps about a week of developer time. Business site:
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
| Supported (all surfaces) | Fitness classes; fitness routines; relaxation & meditation; routes / trails discovery; meal planning | Collections; Play Store Apps tab; Play Store You tab; Play Store store listing page |
| Not supported | BMI calculator; physical activity tracker / step counter; calorie counter; sleep tracker; tools / remotes; medical apps | — |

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
Each cluster holds at least 1 entity.

| Cluster | What it shows | Limits |
|---|---|---|
| Recommendation | Personalized or generalized (e.g. trending) health and fitness suggestions from one developer partner — articles or people. Entities are `ArticleEntity`, `PersonEntity`, or `EventEntity`, never mixed in one cluster. | At most 7 clusters, at most 50 entities each |
| Continuation | Content recently engaged by the user, from multiple partners in one UI grouping: unfinished `ArticleEntity` content or `EventReservationEntity` reservations. Each partner may broadcast at most 10 entities. | At most 1 cluster, at most 20 entities |
| Featured | A selection from multiple partners in one grouping; a single cluster near the top, above all Recommendation clusters. Each partner may broadcast up to 10 `GenericFeaturedEntity` — the single most important content, unlike a Recommendation item. | At most 1 cluster, at most 20 entities |

## Entities

Supported entities: `GenericFeaturedEntity`, `ArticleEntity`, `PersonEntity`,
`EventEntity`, `EventReservationEntity`. Full attribute tables, eligible
content categories per entity, and UI figures are in the entity-attributes
detail file below. Required and conditional fields:

- **`GenericFeaturedEntity`** (Featured hero): action Uri and poster images
  required. Title optional (50 chars recommended).
- **`ArticleEntity`** (article, blogpost, marketing content, news snippet;
  in Continuation, unfinished content to resume): action Uri and title
  (max 50 recommended) required; poster images optional but highly
  recommended. Optional: source title (<25) and source image, content publish
  time (epoch ms). In a Continuation cluster, last engagement time (epoch ms)
  and progress percentage (int 0–100) are required.
- **`PersonEntity`** (e.g. a coach): action Uri, profile name (max 50, e.g.
  "John Doe", "@TeamPixel"), and profile avatar (square 1:1) required.
  Optional: profile additional text (max 15, e.g. handle) and additional image
  (e.g. verified badge), header image, popularity (below), and location.
  Rating max/current are labelled Required in the source table (see shared
  rules below). Eligible content categories: `TYPE_HEALTH_AND_FITENESS` (spelling
  as in the source; e.g. yoga/fitness trainer), `TYPE_HOME_AND_AUTO`,
  `TYPE_SPORTS`, `TYPE_DATING`.
- **`EventEntity`** (future event — blood donation camp, training session,
  gym or yoga class; start time is critical): action Uri, title (max 50),
  start time (epoch ms), event mode (`VIRTUAL`, `IN_PERSON`, or `HYBRID`),
  and poster images required. For `IN_PERSON`/`HYBRID`, location country,
  city, and display address are required. Optional: end time (epoch ms),
  other location fields, and price (below).
- **`EventReservationEntity`** (Continuation; track upcoming/ongoing
  reservations, e.g. training sessions): action Uri, title (max 50), start
  time (epoch ms), and event mode required; location country, city, and
  display address required for `IN_PERSON`/`HYBRID`. Optional: poster images
  (highly recommended), end time, service provider (name and/or image —
  either text or image required for the provider, e.g. organizer name/logo),
  reservation ID, price, and rating.

`EventEntity` and `EventReservationEntity` eligible content categories:
`TYPE_MOVIES_AND_TV_SHOWS`, `TYPE_DIGITAL_GAMES`, `TYPE_MUSIC`,
`TYPE_TRAVEL_AND_LOCAL`, `TYPE_HEALTH_AND_FITENESS`, `TYPE_EDUCATION`,
`TYPE_SPORTS`, `TYPE_DATING`.

Shared rules:

- Action Uri is the deep link to the entity in the app; deep links can carry
  attribution ([FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution)).
- Poster/header images: only 1 is shown when several are provided; 16:9
  recommended. If a badge is provided, keep 24 dp safe space at the top and
  bottom of the image.
- Description (180 chars recommended) and subtitle list (up to 3 subtitles,
  50 chars each) are optional on every entity; only one of the two is
  displayed, not both.
- Badges are optional on every entity: free text (max 15 chars, e.g. "Live
  update", article read duration) or a small image overlaid on the
  image/video. A badge needs either text or image.
- Location fields (country, city, display address, street address, state,
  zip code, neighborhood) are ~20 chars each recommended.
- Price: current price is required if strikethrough price is provided;
  strikethrough price and price callout (<45 chars; longer may show ellipses)
  are optional.
- Ratings: max value and current value (each ≥0.0) must be provided together.
  Rating count: give the String form (abbreviated, e.g. `1M`) if the app
  controls display, or the Long count value if it does not; if both are
  present, the String count is displayed. `PersonEntity` popularity works the
  same way (count String wins over count value Long), with an optional label
  (count + label max 20 chars combined) and optional square 1:1 visual (more
  than one may be provided; not all show on all form factors).
- Content categories are optional. `ArticleEntity` and
  `GenericFeaturedEntity` may use any category; `EventEntity`,
  `EventReservationEntity`, and `PersonEntity` only the subsets above. Leave
  blank if none fit; order by relevance, most relevant first. Prefer a
  specific entity type over generic entities plus a category for
  `TYPE_MOVIES_AND_TV_SHOWS` ([Watch guide](https://developer.android.com/guide/playcore/engage/watch)),
  `TYPE_BOOKS` ([EbookEntity](https://developer.android.com/guide/playcore/engage/read#ebookentity)),
  `TYPE_AUDIOBOOKS` ([AudiobookEntity](https://developer.android.com/guide/playcore/engage/read#audiobookentity)),
  `TYPE_SHOPPING` ([ShoppingEntity](https://developer.android.com/guide/playcore/engage/shopping#shoppingentity)),
  and `TYPE_FOOD_AND_DRINK` ([Food guide](https://developer.android.com/guide/playcore/engage/food)).
  The full 17-category list is in the entity-attributes detail file.

### Image specifications

| Aspect ratio | Supported cluster(s) | Minimum | Recommended |
|---|---|---|---|
| Landscape 16:9 / 1.91:1 | Featured, Continuation, Recommendation (16:9 preferred) | 640×360 / 600×314 | 1264×712 / 1200×628 |
| Square 1:1 | All clusters (required for avatar, popularity, service provider, and badge images) | 300×300 | 1200×1200 |
| Portrait 4:5 | Recommendation | 480×600 | 960×1200 |

Images must be hosted on public CDNs so Google can access them. Formats: PNG,
JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important content in
the center 80%; use a transparent background for light/dark themes.

## Publishing cluster data

Run the publish job in the background (e.g.
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)),
regularly or on events (e.g. every app open). `AppEngagePublishClient`
publishes clusters. Full Kotlin/Java examples for every call are in the
publishing detail file below.

**Publish APIs are upserts**: each replaces the existing content of its
cluster in one transaction (old data removed, new data parsed and stored).
Never call delete then publish to replace content. On error the whole request
is rejected and existing state is maintained.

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
IPC call itself fails, handle the error (e.g. retry).

```kotlin
val request = ServiceAvailabilityRequest.Builder()
    .addIntendedClusterType(ClusterType.TYPE_CONTINUATION)
    .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
    .build()
client.isServiceAvailable(request).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        if (task.result[ClusterType.TYPE_CONTINUATION] == true) { /* publish */ }
    } // else IPC failure: error handling / retry
}
```

`ClusterType` values: `TYPE_UNKNOWN` 0, `TYPE_RECOMMENDATION` 1,
`TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_ENGAGEMENT` (user management)
8, `TYPE_SUBSCRIPTION` 12.

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, which hurts users (stale content is not presented, some
surfaces unserved). From v1.6.0, Continuation clusters stay enabled by default
on all supported devices, while other types (e.g. Recommendations) toggle
intermittently. If that default does not suit you, contact
engage-developers@google.com.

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

Listen to the publish task result so failures can be recovered and
resubmitted. Errors arrive as `AppEngageException` with an
`AppEngageErrorCode`:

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

Full Kotlin/Java registration code and manifest XML are in the broadcast
detail file below.

| Broadcast action | Start |
|---|---|
| `com.google.android.engage.action.PUBLISH_RECOMMENDATION` | `publishRecommendationClusters` |
| `com.google.android.engage.action.PUBLISH_FEATURED` | `publishFeaturedCluster` |
| `com.google.android.engage.action.PUBLISH_CONTINUATION` | `publishContinuationCluster` |

Dynamic-registration intent constants (`ACTION_PUBLISH_RECOMMENDATION`,
`ACTION_PUBLISH_FEATURED`, `ACTION_PUBLISH_CONTINUATION`) are in
`com.google.android.engage.service.Intents`.

## Verification and launch

- Verify the integration with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Questions: engage-developers@google.com.
- Next steps: email engage-developers@google.com your integrated, test-ready
  APK. Google verifies and reviews it and contacts you if changes are needed.
  When testing passes, Google tells you to publish the updated APK to the Play
  Store; after Google confirms publication, your Recommendation, Featured, and
  Continuation clusters become visible to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/healthandfitness-entity-attributes.md`
  — full attribute tables for all five health & fitness entities, image
  specifications, the full content-category list and guidelines, and entity
  UI figure links. Open with `muse.read` when building or validating entity
  data field by field.
- `~/workspace/custom-skills/engage-sdk-integration/healthandfitness-publishing-examples.md`
  — full `AppEngagePublishClient` reference: Kotlin and Java examples for
  availability (including the deprecated pre-1.6.0 form), every publish call,
  the sign-in card, publish-status codes, delete APIs, and error handling.
  Open with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/healthandfitness-broadcast-registration.md`
  — full Kotlin and Java dynamic-registration code and the static manifest
  receiver declaration. Open with `muse.read` when implementing
  `AppEngageBroadcastReceiver`.
