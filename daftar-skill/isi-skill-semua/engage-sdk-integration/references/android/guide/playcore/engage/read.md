# Engage SDK — Read vertical

> [!IMPORTANT]
> Engage SDK has superseded Media Home, which is now deprecated. Migrate an existing Media Home integration using these guides; Engage publishes to more devices and form factors. Questions: [engage-developers@google.com](mailto:engage-developers@google.com).

Integrate Engage SDK to deliver personalized recommendations and continuation content across on-device surfaces: [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html), [Entertainment Space](https://blog.google/products/android/entertainment-space/), and the Play Store. It adds less than 50 KB (compressed) to the average APK and takes most apps about a week of developer time. See the [business site](http://play.google.com/console/about/programs/EngageSDK).

This guide covers reading content: eBooks, Audiobooks, Comics/Manga, Blogs, News and Magazines. Full entity attribute tables, publishing code, and broadcast registration code are in the detail files at the end.

Use the Engage SDK Android skill ([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration)) to integrate, debug, and resolve implementation issues; install it from the [Android CLI](https://developer.android.com/tools/agents/android-cli):

    android skills add engage-sdk-integration

## Category support and surfaces

Eligibility depends on the app's content category:

| Status | Content category or use case | Supported surfaces |
|---|---|---|
| **Supported** (all surfaces) | eBooks; Comics & Manga; Audiobooks; UGC long-form reading services; Blogs | Collections; Entertainment Space; Play Store Apps tab; Play Store You tab (personalized recommendations & continuation only); Play Store store listing page |
| **Partially supported** (some surfaces) | News & Magazines | Collections; Entertainment Space |
| **Not supported** | eBook or PDF reader; book reviews; encyclopedia / dictionary; translator; religious text | — |

### News apps

Play Store eligibility aligns with [Play Premium Growth Tools](https://play.google.com/console/about/guides/premium-growth-tools/), so news articles and video clips are ineligible for the Play Store but eligible for Collections and Entertainment Space; non-traditional news content such as podcasts and recipes may be Play Store-eligible:

| Entity type | Collections | Entertainment Space | Play Store |
|---|---|---|---|
| News article | Yes (Read tab) | Yes (Read tab) | No |
| Video clip | Yes (Watch tab) | Yes (Watch tab) | No |
| Podcast | Yes (Listen tab) | Yes (Listen tab) | Yes |
| Recipe | Yes (Food tab) | No | Yes |

For news content types not listed, email engage-developers@google.com to clarify Play Store eligibility.

## Clusters and limits

Three cluster types:

- **Recommendation** — personalized suggestions from a single developer partner. A Recommendation Cluster is the UI grouping; an Entity is one item in it (an ebook, an audiobook, a book series, …).
- **Continuation** — unfinished books from multiple partners in one grouping.
- **Featured** — a selection from multiple partners in one grouping; a single Featured cluster sits near the top of the UI, above all Recommendation clusters.

Publish limits (the design is a [bound service](https://developer.android.com/guide/components/bound-services)):

| Cluster type | Cluster limits | Maximum entities in a cluster |
|---|---|---|
| Recommendation Cluster(s) | At most 7 | At most 50 |
| Continuation Cluster | At most 1 | At most 20 |
| Featured Cluster | At most 1 | At most 20 |

Note: the terminology section of the upstream guide separately states each partner may broadcast a maximum of 10 entities in the Continuation cluster and up to 10 in the Featured cluster — lower than the 20-entity publish limits above. Plan for 10 per partner in those two clusters unless Google confirms otherwise.

## Pre-work

Minimum API level: 19. Add the library (and its repository in the project's `build.gradle`):

```groovy
dependencies {
    implementation 'com.google.android.engage:engage-core:1.6.0'
}
```

## Step 1: Provide entity data

Three entity types: `EbookEntity`, `AudiobookEntity`, `BookSeriesEntity`. Full attribute tables and a builder example are in `read-entity-attributes.md` (see Detail Files).

All three require: name, at least one poster image, at least one author, and an action link URI (deep link into the provider app; deep links can be used for attribution — see the [FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution)). `BookSeriesEntity` additionally requires book count.

Shared optional attributes: description (≤200 characters), genre list, continue book type (`TYPE_CONTINUE` resume unfinished, `TYPE_NEXT` next in a series, `TYPE_NEW` newly released), and a DisplayTimeWindow (start/end epoch-millisecond timestamps bounding when the content is shown; unset means always eligible). Ebooks and audiobooks also take publish date (epoch ms), price (free text), series name, and series unit index (1 = first). Ebooks take page count (positive integer); audiobooks take duration (positive) and narrator.

In the Continuation cluster, last engagement time (epoch ms) and progress percentage complete (>0 and <100) are conditionally required for all three types; newly acquired items may join the continue-reading cluster.

### Image specifications

| Aspect ratio | Supported cluster(s) | Minimum pixels | Recommended pixels |
|---|---|---|---|
| Square (1x1) | All clusters (preferred for audiobooks in non-featured clusters) | 300x300 | 1200x1200 |
| Landscape (16:9, 1.91x1) | Featured and continuation (16:9 preferred for featured) | 640x360 (16:9) / 600x314 (1.91x1) | 1264x712 (16:9) / 1200x628 (1.91x1) |
| Portrait (4x5) | Recommendation and continuation (preferred for ebooks and book series) | 480x600 | 960x1200 |

Formats: PNG, JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important content in the center 80% of the image (safe area).

## Step 2: Provide cluster data

Run the publish job in the background (for example [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)), on a regular schedule or on events such as app open or adding to cart. `AppEngagePublishClient` provides: `isServiceAvailable`, `publishRecommendationClusters`, `publishFeaturedCluster`, `publishContinuationCluster`, `publishUserAccountManagementRequest`, `updatePublishStatus`, `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteContinuationCluster`, `deleteUserManagementCluster`, `deleteClusters`. Kotlin and Java code for each is in `read-publishing-examples.md` (see Detail Files).

Two rules apply to every publish/delete call:

- Publish APIs are **upserts**: in one transaction they remove the partner's existing data for that cluster and store the request's data; on error the whole request is rejected and existing state is maintained. Never call delete then publish to replace content.
- Delete APIs are only for when there is no content to publish; contact engage-developers@google.com before using them. The individual cluster deletes are available from v1.1.0; `deleteClusters` takes one or many `ClusterType` values.

### `isServiceAvailable`

On **v1.6.0 and higher (recommended)**, pass a `ServiceAvailabilityRequest` listing every cluster type you intend to publish and read the returned availability map per type; if the IPC call itself fails, handle the error (for example retry). `ClusterType` values: `TYPE_UNKNOWN` 0, `TYPE_RECOMMENDATION` 1, `TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3, `TYPE_ENGAGEMENT` 8 (user management), `TYPE_SUBSCRIPTION` 12. The no-argument form used before v1.6.0 is deprecated.

Conditional availability: some apps enable/disable Engage intermittently to reduce serving costs, which hurts UX (stale content is not presented, some surfaces are not served). From v1.6.0, per-type checks reflect this: Continuation clusters remain enabled by default on all supported devices, while other cluster types are enabled and disabled intermittently. If that default does not suit the app, contact engage-developers@google.com.

Keep a periodic job checking availability: it can change with Android version upgrades, app upgrades, installs, and uninstalls, and content can be published once the service becomes available.

### Sign In card

`publishUserAccountManagementRequest` publishes a Sign In card directing users to the app's sign-in page so content (or more personalized content) can be published. Action URI (deep link to sign-in) is required; image (16:9, 1264x712) and title are each optional only if the other is provided; action text (CTA, e.g. "Sign in") and subtitle are optional.

### `updatePublishStatus`

Strongly recommended whenever no cluster is published — and worth sending in all scenarios, including `PUBLISHED`. It populates integration-health dashboards, lets Google avoid false alerts when non-publishing is expected, shows when data is vs. is not published, and may let Google nudge the user to act. Status codes (`AppEngagePublishStatusCode`):

- `PUBLISHED`
- `NOT_PUBLISHED_REQUIRES_SIGN_IN` — prefer publishing the Sign In card; use this status if that is not possible
- `NOT_PUBLISHED_REQUIRES_SUBSCRIPTION`
- `NOT_PUBLISHED_INELIGIBLE_LOCATION`
- `NOT_PUBLISHED_NO_ELIGIBLE_CONTENT`
- `NOT_PUBLISHED_FEATURE_DISABLED_BY_CLIENT` (v1.3.1)
- `NOT_PUBLISHED_CLIENT_ERROR` (v1.3.1)
- `NOT_PUBLISHED_SERVICE_ERROR` (v1.3.1)
- `NOT_PUBLISHED_OTHER` — contact engage-developers@google.com before using

### Error handling

Listen to the publish task result so failures can be recovered and resubmitted. Errors arrive as `AppEngageException` carrying an `AppEngageErrorCode`:

| Code | Name | Meaning |
|---|---|---|
| 1 | `SERVICE_NOT_FOUND` | Service not available on the device |
| 2 | `SERVICE_NOT_AVAILABLE` | Service present but unavailable at call time (e.g. explicitly disabled) |
| 3 | `SERVICE_CALL_EXECUTION_FAILURE` | Threading failure; can be retried |
| 4 | `SERVICE_CALL_PERMISSION_DENIED` | Caller not allowed to make the call |
| 5 | `SERVICE_CALL_INVALID_ARGUMENT` | Invalid data (e.g. more than the allowed number of clusters) |
| 6 | `SERVICE_CALL_INTERNAL` | Service-side error |
| 7 | `SERVICE_CALL_RESOURCE_EXHAUSTED` | Calls made too frequently |

## Step 3: Handle broadcast intents

A [`BroadcastReceiver`](https://developer.android.com/reference/android/content/BroadcastReceiver) for publish requests is required in addition to the publish job. Broadcasts exist for app reactivation and forced data sync; they are infrequent, sent only when the Engage Service judges content possibly stale (for example a week old), so users get fresh content even if the app has not run for a long time.

Register the receiver **both** ways (code in `read-broadcast-registration.md`, see Detail Files):

- Dynamically with `Context.registerReceiver()` for each action, using permission `BROADCAST_REQUEST_DATA_PUBLISH_PERMISSION` — covers apps still live in memory.
- Statically with a `<receiver>` tag in `AndroidManifest.xml` (`android:permission="com.google.android.engage.REQUEST_ENGAGE_DATA"`, exported and enabled) — covers apps not running.

Intent-to-call mapping: `com.google.android.engage.action.PUBLISH_RECOMMENDATION` → `publishRecommendationClusters`; `...PUBLISH_FEATURED` → `publishFeaturedCluster`; `...PUBLISH_CONTINUATION` → `publishContinuationCluster`.

## Verification and launch

- Step-by-step verification: [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow). FAQs: [Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Email engage-developers@google.com with the integrated APK ready for Google testing.
- Google verifies and reviews internally and contacts you if changes are needed.
- When testing passes, Google notifies you to publish the integrated APK to the Play Store.
- After Google confirms the APK is published, the Recommendation, Featured, and Continuation clusters become visible to users.

## Detail Files

Detail files live in `~/workspace/custom-skills/engage-sdk-integration/`; open each with `muse.read` when needed:

- `read-entity-attributes.md` — full attribute tables for `EbookEntity`, `AudiobookEntity`, and `BookSeriesEntity`, plus the `AudiobookEntity` builder example. Open when building or validating a read entity.
- `read-publishing-examples.md` — Kotlin and Java code for every `AppEngagePublishClient` call: `isServiceAvailable` (v1.6.0+ and deprecated pre-1.6.0), publishing each cluster, the Sign In card, `updatePublishStatus`, deletes, and error handling. Open when writing or debugging publishing code.
- `read-broadcast-registration.md` — dynamic (Kotlin/Java) and static (manifest XML) `BroadcastReceiver` registration for the three publish actions. Open when wiring up broadcast handling.
