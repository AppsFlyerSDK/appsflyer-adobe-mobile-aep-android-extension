# Deep linking

![Deep linking flow](https://massets.appsflyer.com/wp-content/uploads/2018/03/21101417/app-installed-Recovered.png "")

There are two types of deep linking:

- Deferred deep linking: the app shows personalized content to a new or returning user directly after the install.
- Direct deep linking: the app shows personalized content to a user who already has the app installed.

For more information, see the [OneLink deep linking guide](https://support.appsflyer.com/hc/en-us/articles/208874366-OneLink-Deep-Linking-Guide#Intro).

## Handle deep links in your app

Your app subscribes to deep links with the AppsFlyer SDK. Call `subscribeForDeepLink` before `init()`. `init()` can start the deferred deep link request, and a listener that you add later can miss the result.

```kotlin
import android.util.Log
import com.appsflyer.AppsFlyerLib
import com.appsflyer.share.deeplink.DeepLinkListener
import com.appsflyer.share.deeplink.DeepLinkResult

val appsFlyer = AppsFlyerLib.getInstance()
appsFlyer.subscribeForDeepLink(DeepLinkListener { result ->
    if (result.status == DeepLinkResult.Status.FOUND) {
        Log.d("AppsFlyerDeepLink", result.deepLink.toString())
    }
})
```

Your deep link listener is optional. The extension receives deep link results without it. For the full setup order, see [Set up the SDK and the extension](BasicIntegration.md).

## Deep link data in Adobe

The extension sends deep link results to Adobe. The attribution flag (`appsFlyerTrackAttrData`) does not control this output.

| Deep link status | Output to Adobe |
| --- | --- |
| `FOUND` | Analytics action `AppsFlyer Engagement Data` and an Edge event, with the deep link data. |
| `NOT_FOUND` | Analytics action `AppsFlyer Engagement Data` with no data. The Edge SDK drops the Edge event because its XDM data is empty. The extension logs the status. |
| `ERROR` | Analytics action `AppsFlyer Engagement Data` with no data. The Edge SDK drops the Edge event because its XDM data is empty. The extension logs the status and the error. |

For the event format, see [Deep link data tracking](AdobeDataTracking.md#deep-link-data-tracking).

> **Change from 6.x:** 6.x sent deep link results to Adobe only if your app called `AppsflyerAdobeExtension.subscribeForDeepLink`. 7.x sends each deep link result to Adobe, also if your app does not subscribe. The output for each status is the same as in 6.x. The SDK counts the registered extension as a deep link subscriber. So on the first launch, the SDK can send the deferred deep link request, also if your app does not subscribe.

## Android deep link setup

### URI scheme

In your app manifest, add this intent filter to the activity that opens the deep link:

```xml
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="your-unique-scheme" />
</intent-filter>
```

### App Links

For App Links, see [Deep linking users with Android App Links](https://support.appsflyer.com/hc/en-us/articles/115005314223-Deep-Linking-Users-with-Android-App-Links#what-are-android-app-links).
