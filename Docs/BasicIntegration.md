# Set up the SDK and the extension

Your app owns all AppsFlyer SDK setup: the dev key, debug log, customer user ID, `init()`, and `start()`. The extension never calls `init`, `start`, `stop`, `setCustomerUserId`, `setCurrencyCode`, `registerConversionListener`, or `subscribeForDeepLink`.

| Task | Owner |
| --- | --- |
| Dev key, debug log, customer user ID | Your app |
| `init()` and `start()` of the AppsFlyer SDK | Your app |
| Your conversion and deep link listeners | Your app |
| Conversion data and deep link results to Adobe | The extension |
| Adobe Analytics and Edge events to AppsFlyer | The extension |

## Prerequisites

- The dependencies from [Installation](Installation.md).
- An `Application` class registered in `AndroidManifest.xml`.

## Register the extension and start the SDK

> **Warning:** Call `init()` before `MobileCore.registerExtensions`. Call `start()` in the completion callback of `MobileCore.registerExtensions`.
>
> - `init()` gives the SDK the app context. The SDK drops the in-app events that the extension reports before `init()`.
> - Adobe registers the extensions asynchronously. The extension connects to the SDK when Adobe creates it, and the SDK does not send earlier conversion data or deep link results to the extension. If `start()` runs before the registration completes, Adobe can miss these results.

```kotlin
import android.app.Application
import com.adobe.marketing.mobile.Analytics
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.Identity
import com.adobe.marketing.mobile.MobileCore
import com.appsflyer.AppsFlyerLib
import com.appsflyer.adobeextension.AppsflyerAdobeExtension
import com.appsflyer.share.AppsFlyerConversionListener
import com.appsflyer.share.deeplink.DeepLinkListener

class MainApplication : Application() {

    // 1. Optional listeners of your app
    private val conversionListener = object : AppsFlyerConversionListener {
        override fun onConversionDataSuccess(data: Map<String, Any>?) {
            // Use the conversion data
        }

        override fun onConversionDataFail(error: String?) {
            // Handle the error
        }
    }
    private val deepLinkListener = DeepLinkListener { result ->
        // Use the deep link result
    }

    override fun onCreate() {
        super.onCreate()

        // 2. AppsFlyer setup. Call init() before Adobe registers the extensions. Do not call start() here.
        val appsFlyer = AppsFlyerLib.getInstance()
        appsFlyer.setDebugLog(BuildConfig.DEBUG)
        appsFlyer.subscribeForDeepLink(deepLinkListener) // optional. Subscribe before init().
        appsFlyer.init("AF_DEV_KEY", conversionListener /* optional, may be null */, this)

        // 3. Adobe setup. Start AppsFlyer after Adobe has registered the extensions.
        MobileCore.setApplication(this)
        MobileCore.configureWithAppID("ADOBE_APP_ID")
        MobileCore.registerExtensions(
            listOf(Analytics.EXTENSION, Identity.EXTENSION, Edge.EXTENSION, AppsflyerAdobeExtension.EXTENSION)
        ) {
            MobileCore.lifecycleStart(null)
            appsFlyer.registerSessionReadyListener { appsFlyer.start() }
        }
    }
}
```

- SDK 7 calls `onSessionReady()` of the `SessionReadyListener` when it is ready to start the session. Call `start()` in `onSessionReady()`, as in the sample. To check the state, call `isSessionReady()`.
- The conversion listener and the deep link listener are optional. The extension receives the results without them.
- Call `subscribeForDeepLink` before `init()`. `init()` can start the deferred deep link request. A listener that you add after `init()` can miss the result.
- Your listeners and the extension both receive each callback.
- The SDK 7 `AppsFlyerConversionListener` has only `onConversionDataSuccess` and `onConversionDataFail`.

## Set the customer user ID

The extension does not set the ECID as the AppsFlyer customer user ID. Your app sets the customer user ID if you need it:

```kotlin
AppsFlyerLib.getInstance().setCustomerUserId("CUSTOMER_USER_ID")
```

- To attach the customer user ID to the install, set it before you call `start()`.
- SDK 7 does not keep the customer user ID between app launches. Set it on each app launch.

The extension still adds the ECID to the Adobe attribution data as `appsflyer.ecid` when the ECID is known.

### Use the ECID as the customer user ID

In 6.x, the extension set the ECID as the customer user ID automatically. This occurred for all apps that registered Adobe Identity, also when `Delay SDK start until ECID is available` (`Wait for ECID` in the old form) was off. In 7.x, your app must do this step. If your reports or audiences use the customer user ID, add this step when you migrate.

Get the ECID in the completion callback of `MobileCore.registerExtensions`, then call `start()`:

```kotlin
import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.AdobeError
import com.adobe.marketing.mobile.Identity

MobileCore.registerExtensions(extensions) {
    Identity.getExperienceCloudId(object : AdobeCallbackWithError<String> {
        override fun call(ecid: String?) {
            if (!ecid.isNullOrEmpty()) {
                AppsFlyerLib.getInstance().setCustomerUserId(ecid)
            }
            startAppsFlyer()
        }

        override fun fail(error: AdobeError?) {
            // No ECID. Start without the customer user ID.
            startAppsFlyer()
        }
    })
}

private fun startAppsFlyer() {
    val appsFlyer = AppsFlyerLib.getInstance()
    appsFlyer.registerSessionReadyListener { appsFlyer.start() }
}
```

- Use `AdobeCallbackWithError`, not a lambda. The `getExperienceCloudId` request has a timeout of 500 ms. After a timeout, Adobe calls only `fail()`, and only for an `AdobeCallbackWithError`. With a lambda, your app gets no call and does not start the SDK.
- `getExperienceCloudId` comes from Adobe Identity (`com.adobe.marketing.mobile.Identity`). Add `Identity.EXTENSION` to the list of extensions that you register.
- The ECID can be empty, for example when the Adobe privacy status is `OPT_OUT`. Do not set an empty customer user ID.

#### Use the ECID from Edge Identity

6.x used the ECID from Adobe Identity (`com.adobe.marketing.mobile.Identity`). The example above uses the same source. If your app registers only Adobe Edge Identity (`com.adobe.marketing.mobile.edge.identity.Identity`), Adobe Identity does not answer, `fail()` runs, and the SDK starts without the customer user ID. In this case, get the ECID from Edge Identity:

```kotlin
import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.AdobeError
import com.adobe.marketing.mobile.edge.identity.Identity as EdgeIdentity

MobileCore.registerExtensions(extensions) {
    EdgeIdentity.getExperienceCloudId(object : AdobeCallbackWithError<String> {
        override fun call(ecid: String?) {
            if (!ecid.isNullOrEmpty()) {
                AppsFlyerLib.getInstance().setCustomerUserId(ecid)
            }
            startAppsFlyer()
        }

        override fun fail(error: AdobeError?) {
            // No ECID. Start without the customer user ID.
            startAppsFlyer()
        }
    })
}
```

- Add `EdgeIdentity.EXTENSION` to the list of extensions that you register.
- Edge Identity has the same timeout of 500 ms and calls `fail()` only for an `AdobeCallbackWithError`.
- If your app registers both extensions, Edge Identity takes the ECID of Adobe Identity on first launch, so both give the same ECID. The values can become different, for example after `MobileCore.resetIdentities()`. Use one source for the customer user ID on all app launches.
- The extension adds `appsflyer.ecid` to the Adobe attribution data only from Adobe Identity. If your app registers only Edge Identity, the attribution data has no `appsflyer.ecid`.

## Launch configuration

The settings of the AppsFlyer extension in Adobe Launch have two tabs. Apps with extension 7.x use the **SDK 7** tab. The **SDK 6** tab is for app versions with extension 6.x.

<img src="../gitresources/LaunchAFSettingsSDK7.png" width="550" >

The extension reads two settings:

| Tab | Launch setting | Key | Use |
| --- | --- | --- | --- |
| SDK 7 | Send attribution data to Adobe Analytics | `appsFlyerTrackAttrData` | Sends conversion data to Adobe. See [Track data with Adobe](AdobeDataTracking.md). |
| SDK 7 | Bind in-app events for | `inAppEventSetting` | Selects the Adobe events that go to AppsFlyer. See [In-app events](InAppEvents.md). |

The SDK 6 tab shows the same two settings. Both tabs save them to the same keys.

> Use the attribution data setting only if your ad networks allow you to share user-level data with third-party tools.

Until a Launch configuration with at least one of these keys arrives, the extension keeps the latest conversion data and up to 100 Adobe events. A configuration that has neither key does not change this state.

If your Launch property still shows the old settings form (1.1.0), all settings are on one page. The same rules apply.

### Fields that 7.x ignores

The extension ignores the other settings of the SDK 6 tab. Your app sets these values with the AppsFlyer SDK API.

> **Important:** Do not clear the values in the SDK 6 tab while any version of your app with extension 6.x is in use. All app versions share one Launch configuration. Extension 6.x reads the dev key from it and does not start the AppsFlyer SDK without it. Clear the values only when no app version with 6.x is in use.

| Launch setting (SDK 6 tab) | Key | Replacement in your app |
| --- | --- | --- |
| AppsFlyer Dev Key | `appsFlyerDevKey` | `AppsFlyerLib.getInstance().init(devKey, listener, context)` |
| Debug Mode | `appsFlyerIsDebug` | `AppsFlyerLib.getInstance().setDebugLog(isDebug)` |
| Delay SDK start until ECID is available | `appsFlyerWaitForECID` | `AppsFlyerLib.getInstance().setCustomerUserId(ecid)` before `start()`. See [Use the ECID as the customer user ID](#use-the-ecid-as-the-customer-user-id). |

The AppsFlyer iOS App ID setting (SDK 6 tab) applies to iOS only. The Android extension does not read it.

## Stopped SDK

If your app has stopped the AppsFlyer SDK with `stop(true, context)`, the SDK does not accept the extension's connection. The extension logs a warning and tries again on the next Adobe configuration or Adobe event. It reports the plugin information once, on the first successful connection. While the SDK is stopped, the extension does not report Adobe events to AppsFlyer.

The SDK does not connect the extension again after `stop(false, context)` and `start()`. After each `stop(...)` call, your app must call `MobileCore.updateConfiguration(emptyMap())`. Without this step, Adobe can miss the conversion data and the deep link results, and the extension can stay disconnected until the app process restarts. For the code and the limits of this workaround, see [Known limitations](../README.md#known-limitations).

To wait for user consent, delay `start()` and do not stop the SDK. See [Send consent for DMA compliance](SendConsentForDMACompliance.md).
