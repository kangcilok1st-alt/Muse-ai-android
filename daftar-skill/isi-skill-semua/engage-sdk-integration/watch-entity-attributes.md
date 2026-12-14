# Watch entity attributes (detail)

Full per-entity attribute tables, image specifications, and a `MovieEntity` builder example for the Engage SDK watch vertical. Open when building or validating `MovieEntity`, `TvShowEntity`, `TvSeasonEntity`, `TvEpisodeEntity`, `LiveStreamingVideoEntity`, or `VideoClipEntity` data. Main guide: `references/android/guide/playcore/engage/watch.md` (shared rules — poster, availability, Watch Next definitions — are stated there once).

## Entities


1. [`MovieEntity`](https://developer.android.com/guide/playcore/engage/watch#movieentity)
2. [`TvShowEntity`](https://developer.android.com/guide/playcore/engage/watch#tvshowentity)
3. [`TvSeasonEntity`](https://developer.android.com/guide/playcore/engage/watch#tvseasonentity)
4. [`TvEpisodeEntity`](https://developer.android.com/guide/playcore/engage/watch#tvepisodeentity)
5. [`LiveStreamingVideoEntity`](https://developer.android.com/guide/playcore/engage/watch#livestreamingvideoentity)
6. [`VideoClipEntity`](https://developer.android.com/guide/playcore/engage/watch#videoclipentity)

## `MovieEntity`

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Playback uri | **Required** for mobile | The deep link to the provider app to start playing the movie. Deep links may carry attribution (see main guide). |
| Platform specific playback URIs | Optional for mobile; required for Google TV | Platform-specific deep links to the provider app to start playing the movie. |
| Info page uri | Optional | The deep link to the provider app to show details about the movie. Deep links may carry attribution (see main guide). |
| Release date | Optional | In epoch milliseconds. |
| Availability | Optional | `AVAILABLE` / `FREE_WITH_SUBSCRIPTION` / `PAID_CONTENT` / `PURCHASED` (definitions in main guide). |
| Offer price | Optional | Free text |
| Duration | **Required** | In milliseconds. |
| Genre | Optional | Free text |
| Content ratings | Optional | Free text, follow the industry standard. ([Example](https://www.spectrum.net/support/tv/tv-and-movie-ratings-descriptions)) |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## `TvShowEntity`

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Info page uri | **Required** | The deep link to the provider app to show the details of the TV show. Deep links may carry attribution (see main guide). |
| Playback uri | Optional | The deep link to the provider app to start playing the TV show. Deep links may carry attribution (see main guide). |
| Platform specific playback URIs | Optional for mobile; required for Google TV | Platform-specific deep links to the provider app to start playing the TV show. |
| First episode air date | Optional | In epoch milliseconds. |
| Latest episode air date | Optional | In epoch milliseconds. |
| Availability | Optional | `AVAILABLE` / `FREE_WITH_SUBSCRIPTION` / `PAID_CONTENT` / `PURCHASED` (definitions in main guide). |
| Offer price | Optional | Free text |
| Season count | Optional | Positive integer |
| Genre | Optional | Free text |
| Content ratings | Optional | Free text, follow the industry standard. ([Example](https://www.spectrum.net/support/tv/tv-and-movie-ratings-descriptions)) |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## `TvSeasonEntity`

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Info page uri | **Required** | The deep link to the provider app to show the details of the TV show season. Deep links may carry attribution (see main guide). |
| Playback uri | Optional | The deep link to the provider app to start playing the TV show season. Deep links may carry attribution (see main guide). |
| Display Season number | Optional **Available in v1.3.1** | String |
| First episode air date | Optional | In epoch milliseconds. |
| Latest episode air date | Optional | In epoch milliseconds. |
| Availability | Optional | `AVAILABLE` / `FREE_WITH_SUBSCRIPTION` / `PAID_CONTENT` / `PURCHASED` (definitions in main guide). |
| Offer price | Optional | Free text |
| Episode count | Optional | Positive integer |
| Genre | Optional | Free text |
| Content ratings | Optional | Free text, follow the industry standard. ([Example](https://www.spectrum.net/support/tv/tv-and-movie-ratings-descriptions)) |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## `TvEpisodeEntity`

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Playback uri | **Required** for mobile | The deep link to the provider app to start playing the episode. Deep links may carry attribution (see main guide). |
| Platform specific playback URIs | Optional for mobile; required for Google TV | Platform-specific deep links to the provider app to start playing the episode. |
| Info page uri | Optional | The deep link to the provider app to show details about the TV show episode. Deep links may carry attribution (see main guide). |
| Show title | Optional for mobile; required for Google TV Continue Watching | Title of the parent TV show of the episode. |
| Season number | Optional for mobile; required for Google TV Continue Watching | String |
| Display Episode number | Optional for mobile; required for Google TV Continue Watching **Available in v1.3.1** | String |
| Air date | Optional | In epoch milliseconds. |
| Availability | Optional | `AVAILABLE` / `FREE_WITH_SUBSCRIPTION` / `PAID_CONTENT` / `PURCHASED` (definitions in main guide). |
| Offer price | Optional | Free text |
| Duration | **Required** | Must be a positive value in milliseconds. |
| Genre | Optional | Free text |
| Content ratings | Optional | Free text, follow the industry standard. ([Example](https://www.spectrum.net/support/tv/tv-and-movie-ratings-descriptions)) |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## `LiveStreamingVideoEntity`

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Playback uri | **Required** for mobile | The deep link to the provider app to start playing the video. Deep links may carry attribution (see main guide). |
| Platform specific playback URIs | Optional for mobile; required for Google TV | Platform-specific deep links to the provider app to start playing the video. |
| Broadcaster | Optional | Free text |
| Start time | Optional | In epoch milliseconds. |
| End time | Optional | In epoch milliseconds. |
| View count | Optional | Free text, must be localized. |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## `VideoClipEntity`

The `VideoClipEntity` object represents a video entity coming from social media,
such as TikTok or YouTube.

| Attribute | Requirement | Notes |
|---|---|---|
| Name | **Required** |   |
| Poster images | **Required** | At least one, with aspect ratio; landscape preferred, both orientations recommended. See Image specifications below. |
| Playback uri | **Required** for mobile | The deep link to the provider app to start playing the video. Deep links may carry attribution (see main guide). |
| Platform specific playback URIs | Optional for mobile; required for Google TV | Platform-specific deep links to the provider app to start playing the video. |
| Created time | Optional | In epoch milliseconds. |
| Duration | **Required** | Must be a positive value in milliseconds. |
| Creator | Optional | Free text |
| Creator image | Optional | Image of the Creator avatar |
| View count | Optional | Free text, must be localized. |
| Call to action text | Optional | Free text to be displayed as a call to action. |
| Tags | Optional | List of tags associated with the entity. |
| Watch next type | Conditionally required | Continuation only: `CONTINUE` / `NEW` / `NEXT` / `WATCHLIST` (definitions in main guide). |
| Last engagement time | Conditionally required | Continuation only. Epoch milliseconds. |
| Last playback position time | Conditionally required | Continuation only, when WatchNextType is `CONTINUE`. Epoch milliseconds. |

## Image specifications

The following table lists the required specifications for image assets:

| Aspect ratio | Supported cluster(s) | Minimum pixels | Recommended pixels |
|---|---|---|---|
| Landscape (16:9, 1.91x1) | Featured, continuation, and recommendation (16:9 preferred) | 640x360 (16:9) / 600x314 (1.91x1) | 1264x712 (16:9) / 1200x628 (1.91x1) |
| Portrait (9:16) | Recommendation (vertical `VideoClipEntity`) | 360x640 | 720x1280 |
| Portrait (4x5, 2x3) | Recommendation and continuation (cropped on phone continuation and recommendation cards) | 480x600 (4x5) / 400x600 (2x3) | 960x1200 (4x5) / 800x1200 (2x3) |
| Square (1x1) | Recommendation | 300x300 | 1200x1200 |

*File formats*

PNG, JPG, static GIF, WebP

*Maximum file size*

5120 KB

*Additional recommendations*

- **Image safe area:** Put your important content in the center 80% of the image.

## Example

### Kotlin

```kotlin
var movie = MovieEntity.Builder()
    .setName("Avengers")
    .addPosterImage(Image.Builder()
                          .setImageUri(Uri.parse("http://www.x.com/image.png"))
                          .setImageHeightInPixel(960)
                          .setImageWidthInPixel(408)
                          .build())
    .setPlayBackUri(Uri.parse("http://tv.com/playback/1"))
    .setReleaseDateEpochMillis(1633032895L)
    .setAvailability(ContentAvailability.AVAILABILITY_AVAILABLE)
    .setDurationMillis(12345678L)
    .addGenre("action")
    .addContentRating("R")
    .setWatchNextType(WatchNextType.TYPE_NEW)
    .setLastEngagementTimeMillis(1664568895L)
    .setCallToActionText("Watch Now")
    .addTag("Action")
    .build()
```

### Java

```java
MovieEntity movie = new MovieEntity.Builder()
                  .setName("Avengers")
                  .addPosterImage(
                      new Image.Builder()
                          .setImageUri(Uri.parse("http://www.x.com/image.png"))
                          .setImageHeightInPixel(960)
                          .setImageWidthInPixel(408)
                          .build())
                  .setPlayBackUri(Uri.parse("http://tv.com/playback/1"))
                  .setReleaseDateEpochMillis(1633032895L)
                  .setAvailability(ContentAvailability.AVAILABILITY_AVAILABLE)
                  .setDurationMillis(12345678L)
                  .addGenre("action")
                  .addContentRating("R")
                  .setWatchNextType(WatchNextType.TYPE_NEW)
                  .setLastEngagementTimeMillis(1664568895L)
                  .setCallToActionText("Watch Now")
                  .addTag("Action")
                  .build();
```
