# Engage SDK for food

Integrate Engage SDK to deliver personalized recommendations and continuation
content on [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store. This guide covers food ordering, food/restaurant reviews
and discovery, meal subscriptions, and recipes. It adds less than 50 KB
(compressed) to the average APK and takes most apps about a week of developer
time. Business site: <http://play.google.com/console/about/programs/EngageSDK>.

Install the Engage SDK Android skill (integrate, debug, resolve issues) with
the Android CLI: `android skills add engage-sdk-integration`
([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration),
[Android skills](https://developer.android.com/tools/agents/android-skills),
[Android CLI](https://developer.android.com/tools/agents/android-cli)).

## Eligibility and surfaces

Surface eligibility is based on your app's content category.

| Status | Content category or use case | Supported surfaces |
|---|---|---|
| Supported (all surfaces) | Food/coffee/drink ordering or delivery; restaurant/food discovery, reviews, and reservations; meal subscriptions; recipes and cooking | Collections; Play Store Apps tab; Play Store You tab; Play Store store listing page |
| Not supported | Driver/deliverer app; cooking tools/controls | — |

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

Five cluster types: **Recommendation**, **Featured**, **Food Shopping Cart**,
**Food Shopping List**, and **Reorder**.

| Cluster | What it shows | Limits |
|---|---|---|
| Recommendation | Personalized or generalized suggestions (recipes, stores, dishes, groceries) from one developer partner. Entities are `ProductEntity`, `StoreEntity`, or `RecipeEntity` — never mixed in one cluster. | At most 7 clusters, at most 50 entities each |
| Featured | Entities from multiple partners in one grouping; a single cluster near the top, above all Recommendation clusters. Each partner may broadcast up to 10 entities. | At most 1 cluster, at most 20 entities (`ProductEntity`, `RecipeEntity`, or `StoreEntity`) |
| Food Shopping Cart | Sneak peek of grocery carts from multiple partners, prompting users to complete outstanding carts. Must show the total item count; may include images for items in the cart. | At most 1 cluster, at most 3 `FoodShoppingCart` |
| Food Shopping List | Sneak peek of grocery lists from multiple partners, prompting users to return, update, and complete their lists. | At most 1 cluster, at most 3 `FoodShoppingList` |
| Reorder | Sneak peek of previous orders from multiple partners, prompting reorder. Must show the total previous-order item count plus images or labels for items in it. | At most 1 cluster, at most 1 `ReorderEntity` |

## Entities

Supported entities: `ProductEntity`, `StoreEntity`, `RecipeEntity`,
`FoodShoppingCart`, `FoodShoppingList`, `FoodReorderCluster`. Full attribute
tables (text-length recommendations, rating rules, defaults) are in the
entity-attributes detail file below. Required and conditional fields:

- **`ProductEntity`** (grocery item, dish, promotion): poster images (≥1) and
  action Uri required. Optional: title (<90 chars recommended), strikethrough
  price, callout and callout fine print (<45 each), rating, display time
  window. Current price is required if strikethrough price is provided.
- **`StoreEntity`** (restaurant, grocery store): poster images and action Uri
  required. Optional: title, location, callout, callout fine print, category
  (e.g. "french", "ramen", "fine dining") — all <45 recommended — description
  (<90), and rating.
- **`RecipeEntity`**: poster images and action Uri required. Optional: title,
  author, cook/preparation time, callout, category (<45 each), description
  (<90), and rating.
- **`FoodShoppingCart`**: action Uri, number of items (≥1; units, not
  products — 3 oranges + 1 apple = 4), and last-user-interaction timestamp
  (epoch ms) required. Optional: title (<25; default *Your cart*), action text
  (default *View Cart*, v1.1.0+), up to 10 cart images in priority order, item
  labels (<20 each), display time window. How many images/labels show depends
  on device form factor.
- **`FoodShoppingList`**: action Uri, number of items (≥1),
  last-user-interaction timestamp, and item labels (1–10 in priority order,
  <20 each) required. Title optional (<25; default *Shopping list*).
- **`FoodReorderCluster`**: action Uri, number of items (≥1; units — 3 small
  coffees + 1 croissant = 4), and title (<40) required. Action text optional
  (default *Reorder*, v1.1.0+). Provide item labels (up to 10, <20 each) or
  poster images (up to 10); each is optional only if the other is provided.

Shared rules:

- Action Uri is the deep link to the relevant page in the app; deep links can
  carry attribution ([FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution)).
- Ratings use the standard star UI. Max and current value (each ≥0.0) must be
  provided together. Rating count: give the String form (abbreviated, e.g.
  `1M`) if the app controls display, or the Long count value if it does not;
  if both are present, the String count is displayed.
- Display time window (where supported): start/end epoch-ms timestamps bound
  when content shows; unset means eligible.
- Overlong text may show ellipses; the limits above are recommendations.

### Image specifications

| Aspect ratio | Supported cluster(s) | Minimum | Recommended |
|---|---|---|---|
| Square 1:1 | All (preferred for non-featured) | 300×300 | 1200×1200 |
| Landscape 16:9 / 1.91:1 | Featured (16:9 preferred) | 640×360 / 600×314 | 1264×712 / 1200×628 |
| Portrait 4:5 | Recommendation (cropped to 1:1 in non-featured) | 480×600 | 960×1200 |

Formats: PNG, JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important
content in the center 80%; use a transparent background for light/dark themes.

## Publishing cluster data

Run the publish job in the background (e.g.
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)),
regularly or on events (app open, item added to cart).
`AppEngageFoodClient` publishes food clusters. Full Kotlin/Java examples for
every call are in the publishing detail file below.

**Publish APIs are upserts**: each replaces the existing content of its cluster
in one transaction (old data removed, new data parsed and stored). Never call
delete then publish to replace content. On error the whole request is rejected
and existing state is maintained.

| API | Publishes |
|---|---|
| `isServiceAvailable` | — (availability check, below) |
| `publishRecommendationClusters` | List of `RecommendationCluster`: entity list required (same type), title required (<25), subtitle and action Uri (deep link to full list) optional |
| `publishFeaturedCluster` | `FeaturedCluster` |
| `publishFoodShoppingCarts` | List of `FoodShoppingCart` |
| `publishFoodShoppingLists` | List of `FoodShoppingList` |
| `publishReorderCluster` | `FoodReorderCluster` |
| `publishUserAccountManagementRequest` | Sign-in card (below) |
| `updatePublishStatus` | Publish status (below) |
| `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteFoodShoppingCartCluster`, `deleteFoodShoppingListCluster`, `deleteReorderCluster`, `deleteUserManagementCluster` | Delete that cluster's content (v1.1.0+) |
| `deleteClusters` | Delete all clusters of the given `ClusterType`s (one or many) |

Delete APIs: call only when there is no content to publish, and contact
engage-developers@google.com before using them.

### `isServiceAvailable` (v1.6.0+, recommended)

Check availability per cluster type you intend to publish. Pass a
`ServiceAvailabilityRequest`; the result maps cluster type to Boolean. If the
IPC call itself fails, handle the error (e.g. retry).

```kotlin
val request = ServiceAvailabilityRequest.Builder()
    .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
    .addIntendedClusterType(ClusterType.TYPE_FOOD_SHOPPING_CART)
    .build()
client.isServiceAvailable(request).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        if (task.result[ClusterType.TYPE_RECOMMENDATION] == true) { /* publish */ }
    } // else IPC failure: error handling / retry
}
```

`ClusterType` values: `TYPE_UNKNOWN` 0, `TYPE_RECOMMENDATION` 1,
`TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_FOOD_REORDER` 5,
`TYPE_FOOD_SHOPPING_CART` 6, `TYPE_FOOD_SHOPPING_LIST` 7, `TYPE_ENGAGEMENT`
(user management) 8, `TYPE_SUBSCRIPTION` 12.

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, which hurts users (stale content is not presented, some
surfaces unserved). From v1.6.0, continuation clusters (Food Shopping Cart,
Food Shopping List, Reorder) stay enabled by default on all supported devices,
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
| `com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_CART` | `publishFoodShoppingCarts` |
| `com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_LIST` | `publishFoodShoppingLists` |
| `com.google.android.engage.action.food.PUBLISH_REORDER_CLUSTER` | `publishReorderCluster` |

Dynamic-registration intent constants: `ACTION_PUBLISH_RECOMMENDATION` and
`ACTION_PUBLISH_FEATURED` are in `com.google.android.engage.service.Intents`;
`ACTION_PUBLISH_FOOD_SHOPPING_CART`, `ACTION_PUBLISH_FOOD_SHOPPING_LIST`, and
`ACTION_PUBLISH_REORDER_CLUSTER` are in
`com.google.android.engage.food.service.Intents`.

## Verification and launch

- Verify the integration with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Questions: engage-developers@google.com.
- Next steps: email engage-developers@google.com your integrated,
  test-ready APK. Google verifies and reviews it and contacts you if changes
  are needed. When testing passes, Google tells you to publish the updated APK
  to the Play Store; after Google confirms publication, your Recommendation,
  Featured, Shopping Cart, Shopping List, and Reorder clusters become visible
  to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/food-entity-attributes.md`
  — full attribute tables for all six food entities plus image specifications.
  Open with `muse.read` when building or validating entity data field by field.
- `~/workspace/custom-skills/engage-sdk-integration/food-publishing-examples.md`
  — full `AppEngageFoodClient` reference: Kotlin and Java examples for
  availability (including the deprecated pre-1.6.0 form), every publish call,
  the sign-in card, publish-status codes, delete APIs, and error handling.
  Open with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/food-broadcast-registration.md`
  — full Kotlin and Java dynamic-registration code and the static manifest
  receiver declaration. Open with `muse.read` when implementing
  `AppEngageBroadcastReceiver`.
