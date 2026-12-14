# Shopping publishing APIs and examples (detail)

Full `AppEngageShoppingClient` API reference: service availability (including
the deprecated pre-1.6.0 form), Kotlin and Java publish examples, sign-in card,
publish-status codes, delete APIs, and error handling. Open when writing or
debugging publishing code. The main guide is
`references/android/guide/playcore/engage/shopping.md`.

## Publishing cluster data

It is recommended to have the content publish job executed in the background
(for example, using [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager))
and scheduled on a regular basis or on an event basis (for example, every time
the user opens the app or when the user just added something to their cart).

`AppEngageShoppingClient` is responsible for publishing shopping clusters.

The client exposes these APIs:

- `isServiceAvailable`
- `publishRecommendationClusters`
- `publishFeaturedCluster`
- `publishShoppingCarts`
- `publishShoppingLists`
- `publishShoppingReorderCluster`
- `publishShoppingOrderTrackingCluster`
- `publishUserAccountManagementRequest`
- `updatePublishStatus`
- `deleteRecommendationsClusters`
- `deleteFeaturedCluster`
- `deleteShoppingCartCluster`
- `deleteShoppingListCluster`
- `deleteReorderCluster`
- `deleteShoppingOrderTrackingCluster`
- `deleteUserManagementCluster`
- `deleteClusters`

**Publish APIs are upserts**: each replaces the existing content of its
cluster in one transaction — existing data from the developer partner is
removed, then the request data is parsed and stored. Don't call delete
and publish subsequently to replace content; publish does that inherently.
Delete APIs remove the named cluster's content and should only be called
when there is no content to publish; contact engage-developers@google.com
before using them. On error, the entire request is rejected and the
existing state is maintained.

### `isServiceAvailable`

This API is used to check if the service is available for integration and
whether the content can be presented on the device.

#### For Engage SDK v1.6.0 and higher (Recommended)

To automate migrating to this form with an AI coding tool, prompt it:
"Use the engage-sdk-integration skill to use Engage SDK 1.6.0 and refactor
isServiceAvailable to pass ServiceAvailabilityRequest for publishing all
cluster types."

You can check the service availability for every cluster type that you intend to
publish. The `isServiceAvailable` API accepts a request object,
`ServiceAvailabilityRequest`, which contains the cluster types for which service
availability needs to be checked. You can find the `ClusterType` enum values
required for `ServiceAvailabilityRequest` from the following table.

| Cluster Type | Cluster Type Constant | Integer Value |
|---|---|---|
| Unknown | `TYPE_UNKNOWN` | 0 |
| Recommendation Cluster | `TYPE_RECOMMENDATION` | 1 |
| Featured Cluster | `TYPE_FEATURED` | 2 |
| Continuation Cluster | `TYPE_CONTINUATION` | 3 |
| Shopping Cart Cluster | `TYPE_SHOPPING_CART` | 4 |
| User Management Cluster | `TYPE_ENGAGEMENT` | 8 |
| Shopping List Cluster | `TYPE_SHOPPING_LIST` | 9 |
| Shopping Reorder Cluster | `TYPE_SHOPPING_REORDER` | 10 |
| Shopping Order Tracking Cluster | `TYPE_SHOPPING_ORDER_TRACKING` | 11 |
| Subscription Cluster | `TYPE_SUBSCRIPTION` | 12 |

#### Kotlin

```kotlin
val request = ServiceAvailabilityRequest.Builder()
    .addIntendedClusterType(ClusterType.TYPE_CONTINUATION)
    .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
    .build()

client.isServiceAvailable(request).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        val availabilityMap = task.result
        if (availabilityMap[ClusterType.TYPE_CONTINUATION] == true) {
            // Proceed with publishing continuation content
        }
        if (availabilityMap[ClusterType.TYPE_RECOMMENDATION] == true) {
            // Proceed with publishing recommendation content
        }
    } else {
        // The IPC call itself fails, proceed with error handling logic here,
        // such as retry.
    }
}
```

#### Java

```java
ServiceAvailabilityRequest request =
    new ServiceAvailabilityRequest.Builder()
        .addIntendedClusterType(ClusterType.TYPE_CONTINUATION)
        .addIntendedClusterType(ClusterType.TYPE_RECOMMENDATION)
        .build();

client.isServiceAvailable(request).addOnCompleteListener(task -> {
    if (task.isSuccessful()) {
        Map<Integer, Boolean> availabilityMap = task.getResult();
        if (Boolean.TRUE.equals(availabilityMap.get(ClusterType.TYPE_CONTINUATION))) {
            // Proceed with publishing continuation content
        }
        if (Boolean.TRUE.equals(availabilityMap.get(ClusterType.TYPE_RECOMMENDATION))) {
            // Proceed with publishing recommendation content
        }
    } else {
        // The IPC call itself fails, proceed with error handling logic here,
        // such as retry.
    }
});
```

#### Conditional Service Availability Feature

Some integrated apps request a special configuration that enables and disables
the Engage service intermittently to reduce serving costs. However, this
intermittent content ingestion strategy negatively affects the user experience:
stale content won't be presented, and some surfaces won't be served.

Starting with v1.6.0, the Engage SDK allows checking availability for specific
cluster types. If your app uses intermittent ingestion:

- **Continuation clusters** (such as Shopping Cart, Shopping List, Reorder, and Shopping Order Tracking) remain enabled by default across all supported devices.
- **Other cluster types** (such as Recommendations) are enabled and disabled intermittently.

If this default configuration isn't suitable for your needs, contact
engage-developers@google.com.

#### For SDK versions prior to v1.6.0 (Deprecated)

#### Kotlin

```kotlin
client.isServiceAvailable.addOnCompleteListener { task ->
    if (task.isSuccessful) {
        // Handle IPC call success
        if(task.result) {
          // Service is available on the device, proceed with content publish
          // calls.
        } else {
          // Service is not available, no further action is needed.
        }
    } else {
      // The IPC call itself fails, proceed with error handling logic here,
      // such as retry.
    }
}
```

#### Java

```java
client.isServiceAvailable().addOnCompleteListener(task -> {
    if (task.isSuccessful()) {
        // Handle success
        if(task.getResult()) {
          // Service is available on the device, proceed with content publish
          // calls.
        } else {
          // Service is not available, no further action is needed.
        }
    } else {
      // The IPC call itself fails, proceed with error handling logic here,
      // such as retry.
    }
});
```

> [!NOTE]
> **Note:** We highly recommend keeping a periodic job running to check if the service becomes available at a later point in time. The availability of the service may change with Android version upgrades, app upgrades, installs, and uninstalls. By ensuring periodic job checks at a certain time interval, data can be published once the service becomes available.

### `publishRecommendationClusters`

This API is used to publish a list of `RecommendationCluster` objects.

A `RecommendationCluster` object can have the following attributes:

| Attribute | Requirement | Description |
|---|---|---|
| List of ShoppingEntity | **Required** | A list of ShoppingEntity objects that make up the recommendations for this Recommendation Cluster. |
| Title | **Required** | The title for the Recommendation Cluster. **Recommended text size: under 25 chars** (Text that is too long may show ellipses) |
| Subtitle | Optional | The subtitle for the Recommendation Cluster. |
| Action Uri | Optional | The deep link to the page in the partner app where users can see the complete list of recommendations. Note: You can use deep links for attribution. [Refer to this FAQ](https://developer.android.com/guide/playcore/engage/faq#deeplinks-attribution) |

#### Kotlin

```kotlin
client.publishRecommendationClusters(
            PublishRecommendationClustersRequest.Builder()
                .addRecommendationCluster(
                    RecommendationCluster.Builder()
                        .addEntity(entity1)
                        .addEntity(entity2)
                        .setTitle("Black Friday Deals")
                        .build())
                .build())
```

#### Java

```java
client.publishRecommendationClusters(
            new PublishRecommendationClustersRequest.Builder()
                .addRecommendationCluster(
                    new RecommendationCluster.Builder()
                        .addEntity(entity1)
                        .addEntity(entity2)
                        .setTitle("Black Friday Deals")
                        .build())
                .build());
```

### `publishFeaturedCluster`

This API is used to publish a `FeaturedCluster` object.

#### Kotlin

```kotlin
client.publishFeaturedCluster(
            PublishFeaturedClusterRequest.Builder()
                .setFeaturedCluster(
                    FeaturedCluster.Builder()
                        ...
                        .build())
                .build())
```

#### Java

```java
client.publishFeaturedCluster(
            new PublishFeaturedClusterRequest.Builder()
                .setFeaturedCluster(
                    new FeaturedCluster.Builder()
                        ...
                        .build())
                .build());
```

### `publishShoppingCarts`

This API publishes a list of `ShoppingCart` objects. Separate carts per
merchant are supported; include the merchant name in each title then.

#### Kotlin

```kotlin
client.publishShoppingCarts(
            PublishShoppingCartClustersRequest.Builder()
                .addShoppingCart(
                    ShoppingCart.Builder()
                        ...
                        .build())
                .build())
```

#### Java

```java
client.publishShoppingCarts(
            new PublishShoppingCartClustersRequest.Builder()
                .addShoppingCart(
                    new ShoppingCart.Builder()
                        ...
                        .build())
                .build())
```

### `publishShoppingLists`

This API is used to publish a list of `ShoppingList` objects.

#### Kotlin

```kotlin
client.publishShoppingLists(
            PublishShoppingListsRequest.Builder()
                .addShoppingList(
                    ShoppingList.Builder()
                        ...
                        .build())
                .build())
```

#### Java

```java
client.publishShoppingLists(
            new PublishShoppingListsRequest.Builder()
                .addShoppingList(
                    new ShoppingList.Builder()
                        ...
                        .build())
                .build());
```

### `publishShoppingReorderCluster`

This API is used to publish a `ShoppingReorderCluster` object.

#### Kotlin

```kotlin
client.publishShoppingReorderCluster(
            PublishShoppingReorderClusterRequest.Builder()
                .setReorderCluster(
                    ShoppingReorderCluster.Builder()
                        ...
                        .build())
                .build())
```

#### Java

```java
client.publishShoppingReorderCluster(
            new PublishShoppingReorderClusterRequest.Builder()
                .setReorderCluster(
                    new ShoppingReorderCluster.Builder()
                        ...
                        .build())
                .build());
```

### `publishShoppingOrderTrackingCluster`

This API is used to publish a `ShoppingOrderTrackingCluster` object.

#### Kotlin

```kotlin
client.publishShoppingOrderTrackingCluster(
            PublishShoppingOrderTrackingClusterRequest.Builder()
                .setShoppingOrderTrackingCluster(
                    ShoppingOrderTrackingCluster.Builder()
                        ...
                        .build())
                .build())
```

#### Java

```java
client.publishShoppingOrderTrackingCluster(
            new PublishShoppingOrderTrackingClusterRequest.Builder()
                .setShoppingOrderTrackingCluster(
                    new ShoppingOrderTrackingCluster.Builder()
                        ...
                        .build())
                .build());
```

### `publishUserAccountManagementRequest`

This API publishes a sign-in card. The sign-in action directs users to the
app's sign-in page so the app can publish content (or provide more
personalized content).

The following metadata is part of the Sign In Card -

| Attribute | Requirement | Description |
|---|---|---|
| Action Uri | Required | Deeplink to Action (i.e. navigates to app sign in page) |
| Image | Optional - If not provided, Title must be provided | Image Shown on the Card 16x9 aspect ratio images with a resolution of 1264x712 |
| Title | Optional - If not provided, Image must be provided | Title on the Card |
| Action Text | Optional | Text Shown on the CTA (i.e. Sign in) |
| Subtitle | Optional | Optional Subtitle on the Card |

#### Kotlin

```kotlin
var SIGN_IN_CARD_ENTITY =
      SignInCardEntity.Builder()
          .addPosterImage(
              Image.Builder()
                  .setImageUri(Uri.parse("http://www.x.com/image.png"))
                  .setImageHeightInPixel(500)
                  .setImageWidthInPixel(500)
                  .build())
          .setActionText("Sign In")
          .setActionUri(Uri.parse("http://xx.com/signin"))
          .build()

client.publishUserAccountManagementRequest(
            PublishUserAccountManagementRequest.Builder()
                .setSignInCardEntity(SIGN_IN_CARD_ENTITY)
                .build());
```

#### Java

```java
SignInCardEntity SIGN_IN_CARD_ENTITY =
      new SignInCardEntity.Builder()
          .addPosterImage(
              new Image.Builder()
                  .setImageUri(Uri.parse("http://www.x.com/image.png"))
                  .setImageHeightInPixel(500)
                  .setImageWidthInPixel(500)
                  .build())
          .setActionText("Sign In")
          .setActionUri(Uri.parse("http://xx.com/signin"))
          .build();

client.publishUserAccountManagementRequest(
            new PublishUserAccountManagementRequest.Builder()
                .setSignInCardEntity(SIGN_IN_CARD_ENTITY)
                .build());
```

### `updatePublishStatus`

If for any internal business reason, none of the clusters is published,
we **strongly recommend** updating the publish status using the
**updatePublishStatus** API.
This is important because :

- Providing the status in all scenarios, even when the content is published (STATUS == PUBLISHED), is critical to populate dashboards that use this explicit status to convey the health and other metrics of your integration.
- If no content is published but the integration status isn't broken (STATUS == NOT_PUBLISHED), Google can avoid triggering alerts in the app health dashboards. It confirms that content is not published due to an **expected** situation from the provider's standpoint.
- It helps developers provide insights into when the data is published versus not.
- Google may use the status codes to nudge the user to do certain actions in the app so they can see the app content or overcome it.

The list of eligible publish status codes are :

    // Content is published
    AppEngagePublishStatusCode.PUBLISHED,

    // Content is not published as user is not signed in
    AppEngagePublishStatusCode.NOT_PUBLISHED_REQUIRES_SIGN_IN,

    // Content is not published as user is not subscribed
    AppEngagePublishStatusCode.NOT_PUBLISHED_REQUIRES_SUBSCRIPTION,

    // Content is not published as user location is ineligible
    AppEngagePublishStatusCode.NOT_PUBLISHED_INELIGIBLE_LOCATION,

    // Content is not published as there is no eligible content
    AppEngagePublishStatusCode.NOT_PUBLISHED_NO_ELIGIBLE_CONTENT,

    // Content is not published as the feature is disabled by the client
    // Available in v1.3.1
    AppEngagePublishStatusCode.NOT_PUBLISHED_FEATURE_DISABLED_BY_CLIENT,

    // Content is not published as the feature due to a client error
    // Available in v1.3.1
    AppEngagePublishStatusCode.NOT_PUBLISHED_CLIENT_ERROR,

    // Content is not published as the feature due to a service error
    // Available in v1.3.1
    AppEngagePublishStatusCode.NOT_PUBLISHED_SERVICE_ERROR,

    // Content is not published due to some other reason
    // Reach out to engage-developers@ before using this enum.
    AppEngagePublishStatusCode.NOT_PUBLISHED_OTHER

If the content is not published due to a user not logged in,
Google would recommend publishing the Sign In Card.
If for any reason providers are not able to publish the Sign In Card
then we recommend calling the **updatePublishStatus** API
with the status code **NOT_PUBLISHED_REQUIRES_SIGN_IN**

#### Kotlin

```kotlin
client.updatePublishStatus(
   PublishStatusRequest.Builder()
     .setStatusCode(AppEngagePublishStatusCode.NOT_PUBLISHED_REQUIRES_SIGN_IN)
     .build())
```

#### Java

```java
client.updatePublishStatus(
    new PublishStatusRequest.Builder()
        .setStatusCode(AppEngagePublishStatusCode.NOT_PUBLISHED_REQUIRES_SIGN_IN)
        .build());
```

### `deleteRecommendationsClusters`

This API is used to delete the content of Recommendation Clusters.

#### Kotlin

```kotlin
client.deleteRecommendationsClusters()
```

#### Java

```java
client.deleteRecommendationsClusters();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteFeaturedCluster`

This API is used to delete the content of Featured Cluster.

#### Kotlin

```kotlin
client.deleteFeaturedCluster()
```

#### Java

```java
client.deleteFeaturedCluster();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteShoppingCartCluster`

This API is used to delete the content of Shopping Cart Cluster.

#### Kotlin

```kotlin
client.deleteShoppingCartCluster()
```

#### Java

```java
client.deleteShoppingCartCluster();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteShoppingListCluster`

This API is used to delete the content of Shopping List Cluster.

#### Kotlin

```kotlin
client.deleteShoppingListCluster()
```

#### Java

```java
client.deleteShoppingListCluster();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteReorderCluster`

This API is used to delete the content of Shopping Reorder Cluster.

#### Kotlin

```kotlin
client.deleteReorderCluster()
```

#### Java

```java
client.deleteReorderCluster();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteShoppingOrderTrackingCluster`

This API is used to delete the content of Shopping Order Tracking Cluster.

#### Kotlin

```kotlin
client.deleteShoppingOrderTrackingCluster()
```

#### Java

```java
client.deleteShoppingOrderTrackingCluster();
```

> [!NOTE]
> **Note:** This API is available in versions 1.4.0 and higher.

### `deleteUserManagementCluster`

This API is used to delete the content of UserAccountManagement Cluster.

#### Kotlin

```kotlin
client.deleteUserManagementCluster()
```

#### Java

```java
client.deleteUserManagementCluster();
```

> [!NOTE]
> **Note:** This API is available from version 1.1.0 onwards.

### `deleteClusters`

This API is used to delete the content of given cluster types; clients can
pass one or many cluster types.

#### Kotlin

```kotlin
client.deleteClusters(
    DeleteClustersRequest.Builder()
      .addClusterType(ClusterType.TYPE_FEATURED)
      .addClusterType(ClusterType.TYPE_RECOMMENDATION)
      ...
      .build())
```

#### Java

```java
client.deleteClusters(
            new DeleteClustersRequest.Builder()
                .addClusterType(ClusterType.TYPE_FEATURED)
                .addClusterType(ClusterType.TYPE_RECOMMENDATION)
                ...
                .build());
```

### Error handling

It is highly recommended to listen to the task result from the publish APIs so a
follow-up action can be taken to recover and resubmit.

#### Kotlin

```kotlin
client.publishRecommendationClusters(
        PublishRecommendationClustersRequest.Builder()
          .addRecommendationCluster(..)
          .build())
      .addOnCompleteListener { task ->
        if (task.isSuccessful) {
          // do something
        } else {
          val exception = task.exception
          if (exception is AppEngageException) {
            @AppEngageErrorCode val errorCode = exception.errorCode
            if (errorCode == AppEngageErrorCode.SERVICE_NOT_FOUND) {
              // do something
            }
          }
        }
      }
```

#### Java

```java
client.publishRecommendationClusters(
              new PublishRecommendationClustersRequest.Builder()
                  .addRecommendationCluster(...)
                  .build())
          .addOnCompleteListener(
              task -> {
                if (task.isSuccessful()) {
                  // do something
                } else {
                  Exception exception = task.getException();
                  if (exception instanceof AppEngageException) {
                    @AppEngageErrorCode
                    int errorCode = ((AppEngageException) exception).getErrorCode();
                    if (errorCode == AppEngageErrorCode.SERVICE_NOT_FOUND) {
                      // do something
                    }
                  }
                }
              });
```

The error is returned as an `AppEngageException` with the cause included as an
error code.

| Error code | Error name | Note |
|---|---|---|
| `1` | `SERVICE_NOT_FOUND` | The service is not available on the given device. |
| `2` | `SERVICE_NOT_AVAILABLE` | The service is available on the given device, but it is not available at the time of the call (for example, it is explicitly disabled). |
| `3` | `SERVICE_CALL_EXECUTION_FAILURE` | The task execution failed due to threading issues. In this case, it can be retried. |
| `4` | `SERVICE_CALL_PERMISSION_DENIED` | The caller is not allowed to make the service call. |
| `5` | `SERVICE_CALL_INVALID_ARGUMENT` | The request contains invalid data (for example, more than the allowed number of clusters). |
| `6` | `SERVICE_CALL_INTERNAL` | There is an error on the service side. |
| `7` | `SERVICE_CALL_RESOURCE_EXHAUSTED` | The service call is made too frequently. |
