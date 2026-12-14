# Engage SDK for shopping

Integrate Engage SDK to deliver personalized recommendations and continuation
content on [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store. This guide covers delivering shopping content to Engage
surfaces. It adds less than 50 KB (compressed) to the average APK and takes
most apps about a week of developer time. Business site:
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
| Supported (all surfaces) | Clothes shopping; online marketplace; retailer; food & drink shopping / grocery; discounts & coupons; pet / supplies; house & home / real estate | Collections; Play Store Apps tab; Play Store You tab; Play Store store listing page |
| Not supported | Shopper app; B2B shopping; seller / merchant app; receipts scanner rewards; telecom service; buy now pay later | — |

## Setup

Minimum API level: 19. The design is a
[bound service](https://developer.android.com/guide/components/bound-services).
See [Package visibility in Android 11](https://developer.android.com/about/versions/11/privacy/package-visibility).

```groovy
dependencies {
    // Also include that repository in your project's build.gradle file.
    implementation 'com.google.android.engage:engage-core:1.6.0'
}
```

## Clusters

Six cluster types: **Recommendation**, **Featured**, **Shopping Cart**,
**Shopping List**, **Reorder**, and **Shopping Order Tracking**.

| Cluster | What it shows | Limits |
|---|---|---|
| Recommendation | Personalized or generalized (e.g. trending) shopping suggestions from one developer partner: products, events, sales, promos, subscriptions. A `RecommendationCluster` groups `ShoppingEntity` items from the same partner. | At most 7 clusters, at most 50 `ShoppingEntity` each |
| Featured | Entities from multiple partners in one grouping; a single cluster near the top, above all Recommendation clusters. Each partner may broadcast up to 10 entities. | At most 1 cluster, at most 20 `ShoppingEntity` |
| Shopping Cart | Sneak peek of carts from many partners in one grouping near the top, above Recommendation clusters, nudging users to complete outstanding carts. Each `ShoppingCart` must show the total item count and may include images of cart items. | At most 1 cluster, at most 3 `ShoppingCart`; multiple carts only for apps with separate carts per merchant |
| Shopping List | Sneak peek of shopping lists from multiple partners in one grouping, prompting users to return, update, and complete their lists. | At most 1 cluster, at most 3 `ShoppingList` |
| Reorder | Sneak peek of previous orders from multiple partners in one grouping, prompting reorder. Must show the total previous-order item count plus images or labels for items in it. | At most 1 cluster, at most 1 `ReorderEntity` |
| Shopping Order Tracking | Sneak peek of pending or recently completed orders from many partners in one grouping near the top, above Recommendation clusters. Each `ShoppingOrderTrackingEntity` must show order status and order time; populating expected delivery time is strongly recommended, as it is displayed when provided. Provide multiple entities if an order split into multiple shipments. | At most 3 clusters, at most 3 `ShoppingOrderTrackingEntity` each |

Note: the upstream terminology describes Shopping Order Tracking as a
single multi-partner grouping, while its limits table allows at most 3
clusters; the table above follows the limits table.

## Entities

Supported entities: `ShoppingEntity`, `ShoppingCart`, `ShoppingList`,
`Reorder` (`ShoppingReorderCluster`), and `ShoppingOrderTracking`
(`ShoppingOrderTrackingCluster`). Full attribute tables (text-length
recommendations, rating rules, defaults) are in the entity-attributes detail
file below. Required and conditional fields:

- **`ShoppingEntity`** (product, promotion, deal, subscription, or event):
  poster images (≥1) and action Uri required. Optional: title (<90 chars
  recommended), current price, strikethrough price, callout and callout fine
  print (<45 each), rating, display time window. Current price is required
  if strikethrough price is provided.
- **`ShoppingCart`**: action Uri and number of items (≥1; units, not
  products — 3 identical shirts + 1 hat = 4) required. Optional: title (<25;
  default *Your cart*; include the merchant name if you publish a separate
  cart per merchant), action text (default *View Cart*, v1.1.0+), up to 10
  cart images in priority order, item labels (<20 each), last-user-interaction
  timestamp (epoch ms; passed by per-merchant publishers, may be used for
  ranking), display time window. How many images/labels show depends on
  device form factor.
- **`ShoppingList`**: action Uri, number of items (≥1), item labels (1–10 in
  priority order, <20 each), and last-user-interaction timestamp (epoch ms)
  required. Title optional (<25; default *Shopping list*).
- **`ShoppingReorderCluster`**: action Uri, number of items (≥1; units — 3
  small coffees + 1 croissant = 4), and title (<40) required. Action text
  optional (default *Reorder*, v1.1.0+). Provide item labels (up to 10, <20
  each) or poster images (up to 10); each is optional only if the other is
  provided.
- **`ShoppingOrderTrackingCluster`**: title (50 chars recommended), order
  type (`IN_STORE_PICKUP`, `SAME_DAY_DELIVERY`, or `MULTI_DAY_DELIVERY`),
  status (25 recommended; e.g. "Running late", "In transit", "Delayed",
  "Shipped", "Delivered", "Out of stock", "Order ready"), order time (epoch
  ms; displayed if no expected delivery window), and action Uri required.
  Optional: delivery time window (start/end epoch ms for delivery or pickup
  readiness), poster image (1:1 recommended), number of items (≥1),
  description (180) or subtitle list (up to 3, 50 each) — only one of the two
  is displayed — order value (current price), order number (max 25), and
  tracking number (max 25).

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
`AppEngageShoppingClient` publishes shopping clusters. Full Kotlin/Java
examples for every call are in the publishing detail file below.

**Publish APIs are upserts**: each replaces the existing content of its cluster
in one transaction (old data removed, new data parsed and stored). Never call
delete then publish to replace content. On error the whole request is rejected
and existing state is maintained.

| API | Publishes |
|---|---|
| `isServiceAvailable` | — (availability check, below) |
| `publishRecommendationClusters` | List of `RecommendationCluster`: entity list and title (<25) required, subtitle and action Uri (deep link to full list) optional |
| `publishFeaturedCluster` | `FeaturedCluster` |
| `publishShoppingCarts` | List of `ShoppingCart`; separate carts per merchant are supported — include the merchant name in each title then |
| `publishShoppingLists` | List of `ShoppingList` |
| `publishShoppingReorderCluster` | `ShoppingReorderCluster` |
| `publishShoppingOrderTrackingCluster` | `ShoppingOrderTrackingCluster` |
| `publishUserAccountManagementRequest` | Sign-in card (below) |
| `updatePublishStatus` | Publish status (below) |
| `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteShoppingCartCluster`, `deleteShoppingListCluster`, `deleteReorderCluster`, `deleteUserManagementCluster` | Delete that cluster's content (v1.1.0+) |
| `deleteShoppingOrderTrackingCluster` | Delete order-tracking content (v1.4.0+) |
| `deleteClusters` | Delete all clusters of the given `ClusterType`s (one or many) |

Delete APIs: call only when there is no content to publish, and contact
engage-developers@google.com before using them.

### `isServiceAvailable` (v1.6.0+, recommended)

Check availability per cluster type you intend to publish. Pass a
`ServiceAvailabilityRequest`; the result maps cluster type to Boolean. If the
IPC call itself fails, handle the error (e.g. retry). To automate migrating to
this form with an AI coding tool, prompt it: "Use the engage-sdk-integration
skill to use Engage SDK 1.6.0 and refactor isServiceAvailable to pass
ServiceAvailabilityRequest for publishing all cluster types."

```kotlin
val request = ServiceAvailabilityRequest.Builder()
    .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
    .addIntendedClusterType(ClusterType.TYPE_SHOPPING_CART)
    .build()
client.isServiceAvailable(request).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        if (task.result[ClusterType.TYPE_RECOMMENDATION] == true) { /* publish */ }
    } // else IPC failure: error handling / retry
}
```

`ClusterType` values: `TYPE_UNKNOWN` 0, `TYPE_RECOMMENDATION` 1,
`TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_SHOPPING_CART` 4,
`TYPE_ENGAGEMENT` (user management) 8, `TYPE_SHOPPING_LIST` 9,
`TYPE_SHOPPING_REORDER` 10, `TYPE_SHOPPING_ORDER_TRACKING` 11,
`TYPE_SUBSCRIPTION` 12.

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, which hurts users (stale content is not presented, some
surfaces unserved). From v1.6.0, continuation clusters (Shopping Cart,
Shopping List, Reorder, Shopping Order Tracking) stay enabled by default on
all supported devices, while other types (e.g. Recommendations) toggle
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
- Statically with a `<receiver>` in `AndroidManifest.xml` (app not running;
  also allows the app to publish):
  `android:permission="com.google.android.engage.REQUEST_ENGAGE_DATA"`,
  `android:exported="true"`, `android:enabled="true"`, one intent-filter per
  action below.

Full Kotlin/Java registration code and manifest XML are in the broadcast detail
file below.

| Broadcast action | Start |
|---|---|
| `com.google.android.engage.action.PUBLISH_RECOMMENDATION` | `publishRecommendationClusters` |
| `com.google.android.engage.action.PUBLISH_FEATURED` | `publishFeaturedCluster` |
| `com.google.android.engage.action.shopping.PUBLISH_SHOPPING_CART` | `publishShoppingCarts` |
| `com.google.android.engage.action.shopping.PUBLISH_SHOPPING_LIST` | `publishShoppingLists` |
| `com.google.android.engage.action.shopping.PUBLISH_REORDER_CLUSTER` | `publishShoppingReorderCluster` |
| `com.google.android.engage.action.shopping.PUBLISH_SHOPPING_ORDER_TRACKING_CLUSTER` | `publishShoppingOrderTrackingCluster` |

Dynamic-registration intent constants: `ACTION_PUBLISH_RECOMMENDATION` and
`ACTION_PUBLISH_FEATURED` are in `com.google.android.engage.service.Intents`;
`ACTION_PUBLISH_SHOPPING_CART`, `ACTION_PUBLISH_SHOPPING_LIST`,
`ACTION_PUBLISH_REORDER_CLUSTER`, and
`ACTION_PUBLISH_SHOPPING_ORDER_TRACKING_CLUSTER` are in
`com.google.android.engage.shopping.service.Intents` (Java example; the Kotlin
example uses unqualified `Intents`).

## Verification and launch

- Verify the integration with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Questions: engage-developers@google.com.
- Next steps: email engage-developers@google.com your integrated,
  test-ready APK. Google verifies and reviews it and contacts you if changes
  are needed. When testing passes, Google tells you to publish the updated APK
  to the Play Store; after Google confirms publication, your Recommendation,
  Featured, Shopping Cart, Shopping List, Reorder, and Shopping Order Tracking
  clusters become visible to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/shopping-entity-attributes.md`
  — full attribute tables for all five shopping entities plus image
  specifications. Open with `muse.read` when building or validating entity
  data field by field.
- `~/workspace/custom-skills/engage-sdk-integration/shopping-publishing-examples.md`
  — full `AppEngageShoppingClient` reference: Kotlin and Java examples for
  availability (including the deprecated pre-1.6.0 form), every publish call,
  the sign-in card, publish-status codes, delete APIs, and error handling.
  Open with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/shopping-broadcast-registration.md`
  — full Kotlin and Java dynamic-registration code and the static manifest
  receiver declaration. Open with `muse.read` when implementing
  `AppEngageBroadcastReceiver`.
