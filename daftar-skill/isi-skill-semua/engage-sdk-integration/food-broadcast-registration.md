# Food broadcast registration (detail)

Full Kotlin and Java dynamic-registration code and the static
`AndroidManifest.xml` receiver declaration for Engage food publish broadcasts.
Open when implementing `AppEngageBroadcastReceiver`. The main guide is
`references/android/guide/playcore/engage/food.md`.

Besides publish calls through a job, a
[`BroadcastReceiver`](https://developer.android.com/reference/android/content/BroadcastReceiver)
is required to receive publish requests. Broadcasts serve app reactivation and
forced data sync: they are infrequent, sent when the Engage Service determines
content might be stale (for example, a week old), so users get fresh content
even if the app has not run for a long time.

Register the receiver **both** ways: dynamically (app live in memory) and
statically in the manifest (app not running; also allows the app to publish).

## Dynamic registration

### Kotlin

```kotlin
class AppEngageBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Dispatch on intent.action:
        // com.google.android.engage.action.PUBLISH_RECOMMENDATION
        //   -> start a publishRecommendationClusters call
        // com.google.android.engage.action.PUBLISH_FEATURED
        //   -> start a publishFeaturedCluster call
        // com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_CART
        //   -> start a publishFoodShoppingCarts call
        // com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_LIST
        //   -> start a publishFoodShoppingLists call
        // com.google.android.engage.action.food.PUBLISH_REORDER_CLUSTER
        //   -> start a publishReorderCluster call
    }
}

fun registerBroadcastReceivers(context: Context) {
    val appContext = context.applicationContext
    val receiver = AppEngageBroadcastReceiver()
    val permission =
        com.google.android.engage.service.BroadcastReceiverPermissions
            .BROADCAST_REQUEST_DATA_PUBLISH_PERMISSION

    appContext.registerReceiver(
        receiver,
        IntentFilter(
            com.google.android.engage.service.Intents.ACTION_PUBLISH_RECOMMENDATION),
        permission, /*scheduler=*/null)
    appContext.registerReceiver(
        receiver,
        IntentFilter(
            com.google.android.engage.service.Intents.ACTION_PUBLISH_FEATURED),
        permission, /*scheduler=*/null)
    appContext.registerReceiver(
        receiver,
        IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_FOOD_SHOPPING_CART),
        permission, /*scheduler=*/null)
    appContext.registerReceiver(
        receiver,
        IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_FOOD_SHOPPING_LIST),
        permission, /*scheduler=*/null)
    appContext.registerReceiver(
        receiver,
        IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_REORDER_CLUSTER),
        permission, /*scheduler=*/null)
}
```

### Java

```java
class AppEngageBroadcastReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        // com.google.android.engage.action.PUBLISH_RECOMMENDATION
        //   -> start a publishRecommendationClusters call
        // com.google.android.engage.action.PUBLISH_FEATURED
        //   -> start a publishFeaturedCluster call
        // com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_CART
        //   -> start a publishFoodShoppingCarts call
        // com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_LIST
        //   -> start a publishFoodShoppingLists call
        // com.google.android.engage.action.food.PUBLISH_REORDER_CLUSTER
        //   -> start a publishReorderCluster call
    }
}

public static void registerBroadcastReceivers(Context context) {
    Context appContext = context.getApplicationContext();
    AppEngageBroadcastReceiver receiver = new AppEngageBroadcastReceiver();
    String permission =
        com.google.android.engage.service.BroadcastReceiverPermissions
            .BROADCAST_REQUEST_DATA_PUBLISH_PERMISSION;

    appContext.registerReceiver(
        receiver,
        new IntentFilter(
            com.google.android.engage.service.Intents.ACTION_PUBLISH_RECOMMENDATION),
        permission, /*scheduler=*/null);
    appContext.registerReceiver(
        receiver,
        new IntentFilter(
            com.google.android.engage.service.Intents.ACTION_PUBLISH_FEATURED),
        permission, /*scheduler=*/null);
    appContext.registerReceiver(
        receiver,
        new IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_FOOD_SHOPPING_CART),
        permission, /*scheduler=*/null);
    appContext.registerReceiver(
        receiver,
        new IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_FOOD_SHOPPING_LIST),
        permission, /*scheduler=*/null);
    appContext.registerReceiver(
        receiver,
        new IntentFilter(
            com.google.android.engage.food.service.Intents
                .ACTION_PUBLISH_REORDER_CLUSTER),
        permission, /*scheduler=*/null);
}
```

## Static registration

Declare the receiver in `AndroidManifest.xml`:

```xml
<application>
   <receiver
      android:name=".AppEngageBroadcastReceiver"
      android:permission="com.google.android.engage.REQUEST_ENGAGE_DATA"
      android:exported="true"
      android:enabled="true">
      <intent-filter>
         <action android:name="com.google.android.engage.action.PUBLISH_RECOMMENDATION" />
      </intent-filter>
      <intent-filter>
         <action android:name="com.google.android.engage.action.PUBLISH_FEATURED" />
      </intent-filter>
      <intent-filter>
         <action android:name="com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_CART" />
      </intent-filter>
      <intent-filter>
         <action android:name="com.google.android.engage.action.food.PUBLISH_FOOD_SHOPPING_LIST" />
      </intent-filter>
      <intent-filter>
         <action android:name="com.google.android.engage.action.food.PUBLISH_REORDER_CLUSTER" />
      </intent-filter>
   </receiver>
</application>
```

The service sends these [intents](https://developer.android.com/reference/android/content/Intent);
on each, start the matching publish call shown in the `onReceive` comments
above.
