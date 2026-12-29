<img src="gitresources/AF_Logo_primary_logo.png"  width="400" >

# AppsFlyer Adobe Mobile Android AEP

🛠 For support, send your issue to support@appsflyer.com.

> *In the issue, include your AppsFlyer account email, your app ID, the steps to reproduce, logs, code snippets, and other relevant information.*

## This plugin extends Adobe AEP (version 3.x and above).<br> For Adobe ACP (version 1.x), use [this](https://github.com/AppsFlyerSDK/appsflyer-adobe-mobile-android-extension) repo.

## Versions

- Extension: **7.1.0**
- AppsFlyer Android SDK: **7.1.0**

The extension version follows the AppsFlyer SDK version. A release that changes only the extension adds a digit, for example `6.17.51`.

This repository has the documentation and the sample app for 7.x. The extension is published to the AppsFlyer Maven repository `https://art.af-sdk.io/android/maven/`, not to Maven Central. See [Installation](/Docs/Installation.md).

### Extension 6.x for AppsFlyer SDK 6

If your app uses the AppsFlyer SDK 6, use extension 6.17.51. Its code and documentation are under the tag [v6.17.51](https://github.com/AppsFlyerSDK/appsflyer-adobe-mobile-aep-android-extension/tree/v6.17.51).

## What the extension does

The extension is a bridge between Adobe and AppsFlyer. Your app owns all AppsFlyer SDK setup: the dev key, debug log, customer user ID, `init()`, and `start()`.

- AppsFlyer conversion data goes to Adobe. See [Track data with Adobe](/Docs/AdobeDataTracking.md).
- AppsFlyer deep link results go to Adobe. See [Deep linking](/Docs/DeepLink.md).
- Adobe Analytics and Edge events go to AppsFlyer as in-app events. See [In-app events](/Docs/InAppEvents.md).

## Guides

- [Add the extension to your project](/Docs/Installation.md)
- [Set up the SDK and the extension](/Docs/BasicIntegration.md)
- [In-app events](/Docs/InAppEvents.md)
- [Deep linking](/Docs/DeepLink.md)
- [Public API](/Docs/AdvancedAPI.md)
- [Testing the integration](/Docs/Testing.md)
- [Track data with Adobe](/Docs/AdobeDataTracking.md)
- [Send consent for DMA compliance](/Docs/SendConsentForDMACompliance.md)
- [Sample app](app)

## Migrate from 6.x to 7.x

7.x is a breaking release. The extension no longer initializes, starts, or configures the AppsFlyer SDK. Your app does these tasks.

### Migration steps

1. Add the AppsFlyer Maven repository and the SDK BOM. Change the extension artifact to `appsflyer-adobe-aep-sdk-extension:7.1.0`. See [Installation](/Docs/Installation.md).
2. Move the AppsFlyer setup into your `Application` class: `setDebugLog`, `init` with your dev key, `setCustomerUserId` (if you use it), and your listeners. Do this setup before you call `MobileCore.registerExtensions`. Do not call `start()` yet. See [Set up the SDK and the extension](/Docs/BasicIntegration.md).
3. Register the Adobe extensions, including `AppsflyerAdobeExtension.EXTENSION`. In the completion callback of `MobileCore.registerExtensions`, call `registerSessionReadyListener { appsFlyer.start() }`. SDK 7 calls `onSessionReady()` when it is ready to start the session.
4. Set the customer user ID yourself if you need it. In 6.x, the extension set the ECID as the customer user ID for all apps that registered Adobe Identity. 7.x does not do this. To keep the ECID as the customer user ID, get it with `Identity.getExperienceCloudId` and call `setCustomerUserId` before `start()`, on each app launch. See [Use the ECID as the customer user ID](/Docs/BasicIntegration.md#use-the-ecid-as-the-customer-user-id).
5. Remove the calls to the removed extension API and to the removed SDK API. Use the replacements in the tables below.
6. Change the AppsFlyer imports to the `com.appsflyer.share.*` packages. See the table below.
7. Remove `onAppOpenAttribution` and `onAttributionFailure` from your conversion listener. The SDK 7 `AppsFlyerConversionListener` does not have them.
8. In the Adobe Launch configuration, use the SDK 7 tab. Keep the values of AppsFlyer Dev Key, Debug Mode, and Delay SDK start until ECID is available in the SDK 6 tab. 7.x ignores them, but app versions with extension 6.x read the dev key from there and do not start the AppsFlyer SDK without it. Clear these values only when no app version with 6.x is in use. See [Fields that 7.x ignores](/Docs/BasicIntegration.md#fields-that-7x-ignores).
9. Read the behavior changes below. Update your Adobe reports if they use an affected output.
10. If your app sends a numeric `revenue` in `trackAction`, `trackState`, or Edge events, check your AppsFlyer revenue reports after the update. 6.x sent no `af_revenue` and no `af_currency` for these events. 7.x sends both, so AppsFlyer starts to show this revenue. See [Revenue and currency](/Docs/InAppEvents.md#revenue-and-currency).

### Removed API

`AppsflyerAdobeExtension` keeps only `EXTENSION`.

| Removed in 7.x | Replacement |
| --- | --- |
| `AppsflyerAdobeExtension.manual` | None. Your app always calls `AppsFlyerLib.getInstance().start()`. |
| `AppsflyerAdobeExtension.registerConversionListener(listener)` | Pass the listener to `AppsFlyerLib.getInstance().init(devKey, listener, context)`. |
| `AppsflyerAdobeExtension.unregisterConversionListener()` | None. Your app owns its listener. |
| `AppsflyerAdobeExtension.subscribeForDeepLink(listener)` | `AppsFlyerLib.getInstance().subscribeForDeepLink(listener)` |

### SDK API changes

SDK 7 removes the `start` methods that take a `Context`.

| 6.x | 7.x |
| --- | --- |
| `AppsFlyerLib.getInstance().start(context)` | `AppsFlyerLib.getInstance().start()` |
| `AppsFlyerLib.getInstance().start(context, devKey, listener)` | `AppsFlyerLib.getInstance().init(devKey, conversionListener, context)`, then `AppsFlyerLib.getInstance().start(listener)` |

### Import changes

| 6.x | 7.x |
| --- | --- |
| `com.appsflyer.AppsFlyerConversionListener` | `com.appsflyer.share.AppsFlyerConversionListener` |
| `com.appsflyer.deeplink.DeepLink` | `com.appsflyer.share.deeplink.DeepLink` |
| `com.appsflyer.deeplink.DeepLinkResult` | `com.appsflyer.share.deeplink.DeepLinkResult` |
| `com.appsflyer.deeplink.DeepLinkListener` | `com.appsflyer.share.deeplink.DeepLinkListener` |
| `com.appsflyer.attribution.AppsFlyerRequestListener` | `com.appsflyer.share.attribution.AppsFlyerRequestListener` |
| `com.appsflyer.AFInAppEventParameterName` | `com.appsflyer.share.AFInAppEventParameterName` |
| `com.appsflyer.AFInAppEventType` | `com.appsflyer.share.AFInAppEventType` |
| `com.appsflyer.AppsFlyerConsent` | `com.appsflyer.share.AppsFlyerConsent` |
| `com.appsflyer.internal.platform_extension.PluginInfo` | `com.appsflyer.share.platform_extension.PluginInfo` |
| `com.appsflyer.internal.platform_extension.Plugin` | `com.appsflyer.share.platform_extension.Plugin` |

### Behavior changes

| Area | 6.x | 7.x |
| --- | --- | --- |
| SDK setup | The extension called `init` and `start` with the Launch dev key. | Your app calls `init` and `start`. |
| Customer user ID | The extension set the ECID as the customer user ID. The SDK kept it between app launches. | The extension does not set it. Your app sets it before `start()`, on each app launch. Without this step, events have no customer user ID. |
| Your listeners | The extension used the conversion and deep link listener slots. | Your listeners and the extension both receive the callbacks. |
| Deep link results to Adobe | The extension subscribed to deep links only if your app called `AppsflyerAdobeExtension.subscribeForDeepLink`. Without this call, Adobe received no deep link data. | The extension always receives deep link results. Adobe receives `AppsFlyer Engagement Data` for each result, also if your app does not subscribe. For `NOT_FOUND` and `ERROR`, the Analytics action has no data and the Edge SDK drops the Edge event (empty XDM), as in 6.x. The SDK counts the registered extension as a deep link subscriber, so it can send the deferred deep link request on the first launch, also if your app does not subscribe. |
| `onAppOpenAttribution` engagement | Adobe received `AppsFlyer Engagement Data`. | Removed. Engagement data comes from deep link results only. |
| Missing or unknown `inAppEventSetting` | Edge events went to AppsFlyer. | No events go to AppsFlyer (`none`). |
| Later Launch configuration | Ignored. The extension used only the first configuration until the app restarted. | Applied. The extension uses the latest `appsFlyerTrackAttrData` and `inAppEventSetting`. |
| Numeric `revenue` in Adobe events | No `af_revenue` and no `af_currency`. In an Edge event, only the map that had the numeric `revenue` lost them. | `af_revenue` is a plain decimal string, and `af_currency` is set. AppsFlyer shows this revenue. |
| Analytics event with no allowed name (for example `trackState` with `actions`) | Sent to AppsFlyer with an empty event name. | Not sent. |
| The extension's own Edge events (`AppsFlyer Attribution Data`, `AppsFlyer Engagement Data`) | Sent back to AppsFlyer as in-app events. | Not sent. |
| Adobe Edge Bridge registered | Each `trackAction` and `trackState` went to AppsFlyer twice: once with its name and once as `Edge Bridge Request`. | Each call goes to AppsFlyer once, with its name. The extension does not send the `Edge Bridge Request` copy. |
| Stopped SDK | Not handled. | The extension drops Adobe events while the SDK is stopped. Your app must tell the extension about each stop and start. See [Known limitations](#known-limitations). |

For the attribution flag, see [Attribution flag: 6.x and 7.x](/Docs/AdobeDataTracking.md#attribution-flag-6x-and-7x).

## Known limitations

### The extension does not connect again after the SDK starts

When your app stops the AppsFlyer SDK with `stop(true, context)`, the SDK disconnects the extension. When your app starts the SDK again with `stop(false, context)` and `start()`, the SDK does not connect the extension again.

This applies when:

- Your app stops the SDK before the first `start()`, for example until the user gives consent.
- Your app stops the SDK and starts it again while the app runs.

The extension connects again only when it handles an Adobe event or a Launch configuration update after the SDK starts. If your app stops the SDK while the extension is connected, the extension must also handle an event or an update while the SDK is stopped. Otherwise, it stays disconnected until the app process restarts.

Until the extension connects again:

- Adobe does not get the conversion data and the deep link results. On the first launch, Adobe does not get `AppsFlyer Attribution Data`.
- Adobe events do not go to AppsFlyer as in-app events.

Your app's own listeners still get the conversion data and the deep link results.

**Workaround:** After each `stop(...)` call, update the Launch configuration with an empty map. The update tells the extension about the change. Call `start()` last.

```kotlin
// Stop the SDK.
AppsFlyerLib.getInstance().stop(true, context)
MobileCore.updateConfiguration(emptyMap())

// Later, start the SDK again.
AppsFlyerLib.getInstance().stop(false, context)
MobileCore.updateConfiguration(emptyMap())
AppsFlyerLib.getInstance().start()
```

An empty map does not change the configuration values.

- **Do not stop and start the SDK back to back.** Adobe handles the update asynchronously. If your app calls `stop(false, context)` before the extension handles the first update, the extension does not find the stop and stays disconnected. Wait at least one second between the two steps.
- **For the first start, use the session listener.** If your app has not registered a `SessionReadyListener`, the SDK ignores `start()`. Replace the last line with `AppsFlyerLib.getInstance().registerSessionReadyListener { AppsFlyerLib.getInstance().start() }`.
- **The workaround does not cover deferred deep links before the first start.** The SDK can request the deferred deep link after `init()`, also while it is stopped. Your app gets the result, but Adobe does not.

**To wait for user consent, delay `start()` and do not call `stop(true, context)`.** The extension then connects when Adobe registers it, and the workaround is not necessary. See [Send consent for DMA compliance](/Docs/SendConsentForDMACompliance.md).
