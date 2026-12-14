# Engage SDK — Listen (audio) vertical

Integrate the Engage SDK to deliver personalized recommendations and
continuation content for audio apps (music, podcasts, audiobooks, live radio)
across on-device surfaces: [Collections](https://android-developers.googleblog.com/2024/07/introducing-collections-powered-by-engage-sdk.html),
[Entertainment Space](https://blog.google/products/android/entertainment-space/), and the Play Store. It adds less than 50 KB
(compressed) to the average APK and takes most apps about a week. See the
[business site](http://play.google.com/console/about/programs/EngageSDK).

The Engage SDK Android skill helps integrate, debug, and resolve implementation issues. To install it ([GitHub](https://github.com/android/skills/tree/main/play/engage-sdk-integration)) from the
[Android CLI](https://developer.android.com/tools/agents/android-cli):

    android skills add engage-sdk-integration

## Category support and surfaces

Eligibility depends on the app's content category:

| Status | Categories | Surfaces |
|---|---|---|
| Supported (all surfaces) | Music streaming, audiobooks, podcasts, live radio | Collections, Entertainment Space, Play Store Apps tab, Play Store You tab, Play Store store listing page |
| Partially supported | Live audio streams | Collections, Entertainment Space |
| Not supported | MP3 player / library, music maker, audio recorder / converter / tool, music recognition, music education (supported in education) | — |

## Clusters and limits

Three cluster types. A cluster is a UI grouping; an entity is one item in it
(a playlist, audiobook, podcast, etc.).

- **Recommendation:** personalized suggestions from a single developer partner.
  At most 7 clusters, at most 50 entities each.
- **Continuation:** audio recently engaged with, from multiple partners in one
  grouping. At most 1 cluster, at most 20 entities; each partner may broadcast
  a maximum of 10 entities into it.
- **Featured:** a selection from multiple partners in a single cluster near the
  top of the UI, above all Recommendation clusters. At most 1 cluster, at most
  20 entities; each partner may broadcast up to 10 entities into it.

## Pre-work

Minimum API level 19. The design is based on a
[bound service](https://developer.android.com/guide/components/bound-services). Add the library (and its repository in the
project's build.gradle):

```groovy
dependencies {
    implementation 'com.google.android.engage:engage-core:1.6.0'
}
```

## Step 1: Provide entity data

Nine entity types: `MusicAlbumEntity`, `MusicArtistEntity`,
`MusicTrackEntity`, `MusicVideoEntity`, `PlaylistEntity`,
`PodcastSeriesEntity`, `PodcastEpisodeEntity`, `LiveRadioStationEntity`, and
`AudiobookEntity`. Full attribute tables and builder examples are in the
entity detail file below.

Rules common to all: at least one poster image is required; descriptions must
be within 200 characters; deep links can be used for
[attribution](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution); explicit content set to TRUE appears with an "E"
tag; where supported, last engagement time (epoch milliseconds) and progress
percentage complete (0–100) are recommended for Continuation items and may be
used for ranking.

Required fields beyond name and poster images:

- `MusicAlbumEntity`, `MusicArtistEntity`, `PodcastSeriesEntity`: info page URI
  (playback URI optional). Album also requires artists.
- `MusicTrackEntity`: playback URI and artists (info page URI optional).
- `MusicVideoEntity`, `PlaylistEntity`, `LiveRadioStationEntity`: playback URI
  (info page URI optional).
- `PodcastEpisodeEntity`: playback URI, podcast series title, duration, and
  publish date (info page URI optional).
- `AudiobookEntity`: at least one author and an action link URI. In the
  Continuation cluster, last engagement time and progress percentage complete
  (greater than 0, less than 100) are conditionally required.

### Image specifications

| Aspect ratio | Supported clusters | Minimum | Recommended |
|---|---|---|---|
| Square 1:1 | All (preferred for non-featured) | 300x300 | 1200x1200 |
| Landscape 16:9 / 1.91:1 | Featured and Continuation (16:9 preferred for Featured) | 640x360 / 600x314 | 1264x712 / 1200x628 |
| Portrait 4:5 | Recommendation | 480x600 | 960x1200 |

Formats: PNG, JPG, static GIF, WebP. Maximum file size 5120 KB. Keep important
content in the center 80% of the image.

## Step 2: Provide cluster data

Run the publish job in the background (for example with
[WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)), on a regular schedule or on events such as the user
opening the app. `AppEngagePublishClient` provides: `isServiceAvailable`,
`publishRecommendationClusters`, `publishFeaturedCluster`,
`publishContinuationCluster`, `publishUserAccountManagementRequest`,
`updatePublishStatus`, `deleteRecommendationsClusters`,
`deleteFeaturedCluster`, `deleteContinuationCluster`,
`deleteUserManagementCluster`, and `deleteClusters`. Kotlin/Java code for all
of them is in the publishing detail file below.

Key rules:

- **Publish APIs are upserts.** They replace existing content in one
  transaction; on error the whole request is rejected and existing state is
  maintained. Never call delete then publish to replace content.
- **Check availability per cluster type (v1.6.0+).** `isServiceAvailable`
  takes a `ServiceAvailabilityRequest` listing intended `ClusterType`s
  (`TYPE_RECOMMENDATION` 1, `TYPE_FEATURED` 2, `TYPE_CONTINUATION` 3,
  `TYPE_ENGAGEMENT` 8 for user management, `TYPE_SUBSCRIPTION` 12,
  `TYPE_UNKNOWN` 0) and returns a map of availability. The pre-1.6.0 no-arg
  form is deprecated. Keep a periodic job re-checking availability: it changes
  with Android upgrades and app installs/uninstalls. Note the conditional
  availability feature: for apps on intermittent ingestion, Continuation stays
  enabled by default while other cluster types toggle intermittently, which
  leaves stale content unserved; contact engage-developers@google.com if that
  default does not suit the app.
- **Sign In card:** `publishUserAccountManagementRequest` publishes a card
  directing users to sign in so content can be published or personalized.
  Action URI is required; an image (16:9, 1264x712) or a title must be
  provided; action text and subtitle are optional.
- **Always report publish status.** Call `updatePublishStatus` in every
  scenario, including `PUBLISHED`: it populates integration-health dashboards,
  prevents false alerts when nothing is published for an expected reason,
  shows when data is and is not published, and lets Google nudge users. Codes: `PUBLISHED`,
  `NOT_PUBLISHED_REQUIRES_SIGN_IN`, `NOT_PUBLISHED_REQUIRES_SUBSCRIPTION`,
  `NOT_PUBLISHED_INELIGIBLE_LOCATION`, `NOT_PUBLISHED_NO_ELIGIBLE_CONTENT`,
  and (v1.3.1+) `NOT_PUBLISHED_FEATURE_DISABLED_BY_CLIENT`,
  `NOT_PUBLISHED_CLIENT_ERROR`, `NOT_PUBLISHED_SERVICE_ERROR`, plus
  `NOT_PUBLISHED_OTHER` (contact engage-developers@google.com before using it).
  If content is unpublished because the user is not signed in, prefer the Sign
  In card; otherwise report `NOT_PUBLISHED_REQUIRES_SIGN_IN`.
- **Delete APIs are a last resort.** Call them only when there is no content to
  publish, and contact engage-developers@google.com first. The per-cluster
  deletes are available from v1.1.0; `deleteClusters` takes one or many cluster
  types.
- **Handle publish errors.** Listen to the task result; failures arrive as
  `AppEngageException` with an `AppEngageErrorCode`: 1 `SERVICE_NOT_FOUND`
  (not on device), 2 `SERVICE_NOT_AVAILABLE` (present but disabled),
  3 `SERVICE_CALL_EXECUTION_FAILURE` (threading; retryable),
  4 `SERVICE_CALL_PERMISSION_DENIED`, 5 `SERVICE_CALL_INVALID_ARGUMENT` (e.g.
  too many clusters), 6 `SERVICE_CALL_INTERNAL`,
  7 `SERVICE_CALL_RESOURCE_EXHAUSTED` (called too frequently).

## Step 3: Handle broadcast intents

A `BroadcastReceiver` is required in addition to the publish job, for app
reactivation and forced data sync when the Engage Service judges content stale
(for example, a week old); intents are infrequent by design. Register it both
ways: dynamically with `Context.registerReceiver()` (apps live in memory) and
statically with a `<receiver>` tag in `AndroidManifest.xml` (apps not running;
permission `com.google.android.engage.REQUEST_ENGAGE_DATA`, exported and
enabled). Registration code is in the broadcast detail file below.

- `com.google.android.engage.action.PUBLISH_RECOMMENDATION` → call
  `publishRecommendationClusters`
- `com.google.android.engage.action.PUBLISH_FEATURED` → call
  `publishFeaturedCluster`
- `com.google.android.engage.action.PUBLISH_CONTINUATION` → call
  `publishContinuationCluster`

## Verification, contact, and next steps

Verify the integration with the
[Engage developer integration workflow](https://developer.android.com/guide/playcore/engage/workflow); see the
[Engage SDK FAQ](https://developer.android.com/guide/playcore/engage/faq). Questions:
[engage-developers@google.com](mailto:engage-developers@google.com).

After integrating: email engage-developers@google.com with the integrated APK
ready for Google testing. Google verifies and reviews it internally and
contacts you if changes are needed. When testing passes, Google confirms you
can publish the updated APK to the Play Store; once that published APK is
confirmed, the Recommendation, Featured, and Continuation clusters become
visible to users.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/listen-entity-attributes.md`
  — full required/optional attribute tables for all nine listen entities
  and Java builder examples. Open with `muse.read` when
  building or validating entity data.
- `~/workspace/custom-skills/engage-sdk-integration/listen-publishing-examples.md`
  — Kotlin/Java code for every `AppEngagePublishClient` call (availability,
  publishing, Sign In card, publish status, deletes) and error handling. Open
  with `muse.read` when writing or debugging publishing code.
- `~/workspace/custom-skills/engage-sdk-integration/listen-broadcast-registration.md`
  — dynamic and static `BroadcastReceiver` registration in Kotlin, Java, and
  manifest XML. Open with `muse.read` when wiring up publish-request intents.
