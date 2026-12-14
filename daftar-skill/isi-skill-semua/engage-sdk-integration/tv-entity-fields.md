# TV vertical — full entity field schema (Engage SDK)

Detail file for `references/schemas/tv.md`. Every field of every TV entity, with its exact type, requirement, and builder/accessor signatures as recorded in the schema. `R` = Required, `O` = Optional. Open this when writing or checking publishing code for a specific entity; the main schema lists which fields are required vs optional.

## MovieEntity

`com.google.android.engage.video.datamodel.MovieEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| playBackUri | R | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| infoPageUri | O | `Uri` | `setInfoPageUri(Uri)` | `getInfoPageUri()` |  |
| releaseDateEpochMillis | O | `Long` | `setReleaseDateEpochMillis(long)` | `getReleaseDateEpochMillis()` |  |
| availability | R | `@ContentAvailability int` | `setAvailability(@ContentAvailability int)` | `getAvailability()` |  |
| durationMillis | R | `Long` | `setDurationMillis(long)` | `getDurationMillis()` |  |
| genres | O | `List<String>` | `addGenre(String); addGenres(List<String>)` | `getGenres()` |  |
| contentRatings | R | `List<String>` | `addContentRating(RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| downloadedOnDevice | O | `Boolean` | `setDownloadedOnDevice(boolean)` | `isDownloadedOnDevice()` |  |
| price | O | `Price` | `setPrice(Price)` | `getPrice()` |  |
| platformSpecificPlaybackUris | O | `List<PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| contentRatingsLegacies | R | `List<List<String>>` | `addContentRatingsLegacy(String); addContentRatingsLegacy(List<String>)` | `getContentRatingsLegacy()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## TvShowEntity

`com.google.android.engage.video.datamodel.TvShowEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| infoPageUri | R | `Uri` | `setInfoPageUri(Uri)` | `getInfoPageUri()` |  |
| playBackUri | O | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| firstEpisodeAirDateEpochMillis | O | `Long` | `setFirstEpisodeAirDateEpochMillis(long)` | `getFirstEpisodeAirDateEpochMillis()` |  |
| latestEpisodeAirDateEpochMillis | O | `Long` | `setLatestEpisodeAirDateEpochMillis(long)` | `getLatestEpisodeAirDateEpochMillis()` |  |
| availability | R | `@ContentAvailability int` | `setAvailability(@ContentAvailability int)` | `getAvailability()` |  |
| seasonCount | R | `Integer` | `setSeasonCount(int)` | `getSeasonCount()` |  |
| genres | O | `List<String>` | `addGenre(String); addGenres(List<String>)` | `getGenres()` |  |
| contentRatings | R | `List<String>` | `addContentRating(RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| price | O | `Price` | `setPrice(Price)` | `getPrice()` |  |
| platformSpecificPlaybackUris | R | `List<PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| contentRatingsLegacies | R | `List<List<String>>` | `addContentRatingsLegacy(String); addContentRatingsLegacy(List<String>)` | `getContentRatingsLegacy()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## TvSeasonEntity

`com.google.android.engage.video.datamodel.TvSeasonEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| infoPageUri | R | `Uri` | `setInfoPageUri(Uri)` | `getInfoPageUri()` |  |
| playBackUri | O | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| seasonNumber | R | `Integer` | `setSeasonNumber(int)` | `— (none listed)` |  |
| seasonDisplayNumber | R | `String` | `setSeasonDisplayNumber(String)` | `getSeasonDisplayNumber()` |  |
| firstEpisodeAirDateEpochMillis | O | `Long` | `setFirstEpisodeAirDateEpochMillis(long)` | `getFirstEpisodeAirDateEpochMillis()` |  |
| latestEpisodeAirDateEpochMillis | O | `Long` | `setLatestEpisodeAirDateEpochMillis(long)` | `getLatestEpisodeAirDateEpochMillis()` |  |
| availability | R | `@ContentAvailability int` | `setAvailability(@ContentAvailability int)` | `getAvailability()` |  |
| episodeCount | R | `Integer` | `setEpisodeCount(int)` | `getEpisodeCount()` |  |
| genres | O | `List<String>` | `addGenre(String); addGenres(List<String>)` | `getGenres()` |  |
| contentRatings | R | `List<String>` | `addContentRating(RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| price | O | `Price` | `setPrice(Price)` | `getPrice()` |  |
| contentRatingsLegacies | R | `List<List<String>>` | `addContentRatingsLegacy(String); addContentRatingsLegacy(List<String>)` | `getContentRatingsLegacy()` |  |

## TvEpisodeEntity

`com.google.android.engage.video.datamodel.TvEpisodeEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| playBackUri | R | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| infoPageUri | O | `Uri` | `setInfoPageUri(Uri)` | `getInfoPageUri()` |  |
| episodeNumber | R | `Integer` | `setEpisodeNumber(int)` | `— (none listed)` |  |
| episodeDisplayNumber | R | `String` | `setEpisodeDisplayNumber(String)` | `getEpisodeDisplayNumber()` |  |
| airDateEpochMillis | R | `Long` | `setAirDateEpochMillis(long)` | `getAirDateEpochMillis()` |  |
| availability | R | `@ContentAvailability int` | `setAvailability(@ContentAvailability int)` | `getAvailability()` |  |
| genres | O | `List<String>` | `addGenre(String); addGenres(List<String>)` | `getGenres()` |  |
| contentRatings | R | `List<String>` | `addContentRating(RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| durationMillis | R | `Long` | `setDurationMillis(long)` | `getDurationMillis()` |  |
| seasonNumber | O | `String` | `setSeasonNumber(String)` | `getSeasonNumber()` |  |
| seasonTitle | O | `String` | `setSeasonTitle(String)` | `getSeasonTitle()` |  |
| downloadedOnDevice | O | `Boolean` | `setDownloadedOnDevice(boolean)` | `isDownloadedOnDevice()` |  |
| price | O | `Price` | `setPrice(Price)` | `getPrice()` |  |
| showTitle | O | `String` | `setShowTitle(String)` | `getShowTitle()` |  |
| isNextEpisodeAvailable | O | `Boolean` | `setIsNextEpisodeAvailable(boolean)` | `getIsNextEpisodeAvailable()` |  |
| platformSpecificPlaybackUris | O | `List<PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| contentRatingsLegacies | R | `List<List<String>>` | `addContentRatingsLegacy(String); addContentRatingsLegacy(List<String>)` | `getContentRatingsLegacy()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## MediaActionFeedEntity

`com.google.android.engage.video.datamodel.MediaActionFeedEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| dataFeedElementId | R | `@NonNull String` | `setDataFeedElementId(@NonNull String)` | `getDataFeedElementId()` |  |
| name | O | `@NonNull String` | `setName(@NonNull String)` | `getName()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| posterImages | O | `List<List<Image>>` | `addPosterImage(@NonNull Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## LiveTvProgramEntity

`com.google.android.engage.video.datamodel.LiveTvProgramEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| channelId | O | `@NonNull String` | `setChannelId(@NonNull String)` | `getChannelId()` |  |
| channelName | O | `@NonNull String` | `setChannelName(@NonNull String)` | `getChannelName()` |  |
| channelLogoImage | O | `@NonNull Image` | `setChannelLogoImage(@NonNull Image)` | `getChannelLogoImage()` |  |
| platformSpecificPlaybackUris | O | `List<@NonNull PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(@NonNull PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| contentRatings | O | `List<@NonNull RatingSystem>` | `addContentRating(@NonNull RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| genres | O | `List<@NonNull String>` | `addGenre(@NonNull String); addGenres(List<String>)` | `getGenres()` |  |
| availabilityTimeWindows | O | `List<@NonNull DisplayTimeWindow>` | `addAvailabilityTimeWindow(@NonNull DisplayTimeWindow); addAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `getAvailabilityTimeWindows()` |  |
| posterImages | O | `List<@NonNull Image>` | `addPosterImage(@NonNull Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| entityId | O | `@NonNull String` | `setEntityId(@NonNull String)` | `getEntityId()` |  |
| name | O | `@NonNull String` | `setName(@NonNull String)` | `getName()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## LiveStreamingVideoEntity

`com.google.android.engage.video.datamodel.LiveStreamingVideoEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| playBackUri | R | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| startTimeEpochMillis | O | `Long` | `setStartTimeEpochMillis(long)` | `getStartTimeEpochMillis()` |  |
| endTimeEpochMillis | O | `Long` | `setEndTimeEpochMillis(long)` | `getEndTimeEpochMillis()` |  |
| broadcaster | R | `String` | `setBroadcaster(String)` | `getBroadcaster()` |  |
| viewCount | O | `String` | `setViewCount(String)` | `getViewCount()` |  |
| broadcasterIcon | O | `Image` | `setBroadcasterIcon(Image)` | `getBroadcasterIcon()` |  |
| platformSpecificPlaybackUris | O | `List<PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| genres | O | `List<@NonNull String>` | `addGenre(@NonNull String); addGenres(List<String>)` | `getGenres()` |  |
| contentRatings | O | `List<@NonNull RatingSystem>` | `addContentRating(@NonNull RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## LiveTvChannelEntity

`com.google.android.engage.video.datamodel.LiveTvChannelEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `@NonNull String` | `setEntityId(@NonNull String)` | `getEntityId()` |  |
| name | O | `@NonNull String` | `setName(@NonNull String)` | `getName()` |  |
| description | O | `@NonNull String` | `setDescription(@NonNull String)` | `getDescription()` |  |
| logoImage | O | `@NonNull Image` | `setLogoImage(@NonNull Image)` | `getLogoImage()` |  |
| contentRatings | O | `List<@NonNull RatingSystem>` | `addContentRating(@NonNull RatingSystem); addContentRatings(List<RatingSystem>)` | `getContentRatings()` |  |
| platformSpecificPlaybackUris | O | `List<@NonNull PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(@NonNull PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| recommendationReason | O | `@NonNull RecommendationReason` | `setRecommendationReason(@NonNull RecommendationReason)` | `getRecommendationReason()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## VideoClipEntity

`com.google.android.engage.video.datamodel.VideoClipEntity`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entityId | O | `String` | `setEntityId(String)` | `getEntityId()` |  |
| posterImages | R | `List<Image>` | `addPosterImage(Image); addPosterImages(List<Image>)` | `getPosterImages()` |  |
| name | R | `String` | `setName(String)` | `getName()` |  |
| lastEngagementTimeMillis | O | `Long` | `setLastEngagementTimeMillis(long)` | `getLastEngagementTimeMillis()` | Required for ContinuationCluster |
| watchNextType | O | `@WatchNextType int` | `setWatchNextType(@WatchNextType int)` | `getWatchNextType()` | Required for ContinuationCluster |
| lastPlayBackPositionTimeMillis | O | `Long` | `setLastPlayBackPositionTimeMillis(long)` | `getLastPlayBackPositionTimeMillis()` | Required for ContinuationCluster |
| availabilityTimeWindows | O | `List<DisplayTimeWindow>` | `addAvailabilityTimeWindow(DisplayTimeWindow)` | `getAvailabilityTimeWindows()` |  |
| allAvailabilityTimeWindows | O | `List<List<DisplayTimeWindow>>` | `addAllAvailabilityTimeWindows(DisplayTimeWindow); addAllAvailabilityTimeWindows(List<DisplayTimeWindow>)` | `— (none listed)` |  |
| playBackUri | R | `Uri` | `setPlayBackUri(Uri)` | `getPlayBackUri()` |  |
| createdTimeEpochMillis | R | `Long` | `setCreatedTimeEpochMillis(long)` | `getCreatedTimeEpochMillis()` |  |
| durationMillis | R | `Long` | `setDurationMillis(long)` | `getDurationMillis()` |  |
| creator | R | `String` | `setCreator(String)` | `getCreator()` |  |
| creatorImage | O | `Image` | `setCreatorImage(Image)` | `getCreatorImage()` |  |
| viewCount | O | `String` | `setViewCount(String)` | `getViewCount()` |  |
| downloadedOnDevice | O | `Boolean` | `setDownloadedOnDevice(boolean)` | `isDownloadedOnDevice()` |  |
| platformSpecificPlaybackUris | O | `List<PlatformSpecificUri>` | `addPlatformSpecificPlaybackUri(PlatformSpecificUri); addPlatformSpecificPlaybackUris(List<PlatformSpecificUri>)` | `getPlatformSpecificPlaybackUris()` |  |
| callToActionText | O | `@NonNull String` | `setCallToActionText(@NonNull String)` | `getCallToActionText()` |  |
| tags | O | `List<@NonNull String>` | `addTag(@NonNull String); addTags(List<String>)` | `getTags()` |  |

## RatingSystem

`com.google.android.engage.video.datamodel.RatingSystem`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| rating | R | `@NonNull String` | `setRating(@NonNull String)` | `getRating()` |  |
| agencyName | R | `@NonNull String` | `setAgencyName(@NonNull String)` | `getAgencyName()` |  |

## PlatformSpecificUri

`com.google.android.engage.common.datamodel.PlatformSpecificUri`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| platformType | R | `@PlatformType int` | `setPlatformType(@PlatformType int)` | `getPlatformType()` |  |
| actionUri | R | `Uri` | `setActionUri(Uri)` | `getActionUri()` |  |

## SubscriptionEntitlement

`com.google.android.engage.common.datamodel.SubscriptionEntitlement`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| entitlementId | R | `String` | `setEntitlementId(String)` | `getEntitlementId()` |  |
| displayName | O | `String` | `setDisplayName(String)` | `getDisplayName()` |  |
| expirationTimeMillis | O | `Long` | `setExpirationTimeMillis(long)` | `getExpirationTimeMillis()` |  |

## BundledSubscription

`com.google.android.engage.common.datamodel.BundledSubscription`

| Field | Req | Type | Setter / adder | Getter | Notes |
|---|---|---|---|---|---|
| bundledSubscriptionProviderPackageName | O | `String` | `setBundledSubscriptionProviderPackageName(String)` | `getBundledSubscriptionProviderPackageName()` |  |
| subscriptionType | O | `@SubscriptionType int` | `setSubscriptionType(@SubscriptionType int)` | `getSubscriptionType()` |  |
| expirationTimeMillis | O | `Long` | `setExpirationTimeMillis(long)` | `getExpirationTimeMillis()` |  |
| entitlements | O | `List<SubscriptionEntitlement>` | `addEntitlement(SubscriptionEntitlement); addEntitlements(List<SubscriptionEntitlement>)` | `getEntitlements()` |  |
