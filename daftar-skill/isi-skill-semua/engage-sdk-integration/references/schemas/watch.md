# WATCH Vertical Schema — Engage SDK

Client: `com.google.android.engage.service.AppEngagePublishClient`. Cluster types: `TYPE_RECOMMENDATION`, `TYPE_FEATURED`, `TYPE_CONTINUATION`. No intents are defined. All nine entities live in `com.google.android.engage.video.datamodel` (e.g. `…datamodel.MovieEntity`).

This is the condensed schema: shared fields stated once, then each entity's required/optional membership. Exact per-field types, setters/adders, and getters for every entity are in the detail file below.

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
| `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteContinuationCluster`, `deleteSubscription`, `deleteUserManagementCluster` | `DeleteClustersRequest` |

## Shared fields

Builder pattern: scalar fields use `set<Field>(value)`; list fields use `add<Singular>(item)` plus, where listed, `add<Plural>(List<…>)`. Getters are `get<Field>()`, except `downloadedOnDevice` → `isDownloadedOnDevice()`. Requirement (Required/Optional) varies by entity — see each entity below.

- `entityId` — `String` (`@NonNull String` on `LiveTvProgramEntity`, `LiveTvChannelEntity`)
- `posterImages` — `List<Image>`; `addPosterImage(Image)` / `addPosterImages(List<Image>)`. Variants: `MediaActionFeedEntity` types it `List<List<Image>>` with `addPosterImage(@NonNull Image)`; `LiveTvProgramEntity` uses `List<@NonNull Image>`
- `name` — `String`; `@NonNull String` and Optional on `MediaActionFeedEntity`, `LiveTvProgramEntity`, `LiveTvChannelEntity`, Required elsewhere it appears
- Continuation trio — Optional generally, but **required for `ContinuationCluster`** on `MovieEntity`, `TvShowEntity`, `TvSeasonEntity`, `TvEpisodeEntity`, `LiveStreamingVideoEntity`, `VideoClipEntity`: `lastEngagementTimeMillis` (`long`), `watchNextType` (`@WatchNextType int`), `lastPlayBackPositionTimeMillis` (`long`)
- `availabilityTimeWindows` — `List<DisplayTimeWindow>`; `addAvailabilityTimeWindow(DisplayTimeWindow)`. Only `LiveTvProgramEntity` (`List<@NonNull DisplayTimeWindow>`) also has `addAvailabilityTimeWindows(List<DisplayTimeWindow>)`
- `allAvailabilityTimeWindows` — `List<List<DisplayTimeWindow>>`; adder is `addAllAvailabilityTimeWindows(DisplayTimeWindow)` (single item), bulk form `addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)`
- `playBackUri`, `infoPageUri` — `Uri`
- `availability` — `@ContentAvailability int`
- `durationMillis` — `long`
- `genres` — `List<String>` (`List<@NonNull String>` on live entities); `addGenre(String)` / `addGenres(List<String>)`
- `contentRatings` — typed `List<String>` on `MovieEntity`/TV entities but the adder takes `addContentRating(RatingSystem)` / `addContentRatings(List<RatingSystem>)`; on live entities typed `List<@NonNull RatingSystem>` with `@NonNull` adder parameters
- `contentRatingsLegacies` — `List<List<String>>`, only on `MovieEntity`/TV entities, Required there alongside `contentRatings`; `addContentRatingsLegacy(String)` and overload `addContentRatingsLegacy(List<String>)`, getter `getContentRatingsLegacy()`
- `downloadedOnDevice` — `boolean`
- `price` — `Price`
- `platformSpecificPlaybackUris` — `List<PlatformSpecificUri>` (`List<@NonNull PlatformSpecificUri>` on live entities); `addPlatformSpecificPlaybackUri(…)` / `addPlatformSpecificPlaybackUris(List<…>)`
- `recommendationReason` — `@NonNull RecommendationReason`, Optional
- `description`, `callToActionText` — `@NonNull String`, Optional
- `tags` — `List<@NonNull String>`, Optional; `addTag(@NonNull String)` / `addTags(List<String>)`

## Entities

### MovieEntity (23 fields)
- Required: `posterImages`, `name`, `playBackUri`, `availability`, `durationMillis`, `contentRatings`, `contentRatingsLegacies`
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `infoPageUri`, `releaseDateEpochMillis` (`long`), `genres`, `downloadedOnDevice`, `price`, `platformSpecificPlaybackUris`, `recommendationReason`, `description`, `callToActionText`, `tags`

### TvShowEntity (23 fields)
- Required: `posterImages`, `name`, `infoPageUri`, `availability`, `seasonCount` (`int`), `contentRatings`, `contentRatingsLegacies`, `platformSpecificPlaybackUris`
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `playBackUri`, `firstEpisodeAirDateEpochMillis` (`long`), `latestEpisodeAirDateEpochMillis` (`long`), `genres`, `price`, `recommendationReason`, `description`, `callToActionText`, `tags`

### TvSeasonEntity (20 fields)
- Required: `posterImages`, `name`, `infoPageUri`, `seasonNumber` (`int`, setter only — no getter listed), `seasonDisplayNumber` (`String`), `availability`, `episodeCount` (`int`), `contentRatings`, `contentRatingsLegacies`
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `playBackUri`, `firstEpisodeAirDateEpochMillis`, `latestEpisodeAirDateEpochMillis`, `genres`, `price`
- No `platformSpecificPlaybackUris`, `recommendationReason`, `description`, `callToActionText`, or `tags`.

### TvEpisodeEntity (27 fields)
- Required: `posterImages`, `name`, `playBackUri`, `episodeNumber` (`int`, setter only — no getter listed), `episodeDisplayNumber` (`String`), `airDateEpochMillis` (`long`), `availability`, `contentRatings`, `contentRatingsLegacies`, `durationMillis`
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `infoPageUri`, `genres`, `seasonNumber` (`String` here, unlike `TvSeasonEntity`'s `int`), `seasonTitle` (`String`), `downloadedOnDevice`, `price`, `showTitle` (`String`), `isNextEpisodeAvailable` (`boolean`), `platformSpecificPlaybackUris`, `callToActionText`, `tags`
- No `recommendationReason` or `description`.

### MediaActionFeedEntity (7 fields)
- Required: `dataFeedElementId` (`@NonNull String`)
- Optional: `name`, `recommendationReason`, `description`, `posterImages`, `callToActionText`, `tags`

### LiveTvProgramEntity (14 fields)
- Required: none — every field is Optional.
- Optional: `channelId` (`@NonNull String`), `channelName` (`@NonNull String`), `channelLogoImage` (`@NonNull Image`), `platformSpecificPlaybackUris`, `contentRatings`, `genres`, `availabilityTimeWindows`, `posterImages`, `recommendationReason`, `description`, `entityId`, `name`, `callToActionText`, `tags`

### LiveStreamingVideoEntity (21 fields)
- Required: `posterImages`, `name`, `playBackUri`, `broadcaster` (`String`)
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `startTimeEpochMillis` (`long`), `endTimeEpochMillis` (`long`), `viewCount` (`String`), `broadcasterIcon` (`Image`), `platformSpecificPlaybackUris`, `description`, `genres`, `contentRatings`, `recommendationReason`, `callToActionText`, `tags`

### LiveTvChannelEntity (9 fields)
- Required: none — every field is Optional.
- Optional: `entityId`, `name`, `description`, `logoImage` (`@NonNull Image`), `contentRatings`, `platformSpecificPlaybackUris`, `recommendationReason`, `callToActionText`, `tags`

### VideoClipEntity (18 fields)
- Required: `posterImages`, `name`, `playBackUri`, `createdTimeEpochMillis` (`long`), `durationMillis`, `creator` (`String`)
- Optional: `entityId`, continuation trio, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `creatorImage` (`Image`), `viewCount` (`String`), `downloadedOnDevice`, `platformSpecificPlaybackUris`, `callToActionText`, `tags`

## Detail Files

- `~/workspace/custom-skills/engage-sdk-integration/watch-schema-full.md` — verbatim full JSON schema: every field of all nine entities with exact type, requirement, setter/adder/adderAll, getter, and `requiredFor`. Open with `muse.read` when exact builder signatures or a field's precise type/nullability matter.
