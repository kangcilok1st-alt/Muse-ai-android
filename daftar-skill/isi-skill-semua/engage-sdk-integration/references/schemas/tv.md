# TV vertical schema — Engage SDK

Schema for the TV vertical in the Engage SDK: the publish client, cluster types, client methods, and each entity's required vs optional fields. Exact field types and setter/adder/getter signatures are in the detail file below.

## Client and clusters

- Client: `com.google.android.engage.service.AppEngagePublishClient` (construct with a `Context`, per SKILL.md).
- Cluster types: `TYPE_RECOMMENDATION`, `TYPE_FEATURED`, `TYPE_CONTINUATION`, `TYPE_SUBSCRIPTION`, `TYPE_ENGAGEMENT`.
- Intents: none listed.

## Client methods

| Method | Request type |
|---|---|
| `isServiceAvailable` | `ServiceAvailabilityRequest` |
| `publishRecommendationClusters` | `PublishRecommendationClustersRequest` |
| `publishFeaturedCluster` | `PublishFeaturedClusterRequest` |
| `publishContinuationCluster` | `PublishContinuationClusterRequest` |
| `publishSubscription` | `PublishSubscriptionRequest` |
| `publishUserAccountManagementRequest` | `PublishUserAccountManagementRequest` |
| `updatePublishStatus` | `PublishStatusRequest` |
| `deleteRecommendationsClusters` | `DeleteClustersRequest` |
| `deleteFeaturedCluster` | `DeleteClustersRequest` |
| `deleteContinuationCluster` | `DeleteClustersRequest` |
| `deleteSubscription` | `DeleteClustersRequest` |
| `deleteUserManagementCluster` | `DeleteClustersRequest` |

## Entities

Package is `com.google.android.engage.video.datamodel.<Entity>` unless a different package is shown. Required/optional below is the general requirement; the continuation trio noted under Rules becomes required in a ContinuationCluster.

- **MovieEntity** — Required: posterImages, name, playBackUri, availability, durationMillis, contentRatings, contentRatingsLegacies. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, infoPageUri, releaseDateEpochMillis, genres, downloadedOnDevice, price, platformSpecificPlaybackUris, recommendationReason, description, callToActionText, tags.
- **TvShowEntity** — Required: posterImages, name, infoPageUri, availability, seasonCount, contentRatings, platformSpecificPlaybackUris, contentRatingsLegacies. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, playBackUri, firstEpisodeAirDateEpochMillis, latestEpisodeAirDateEpochMillis, genres, price, recommendationReason, description, callToActionText, tags.
- **TvSeasonEntity** — Required: posterImages, name, infoPageUri, seasonNumber, seasonDisplayNumber, availability, episodeCount, contentRatings, contentRatingsLegacies. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, playBackUri, firstEpisodeAirDateEpochMillis, latestEpisodeAirDateEpochMillis, genres, price.
- **TvEpisodeEntity** — Required: posterImages, name, playBackUri, episodeNumber, episodeDisplayNumber, airDateEpochMillis, availability, contentRatings, durationMillis, contentRatingsLegacies. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, infoPageUri, genres, seasonNumber, seasonTitle, downloadedOnDevice, price, showTitle, isNextEpisodeAvailable, platformSpecificPlaybackUris, callToActionText, tags.
- **MediaActionFeedEntity** — Required: dataFeedElementId. Optional: name, recommendationReason, description, posterImages, callToActionText, tags.
- **LiveTvProgramEntity** — Required: none (all fields optional). Optional: channelId, channelName, channelLogoImage, platformSpecificPlaybackUris, contentRatings, genres, availabilityTimeWindows, posterImages, recommendationReason, description, entityId, name, callToActionText, tags.
- **LiveStreamingVideoEntity** — Required: posterImages, name, playBackUri, broadcaster. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, startTimeEpochMillis, endTimeEpochMillis, viewCount, broadcasterIcon, platformSpecificPlaybackUris, description, genres, contentRatings, recommendationReason, callToActionText, tags.
- **LiveTvChannelEntity** — Required: none (all fields optional). Optional: entityId, name, description, logoImage, contentRatings, platformSpecificPlaybackUris, recommendationReason, callToActionText, tags.
- **VideoClipEntity** — Required: posterImages, name, playBackUri, createdTimeEpochMillis, durationMillis, creator. Optional: entityId, lastEngagementTimeMillis, watchNextType, lastPlayBackPositionTimeMillis, availabilityTimeWindows, allAvailabilityTimeWindows, creatorImage, viewCount, downloadedOnDevice, platformSpecificPlaybackUris, callToActionText, tags.
- **RatingSystem** — Required: rating, agencyName. Optional: none.
- **PlatformSpecificUri** (`com.google.android.engage.common.datamodel.PlatformSpecificUri`) — Required: platformType, actionUri. Optional: none.
- **SubscriptionEntitlement** (`com.google.android.engage.common.datamodel.SubscriptionEntitlement`) — Required: entitlementId. Optional: displayName, expirationTimeMillis.
- **BundledSubscription** (`com.google.android.engage.common.datamodel.BundledSubscription`) — Required: none (all fields optional). Optional: bundledSubscriptionProviderPackageName, subscriptionType, expirationTimeMillis, entitlements.

## Rules and exceptions

- **Continuation clusters:** on MovieEntity, TvShowEntity, TvSeasonEntity, TvEpisodeEntity, LiveStreamingVideoEntity, and VideoClipEntity, `lastEngagementTimeMillis`, `watchNextType`, and `lastPlayBackPositionTimeMillis` are optional in general but required for a ContinuationCluster.
- **Accessor naming** follows the field (`setName`/`getName`, `addGenre`/`addGenres`/`getGenres`), with these exceptions: `downloadedOnDevice` reads via `isDownloadedOnDevice()`; `contentRatingsLegacies` reads via `getContentRatingsLegacy()` (singular) and writes via `addContentRatingsLegacy(...)`; TvSeasonEntity.`seasonNumber` and TvEpisodeEntity.`episodeNumber` have a setter and no getter listed.
- **Same name, different type:** TvSeasonEntity.`seasonNumber` is `Integer` (`setSeasonNumber(int)`); TvEpisodeEntity.`seasonNumber` is optional `String` (`setSeasonNumber(String)`).
- **Recorded type anomalies, kept verbatim:** on MovieEntity, TvShowEntity, TvSeasonEntity, and TvEpisodeEntity, `contentRatings` is typed `List<String>` while its adder takes `RatingSystem` (the live entities type it `List<@NonNull RatingSystem>`); `contentRatingsLegacies` is `List<List<String>>`; MediaActionFeedEntity.`posterImages` is `List<List<Image>>`. Check the detail file before coding against these.
- **Availability windows:** `availabilityTimeWindows` has a single-item adder only, except on LiveTvProgramEntity, which also has `addAvailabilityTimeWindows(List<DisplayTimeWindow>)`; `allAvailabilityTimeWindows` (on the six continuation-capable entities) has both `addAllAvailabilityTimeWindows(DisplayTimeWindow)` and the `List` form, and no getter listed.

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/tv-entity-fields.md` — full field-level schema for all 13 entities: exact type, required/optional, setter/adder (including bulk adders), getter, and ContinuationCluster requirements. Open it with `muse.read` whenever writing or verifying entity-builder code; this file alone does not carry the signatures.
