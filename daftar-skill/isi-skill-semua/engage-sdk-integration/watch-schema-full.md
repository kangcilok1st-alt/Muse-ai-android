# Watch Schema — Full

Complete field schema for the WATCH vertical in the Engage SDK: every entity field with exact type, requirement, setter/adder/adderAll, and getter. Open when exact builder method signatures or per-field types matter.

- Client: `com.google.android.engage.service.AppEngagePublishClient`
- Cluster types: `TYPE_RECOMMENDATION`, `TYPE_FEATURED`, `TYPE_CONTINUATION`
- Entities (9), all in package `com.google.android.engage.video.datamodel.<EntityName>`: `MovieEntity`, `TvShowEntity`, `TvSeasonEntity`, `TvEpisodeEntity`, `MediaActionFeedEntity`, `LiveTvProgramEntity`, `LiveStreamingVideoEntity`, `LiveTvChannelEntity`, `VideoClipEntity`.
- Intents: none (`{}`).

How to read: field definitions are given once below, with variants where type or nullability differs by entity. Each entity's Required/Optional field lists below give membership and requirement. Abbreviations: Movie, Show, Season, Episode, Feed (`MediaActionFeedEntity`), LiveProg (`LiveTvProgramEntity`), LiveStream (`LiveStreamingVideoEntity`), LiveChan (`LiveTvChannelEntity`), Clip (`VideoClipEntity`). The six "core" entities are Movie, Show, Season, Episode, LiveStream, Clip.

## Shared fields

| Field | Type | Builder | Getter | Applies to |
|---|---|---|---|---|
| `entityId` | `String`; LiveProg/LiveChan: `@NonNull String` | `setEntityId(String)`; LiveProg/LiveChan: `setEntityId(@NonNull String)` | `getEntityId()` | Optional in core six, LiveProg, LiveChan; absent in Feed |
| `posterImages` | `List<Image>`; Feed: `List<List<Image>>`; LiveProg: `List<@NonNull Image>` | `addPosterImage(Image)` (Feed/LiveProg: `addPosterImage(@NonNull Image)`), `addPosterImages(List<Image>)` | `getPosterImages()` | Required in core six; Optional in Feed, LiveProg; absent in LiveChan |
| `name` | `String`; Feed/LiveProg/LiveChan: `@NonNull String` | `setName(String)`; Feed/LiveProg/LiveChan: `setName(@NonNull String)` | `getName()` | Required in core six; Optional in Feed, LiveProg, LiveChan |
| `lastEngagementTimeMillis` | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Optional in core six; required for `ContinuationCluster` |
| `watchNextType` | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Optional in core six; required for `ContinuationCluster` |
| `lastPlayBackPositionTimeMillis` | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Optional in core six; required for `ContinuationCluster` |
| `availabilityTimeWindows` | `List<DisplayTimeWindow>`; LiveProg: `List<@NonNull DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` (LiveProg: `addAvailabilityTimeWindow(@NonNull DisplayTimeWindow)` plus `addAvailabilityTimeWindows(List<DisplayTimeWindow>)`; core six have no adderAll) | `getAvailabilityTimeWindows()` | Optional in core six, LiveProg |
| `allAvailabilityTimeWindows` | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow)`, `addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | none listed | Optional in core six |
| `playBackUri` | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` | Required in Movie, Episode, LiveStream, Clip; Optional in Show, Season |
| `infoPageUri` | `Uri` | `setInfoPageUri(Uri)` | `getInfoPageUri()` | Required in Show, Season; Optional in Movie, Episode |
| `availability` | `@ContentAvailability int` | `setAvailability(@ContentAvailability int)` | `getAvailability()` | Required in Movie, Show, Season, Episode |
| `durationMillis` | `Long` | `setDurationMillis(long)` | `getDurationMillis()` | Required in Movie, Episode, Clip |
| `genres` | `List<String>`; LiveProg/LiveStream: `List<@NonNull String>` | `addGenre(String)` (LiveProg/LiveStream: `addGenre(@NonNull String)`), `addGenres(List<String>)` | `getGenres()` | Optional in Movie, Show, Season, Episode, LiveProg, LiveStream |
| `contentRatings` | `List<String>`; LiveProg/LiveStream/LiveChan: `List<@NonNull RatingSystem>` | `addContentRating(RatingSystem)` (LiveProg/LiveStream/LiveChan: `addContentRating(@NonNull RatingSystem)`), `addContentRatings(List<RatingSystem>)` | `getContentRatings()` | Required in Movie, Show, Season, Episode; Optional in LiveProg, LiveStream, LiveChan |
| `contentRatingsLegacies` | `List<List<String>>` | `addContentRatingsLegacy(String)`, `addContentRatingsLegacy(List<String>)` | `getContentRatingsLegacy()` | Required in Movie, Show, Season, Episode |
| `downloadedOnDevice` | `Boolean` | `setDownloadedOnDevice(boolean)` | `isDownloadedOnDevice()` | Optional in Movie, Episode, Clip |
| `price` | `Price` | `setPrice(Price)` | `getPrice()` | Optional in Movie, Show, Season, Episode |
| `platformSpecificPlaybackUris` | `List<PlatformSpecificUri>`; LiveProg/LiveChan: `List<@NonNull PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri)` (LiveProg/LiveChan: `addPlatformSpecificPlaybackUri(@NonNull PlatformSpecificUri)`), `addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` | Required in Show; Optional in Movie, Episode, LiveProg, LiveStream, LiveChan, Clip |
| `recommendationReason` | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` | Optional in Movie, Show, Feed, LiveProg, LiveStream, LiveChan |
| `description` | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` | Optional in Movie, Show, Feed, LiveProg, LiveStream, LiveChan |
| `callToActionText` | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` | Optional in all except Season |
| `tags` | `List<@NonNull String>` | `addTag(@NonNull String)`, `addTags(List<String>)` | `getTags()` | Optional in all except Season |

## Entity-specific fields

| Field | Type | Builder | Getter | Applies to |
|---|---|---|---|---|
| `releaseDateEpochMillis` | `Long` | `setReleaseDateEpochMillis(long)` | `getReleaseDateEpochMillis()` | Optional, Movie |
| `firstEpisodeAirDateEpochMillis` | `Long` | `setFirstEpisodeAirDateEpochMillis(long)` | `getFirstEpisodeAirDateEpochMillis()` | Optional, Show, Season |
| `latestEpisodeAirDateEpochMillis` | `Long` | `setLatestEpisodeAirDateEpochMillis(long)` | `getLatestEpisodeAirDateEpochMillis()` | Optional, Show, Season |
| `seasonCount` | `Integer` | `setSeasonCount(int)` | `getSeasonCount()` | Required, Show |
| `seasonNumber` | Season: `Integer`; Episode: `String` | Season: `setSeasonNumber(int)`; Episode: `setSeasonNumber(String)` | Season: none listed; Episode: `getSeasonNumber()` | Required in Season; Optional in Episode |
| `seasonDisplayNumber` | `String` | `setSeasonDisplayNumber(String)` | `getSeasonDisplayNumber()` | Required, Season |
| `episodeCount` | `Integer` | `setEpisodeCount(int)` | `getEpisodeCount()` | Required, Season |
| `episodeNumber` | `Integer` | `setEpisodeNumber(int)` | none listed | Required, Episode |
| `episodeDisplayNumber` | `String` | `setEpisodeDisplayNumber(String)` | `getEpisodeDisplayNumber()` | Required, Episode |
| `airDateEpochMillis` | `Long` | `setAirDateEpochMillis(long)` | `getAirDateEpochMillis()` | Required, Episode |
| `seasonTitle` | `String` | `setSeasonTitle(String)` | `getSeasonTitle()` | Optional, Episode |
| `showTitle` | `String` | `setShowTitle(String)` | `getShowTitle()` | Optional, Episode |
| `isNextEpisodeAvailable` | `Boolean` | `setIsNextEpisodeAvailable(boolean)` | `getIsNextEpisodeAvailable()` | Optional, Episode |
| `dataFeedElementId` | `@NonNull String` | `setDataFeedElementId(@NonNull String)` | `getDataFeedElementId()` | Required, Feed |
| `channelId` | `@NonNull String` | `setChannelId(@NonNull String)` | `getChannelId()` | Optional, LiveProg |
| `channelName` | `@NonNull String` | `setChannelName(@NonNull String)` | `getChannelName()` | Optional, LiveProg |
| `channelLogoImage` | `@NonNull Image` | `setChannelLogoImage(@NonNull Image)` | `getChannelLogoImage()` | Optional, LiveProg |
| `startTimeEpochMillis` | `Long` | `setStartTimeEpochMillis(long)` | `getStartTimeEpochMillis()` | Optional, LiveStream |
| `endTimeEpochMillis` | `Long` | `setEndTimeEpochMillis(long)` | `getEndTimeEpochMillis()` | Optional, LiveStream |
| `broadcaster` | `String` | `setBroadcaster(String)` | `getBroadcaster()` | Required, LiveStream |
| `viewCount` | `String` | `setViewCount(String)` | `getViewCount()` | Optional, LiveStream, Clip |
| `broadcasterIcon` | `Image` | `setBroadcasterIcon(Image)` | `getBroadcasterIcon()` | Optional, LiveStream |
| `logoImage` | `@NonNull Image` | `setLogoImage(@NonNull Image)` | `getLogoImage()` | Optional, LiveChan |
| `createdTimeEpochMillis` | `Long` | `setCreatedTimeEpochMillis(long)` | `getCreatedTimeEpochMillis()` | Required, Clip |
| `creator` | `String` | `setCreator(String)` | `getCreator()` | Required, Clip |
| `creatorImage` | `Image` | `setCreatorImage(Image)` | `getCreatorImage()` | Optional, Clip |

## Fields by entity

### MovieEntity (23 fields)
**Required:** `posterImages`, `name`, `playBackUri`, `availability`, `durationMillis`, `contentRatings`, `contentRatingsLegacies`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `infoPageUri`, `releaseDateEpochMillis`, `genres`, `downloadedOnDevice`, `price`, `platformSpecificPlaybackUris`, `recommendationReason`, `description`, `callToActionText`, `tags`

### TvShowEntity (23 fields)
**Required:** `posterImages`, `name`, `infoPageUri`, `availability`, `seasonCount`, `contentRatings`, `contentRatingsLegacies`, `platformSpecificPlaybackUris`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `playBackUri`, `firstEpisodeAirDateEpochMillis`, `latestEpisodeAirDateEpochMillis`, `genres`, `price`, `recommendationReason`, `description`, `callToActionText`, `tags`

### TvSeasonEntity (20 fields)
**Required:** `posterImages`, `name`, `infoPageUri`, `seasonNumber`, `seasonDisplayNumber`, `availability`, `episodeCount`, `contentRatings`, `contentRatingsLegacies`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `playBackUri`, `firstEpisodeAirDateEpochMillis`, `latestEpisodeAirDateEpochMillis`, `genres`, `price`

### TvEpisodeEntity (27 fields)
**Required:** `posterImages`, `name`, `playBackUri`, `episodeNumber`, `episodeDisplayNumber`, `airDateEpochMillis`, `availability`, `contentRatings`, `contentRatingsLegacies`, `durationMillis`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `infoPageUri`, `genres`, `seasonNumber`, `seasonTitle`, `downloadedOnDevice`, `price`, `showTitle`, `isNextEpisodeAvailable`, `platformSpecificPlaybackUris`, `callToActionText`, `tags`

### MediaActionFeedEntity (7 fields)
**Required:** `dataFeedElementId`
**Optional:** `name`, `recommendationReason`, `description`, `posterImages`, `callToActionText`, `tags`

### LiveTvProgramEntity (14 fields)
**Required:** none
**Optional:** `channelId`, `channelName`, `channelLogoImage`, `platformSpecificPlaybackUris`, `contentRatings`, `genres`, `availabilityTimeWindows`, `posterImages`, `recommendationReason`, `description`, `entityId`, `name`, `callToActionText`, `tags`

### LiveStreamingVideoEntity (21 fields)
**Required:** `posterImages`, `name`, `playBackUri`, `broadcaster`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `startTimeEpochMillis`, `endTimeEpochMillis`, `viewCount`, `broadcasterIcon`, `platformSpecificPlaybackUris`, `description`, `genres`, `contentRatings`, `recommendationReason`, `callToActionText`, `tags`

### LiveTvChannelEntity (9 fields)
**Required:** none
**Optional:** `entityId`, `name`, `description`, `logoImage`, `contentRatings`, `platformSpecificPlaybackUris`, `recommendationReason`, `callToActionText`, `tags`

### VideoClipEntity (18 fields)
**Required:** `posterImages`, `name`, `playBackUri`, `createdTimeEpochMillis`, `durationMillis`, `creator`
**Optional:** `entityId`, `lastEngagementTimeMillis`, `watchNextType`, `lastPlayBackPositionTimeMillis`, `availabilityTimeWindows`, `allAvailabilityTimeWindows`, `creatorImage`, `viewCount`, `downloadedOnDevice`, `platformSpecificPlaybackUris`, `callToActionText`, `tags`

## Client methods

Method → request type on `AppEngagePublishClient`:

- `isServiceAvailable` → `ServiceAvailabilityRequest`
- `publishRecommendationClusters` → `PublishRecommendationClustersRequest`
- `publishFeaturedCluster` → `PublishFeaturedClusterRequest`
- `publishContinuationCluster` → `PublishContinuationClusterRequest`
- `publishSubscription` → `PublishSubscriptionRequest`
- `publishUserAccountManagementRequest` → `PublishUserAccountManagementRequest`
- `updatePublishStatus` → `PublishStatusRequest`
- `deleteRecommendationsClusters`, `deleteFeaturedCluster`, `deleteContinuationCluster`, `deleteSubscription`, `deleteUserManagementCluster` → `DeleteClustersRequest`

## Detail Files

- `references/schemas/watch.md` — condensed WATCH schema summary; open with `muse.read` when the summary suffices and exact per-field signatures are not needed.
