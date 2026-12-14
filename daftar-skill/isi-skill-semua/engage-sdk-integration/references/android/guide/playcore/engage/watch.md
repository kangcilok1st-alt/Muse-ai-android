# Engage SDK — Watch (video) integration

Engage SDK delivers Continue Watching content and personalized
recommendations to [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/),
and the Play Store. It adds less than 50 KB (compressed) to the average APK
and takes most apps about a week of developer time. See the
[business site](http://play.google.com/console/about/programs/EngageSDK) and,
for Google TV Continue Watching, the
[TV integration guide](https://developer.android.com/guide/playcore/engage/tv).

**Engage SDK has superseded Media Home, which is now deprecated**; it
publishes content to more devices and form factors. Existing Media Home
integrations must migrate (Step 0 below); new integrations skip to Step 1.
Questions: [engage-developers@google.com](mailto:engage-developers@google.com).

Install the [Android skill](https://developer.android.com/tools/agents/android-skills)
([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration))
from the [Android CLI](https://developer.android.com/tools/agents/android-cli)
to integrate, debug, and resolve implementation issues:

    android skills add engage-sdk-integration

## Category support and surfaces

Eligibility depends on the app's content category:

| Status | Content category | Supported surfaces |
|---|---|---|
| **Supported** (all surfaces) | Movies & TV streaming; live TV / sports; on-demand video clips; sports videos; drama shorts; video podcasts | Collections; Entertainment Space; Play Store Apps tab; Play Store You tab; Play Store store listing page |
| **Partially supported** (some surfaces) | Video clips from news apps | Collections; Entertainment Space |
| **Not supported** | Remote controls; video downloaders, players, and editors; movie & TV reviews; movie tickets; TV guides; video calls & chatrooms | — |

## Clusters, limits, and pre-work

Three cluster types, published through a
[bound service](https://developer.android.com/guide/components/bound-services).
An **entity** is one item in a cluster (movie, TV show/series, live video, …).

- **Recommendation** — personalized suggestions from one developer partner.
- **Continuation** — unfinished videos and relevant newly released episodes
  from multiple partners in one grouping; each partner may broadcast at most
  10 entities here. Personalized recommendations plus personalized
  Continuation content create the best engagement.
- **Featured** — entities from multiple partners in one grouping; a single
  Featured cluster sits near the top, above all Recommendation clusters; each
  partner may broadcast up to 10 entities here.

Publish limits:

| Cluster type | Max clusters | Max entities in a cluster |
|---|---|---|
| Recommendation | 7 | 50 |
| Continuation | 1 | 20 |
| Featured | 1 | 20 |

Minimum API level: **19**. Add the library (and its repository in the
project `build.gradle`); see
[package visibility in Android 11](https://developer.android.com/about/versions/11/privacy/package-visibility):

```groovy
dependencies {
    implementation 'com.google.android.engage:engage-core:1.6.0'
}
```

## Step 0: Migrate from Media Home (existing integrations only)

Media Home model/API mapping (e.g. `PreviewChannel` →
`RecommendationCluster`, `PreviewChannelHelper` → `AppEngageVideoClient`,
`PreviewProgram`/`WatchNextProgram` split into per-type entity classes,
`VideoContract` no longer needed) and the change from separate
channel/program APIs to one combined cluster-plus-entities publish call are
in `watch-media-home-migration.md` (see Detail Files).

## Step 1: Provide entity data

Six Watch entities: `MovieEntity`, `TvShowEntity`, `TvSeasonEntity`,
`TvEpisodeEntity`, `LiveStreamingVideoEntity`, and `VideoClipEntity` (social
video, e.g. TikTok or YouTube). Full attribute tables and a builder example
are in `watch-entity-attributes.md`.

### Rules shared by all entities

- **Name: required. Poster images: required** — at least one, with an aspect
  ratio. Landscape is preferred; passing both portrait and landscape is
  recommended.
- **Platform-specific playback URIs:** optional for mobile, **required for
  Google TV** (listed for every entity except `TvSeasonEntity`).
- Deep links (playback/info page) may carry attribution; see the
  [FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution).
- **Availability** (Movie/TvShow/TvSeason/TvEpisode, optional):
  `AVAILABLE` (no further action), `FREE_WITH_SUBSCRIPTION` (after buying a
  subscription), `PAID_CONTENT` (purchase/rental required), `PURCHASED`
  (already purchased or rented).
- **Continuation cluster only — conditionally required:**
  - *Watch next type:* `CONTINUE` (watched more than 1 minute); `NEW`
    (finished episodic content, exactly one unwatched new episode); `NEXT`
    (finished ≥1 episode, more than one remains, or exactly one remains that
    is not `NEW` and was released before the user started); `WATCHLIST`
    (user explicitly added it).
  - *Last engagement time* (epoch milliseconds).
  - *Last playback position time* (epoch milliseconds), when type is
    `CONTINUE`.
- Call-to-action text and tags are optional on every entity. Offer price,
  genre, and content ratings (all free text; ratings follow the industry
  standard) are optional on Movie/TvShow/TvSeason/TvEpisode only.

### Per-entity requirements

| Entity | Required (beyond name/poster) | Distinctive optional fields |
|---|---|---|
| `MovieEntity` | Playback URI (mobile); duration (ms) | Info page URI; release date (epoch ms) |
| `TvShowEntity` | Info page URI | Playback URI; first/latest episode air date (epoch ms); season count (positive int) |
| `TvSeasonEntity` | Info page URI | Playback URI; display season number (string, v1.3.1); first/latest episode air date; episode count (positive int) |
| `TvEpisodeEntity` | Playback URI (mobile); duration (positive ms) | Info page URI; air date. Show title, season number, display episode number (string, v1.3.1): optional on mobile, **required for Google TV Continue Watching** |
| `LiveStreamingVideoEntity` | Playback URI (mobile) | Broadcaster; start/end time (epoch ms); view count (localized free text) |
| `VideoClipEntity` | Playback URI (mobile); duration (positive ms) | Created time (epoch ms); creator; creator image (avatar); view count (localized free text) |

### Image specifications

| Aspect ratio | Clusters | Minimum | Recommended |
|---|---|---|---|
| Landscape 16:9 / 1.91:1 | Featured, Continuation, Recommendation (16:9 preferred) | 640×360 / 600×314 | 1264×712 / 1200×628 |
| Portrait 9:16 | Recommendation (vertical `VideoClipEntity`) | 360×640 | 720×1280 |
| Portrait 4:5 / 2:3 | Recommendation, Continuation (cropped on phone cards) | 480×600 / 400×600 | 960×1200 / 800×1200 |
| Square 1:1 | Recommendation | 300×300 | 1200×1200 |

Formats: PNG, JPG, static GIF, WebP. Maximum file size 5120 KB. Keep
important content in the center 80% (safe area).

## Step 2: Publish clusters

Run the publish job in the background (e.g.
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)),
on a regular schedule or on events (app open, content change).
`AppEngagePublishClient` provides: `isServiceAvailable`,
`publishRecommendationClusters`, `publishFeaturedCluster`,
`publishContinuationCluster`, `publishUserAccountManagementRequest`,
`updatePublishStatus`, `deleteRecommendationsClusters`,
`deleteFeaturedCluster`, `deleteContinuationCluster`,
`deleteUserManagementCluster`, and `deleteClusters`. Kotlin/Java examples
for all of these are in `watch-publishing-examples.md`.

**Publish APIs are upserts:** one transaction removes the partner's existing
cluster data and stores the request's data; on error the whole request is
rejected and existing state is kept. Never call delete then publish to
replace content.

### `isServiceAvailable` (v1.6.0+, recommended)

Check availability per cluster type you intend to publish, via a
`ServiceAvailabilityRequest` of `ClusterType` values; the result is a
type→boolean map. An unsuccessful task means the IPC call itself failed
(handle/retry).

| Cluster type | Constant | Value |
|---|---|---|
| Unknown | `TYPE_UNKNOWN` | 0 |
| Recommendation | `TYPE_RECOMMENDATION` | 1 |
| Featured | `TYPE_FEATURED` | 2 |
| Continuation | `TYPE_CONTINUATION` | 3 |
| User management | `TYPE_ENGAGEMENT` | 8 |
| Subscription | `TYPE_SUBSCRIPTION` | 12 |

Conditional availability: some apps enable/disable Engage intermittently to
reduce serving costs, but stale content then is not presented and some
surfaces are not served. From v1.6.0, Continuation stays enabled by default
on all supported devices while other types may be intermittent; contact
engage-developers@google.com if that default does not suit. The pre-v1.6.0
no-argument `isServiceAvailable` is deprecated (example in the detail file).
Keep a periodic job rechecking availability — it changes with Android and
app upgrades, installs, and uninstalls — so data publishes once the service
becomes available.

### Publish calls and sign-in card

- `publishRecommendationClusters(PublishRecommendationClustersRequest)` —
  clusters built with `RecommendationCluster.Builder` (title + entities).
- `publishFeaturedCluster(PublishFeaturedClusterRequest)` — one
  `FeaturedCluster`.
- `publishContinuationCluster(PublishContinuationClusterRequest)` — one
  `ContinuationCluster`.
- `publishUserAccountManagementRequest(...)` — publishes a Sign In card
  directing users to the app's sign-in page so content (or more personalized
  content) can be published:

  | Attribute | Requirement |
  |---|---|
  | Action URI (deep link to sign-in) | Required |
  | Image (16:9, 1264×712) | Optional; required if no title |
  | Title | Optional; required if no image |
  | Action text (CTA, e.g. "Sign in") | Optional |
  | Subtitle | Optional |

### `updatePublishStatus`

Strongly recommended whenever no cluster is published — and report
`PUBLISHED` when content is published too. Explicit status populates health
dashboards, avoids false alerts when not publishing is expected, shows when
data was published, and lets Google nudge users to act. Codes
(`AppEngagePublishStatusCode`): `PUBLISHED`,
`NOT_PUBLISHED_REQUIRES_SIGN_IN`, `NOT_PUBLISHED_REQUIRES_SUBSCRIPTION`,
`NOT_PUBLISHED_INELIGIBLE_LOCATION`, `NOT_PUBLISHED_NO_ELIGIBLE_CONTENT`,
`NOT_PUBLISHED_FEATURE_DISABLED_BY_CLIENT` (v1.3.1),
`NOT_PUBLISHED_CLIENT_ERROR` (v1.3.1), `NOT_PUBLISHED_SERVICE_ERROR`
(v1.3.1), `NOT_PUBLISHED_OTHER` (contact engage-developers@google.com before
using). If content is unpublished because the user is not signed in, publish
the Sign In card; if that is impossible, report
`NOT_PUBLISHED_REQUIRES_SIGN_IN`.

### Delete APIs

`deleteRecommendationsClusters`, `deleteFeaturedCluster`,
`deleteContinuationCluster`, and `deleteUserManagementCluster` (each since
v1.1.0), plus `deleteClusters(DeleteClustersRequest)` for one or more
`ClusterType`s. Call delete **only when there is no content to publish**,
never as part of replacing content, and contact
engage-developers@google.com before using them. On error the request is
rejected and existing state is kept.

### Error handling

Listen to each publish task's result so failures can be recovered and
resubmitted. Errors arrive as `AppEngageException` with an
`@AppEngageErrorCode`:

| Code | Name | Meaning |
|---|---|---|
| 1 | `SERVICE_NOT_FOUND` | Service not available on this device |
| 2 | `SERVICE_NOT_AVAILABLE` | Service present but unavailable now (e.g. explicitly disabled) |
| 3 | `SERVICE_CALL_EXECUTION_FAILURE` | Threading failure; can be retried |
| 4 | `SERVICE_CALL_PERMISSION_DENIED` | Caller not allowed to make the call |
| 5 | `SERVICE_CALL_INVALID_ARGUMENT` | Invalid data (e.g. too many clusters) |
| 6 | `SERVICE_CALL_INTERNAL` | Service-side error |
| 7 | `SERVICE_CALL_RESOURCE_EXHAUSTED` | Calls made too frequently |

## Step 3: Handle broadcast intents

Besides scheduled publishing, register a `BroadcastReceiver` for publish
requests. Broadcasts serve app reactivation and forced data sync; they are
infrequent, sent when the service judges content may be stale (e.g. a week
old), so users get fresh content even if the app has not run for a long
time. Register **both** ways (full Kotlin/Java/manifest code in
`watch-broadcast-registration.md`):

- **Dynamically** with `Context.registerReceiver()` on the application
  context, one `IntentFilter` per action, permission
  `BroadcastReceiverPermissions.BROADCAST_REQUEST_DATA_PUBLISH_PERMISSION`,
  scheduler `null` — reaches apps still live in memory.
- **Statically** with a `<receiver>` in `AndroidManifest.xml`
  (`android:permission="com.google.android.engage.REQUEST_ENGAGE_DATA"`,
  `exported` and `enabled` true) — reaches the app when it is not running.

On each intent, start the matching publish call:

- `com.google.android.engage.action.PUBLISH_RECOMMENDATION` →
  `publishRecommendationClusters`
- `com.google.android.engage.action.PUBLISH_FEATURED` →
  `publishFeaturedCluster`
- `com.google.android.engage.action.PUBLISH_CONTINUATION` →
  `publishContinuationCluster`

## Verification, FAQ, and launch

- Verify with the
  [Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow);
  see the [FAQ](https://developer.android.com/guide/playcore/engage/faq).
- Email [engage-developers@google.com](mailto:engage-developers@google.com)
  with the integrated APK ready for Google testing. Google verifies and
  reviews internally and contacts you about any required changes.
- When testing passes, Google notifies you that you may publish the updated
  APK to the Play Store. After Google confirms publication, Recommendation,
  Featured, and Continuation clusters may be published and visible to users.

## Detail Files

Detail files live in `~/workspace/custom-skills/engage-sdk-integration/`.
Open each with `muse.read` only when its topic comes up:

- `watch-media-home-migration.md` — Media Home → Engage model mapping table
  and old-vs-new publishing code. Open only when migrating an existing
  Media Home integration (Step 0).
- `watch-entity-attributes.md` — full per-entity attribute tables, image
  specifications, and a `MovieEntity` builder example (Kotlin/Java). Open
  when building or validating entity data (Step 1).
- `watch-publishing-examples.md` — full Kotlin/Java examples for
  `isServiceAvailable` (v1.6.0+ and deprecated pre-v1.6.0), all publish
  calls, the sign-in card, `updatePublishStatus`, delete APIs, and error
  handling. Open when writing or debugging publishing code (Step 2).
- `watch-broadcast-registration.md` — full dynamic-registration
  Kotlin/Java and static manifest receiver code. Open when implementing
  broadcast handling (Step 3).
