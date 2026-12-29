# Send consent for DMA compliance

For a general introduction to DMA consent data, see [Send consent for DMA compliance](https://dev.appsflyer.com/hc/docs/android-send-consent-for-dma-compliance).

The SDK offers two ways to collect consent data:

- **Through a Consent Management Platform (CMP)**: If the app uses a CMP that complies with the [Transparency and Consent Framework (TCF) v2.2 protocol](https://iabeurope.eu/tcf-supporting-resources/), the SDK gets the consent data automatically.
- **Through a dedicated SDK API**: Your app passes the consent data that Google requires directly to the SDK.

In 7.x, your app always starts the AppsFlyer SDK. Call `init()` before `MobileCore.registerExtensions`. Start the SDK only when two conditions are true:

- The consent data is available. The SDK then sends the consent data with the first request.
- The completion callback of `MobileCore.registerExtensions` has run.

Do not call `stop(true, context)` to wait for the consent. The SDK then disconnects the extension, and Adobe can miss the first-launch attribution data. See [Known limitations](../README.md#known-limitations).

The `Application` class in the sample below tracks the two conditions. See [Set up the SDK and the extension](BasicIntegration.md).

## Use a CMP to collect consent data

A CMP that is compatible with TCF v2.2 collects DMA consent data and stores it in `SharedPreferences`. To let the SDK read this data and add it to every event, do these steps:

1. In the `Application` class, call `AppsFlyerLib.getInstance().enableTCFDataCollection(true)`.
2. Call `AppsFlyerLib.getInstance().init(...)`. Do not call `start()` yet.
3. Set up Adobe and register the Adobe extensions, including `AppsflyerAdobeExtension.EXTENSION`. In the completion callback of `MobileCore.registerExtensions`, record that Adobe is ready.
4. In the `Activity` class, use the CMP to decide if the current session needs the consent dialog.
5. If the session needs the dialog, use the CMP to show it and get the user consent decision. Otherwise, go to step 7.
6. Get confirmation from the CMP that the user made a decision and that the data is in `SharedPreferences`.
7. Tell the `Application` class that the consent decision is ready. When Adobe is also ready, the `Application` class calls `registerSessionReadyListener` and calls `start()` in `onSessionReady()`.

### Application class

```kotlin
class MainApplication : Application() {
    private val lock = Any()
    private var adobeReady = false
    private var consentReady = false
    private var startRequested = false

    override fun onCreate() {
        super.onCreate()
        val appsFlyer = AppsFlyerLib.getInstance()
        appsFlyer.enableTCFDataCollection(true)
        appsFlyer.init("AF_DEV_KEY", null, this)

        MobileCore.setApplication(this)
        MobileCore.configureWithAppID("ADOBE_APP_ID")
        MobileCore.registerExtensions(
            listOf(Analytics.EXTENSION, Identity.EXTENSION, AppsflyerAdobeExtension.EXTENSION)
        ) {
            MobileCore.lifecycleStart(null)
            synchronized(lock) { adobeReady = true }
            startAppsFlyerIfReady()
        }
    }

    // The Activity calls this function when the consent decision is ready.
    fun onConsentReady() {
        synchronized(lock) { consentReady = true }
        startAppsFlyerIfReady()
    }

    private fun startAppsFlyerIfReady() {
        val start = synchronized(lock) {
            val ready = adobeReady && consentReady && !startRequested
            if (ready) startRequested = true
            ready
        }
        if (!start) return
        val appsFlyer = AppsFlyerLib.getInstance()
        appsFlyer.registerSessionReadyListener { appsFlyer.start() }
    }
}
```

### Activity class

```kotlin
// Call this after the CMP has the consent decision (step 7).
(application as MainApplication).onConsentReady()
```

## Collect consent data manually

If your app does not use a CMP that is compatible with TCF v2.2, use the SDK API below to give the consent data to the SDK.

1. In the `Application` class, call `AppsFlyerLib.getInstance().init(...)`, then set up Adobe and register the Adobe extensions. Do not call `start()` yet. Use the `Application` class from the CMP sample above without `enableTCFDataCollection(true)`.
2. In the `Activity` class, find out if GDPR applies to the user.

If GDPR applies to the user:

1. Find out if the consent data for this session is already stored.
2. If no consent data is stored, show the consent dialog and get the user consent decision.
3. Create an `AppsFlyerConsent` object with the constructor. Set `isUserSubjectToGDPR = true` and the consent values:
   - `hasConsentForDataUsage`: the user consents to the use of their data for advertising.
   - `hasConsentForAdsPersonalization`: the user consents to the use of their data for personalized advertising.
   - `hasConsentForAdStorage` (optional): the user consents to the storage of their advertising data.

   ```kotlin
   val consent = AppsFlyerConsent(
       isUserSubjectToGDPR = true,
       hasConsentForDataUsage = hasConsentForDataUsage,
       hasConsentForAdsPersonalization = hasConsentForAdsPersonalization,
       hasConsentForAdStorage = hasConsentForAdStorage
   )
   ```
4. Call `AppsFlyerLib.getInstance().setConsentData(consent)`.
5. Call `(application as MainApplication).onConsentReady()`. The `Application` class starts the SDK when Adobe is also ready.

If GDPR does not apply to the user:

1. Create an `AppsFlyerConsent` object with `AppsFlyerConsent(isUserSubjectToGDPR = false)`.
2. Call `AppsFlyerLib.getInstance().setConsentData(consent)`.
3. Call `(application as MainApplication).onConsentReady()`. The `Application` class starts the SDK when Adobe is also ready.

In SDK 7, `AppsFlyerConsent` is in the package `com.appsflyer.share`. Do not use `AppsFlyerConsent.forGDPRUser` and `AppsFlyerConsent.forNonGDPRUser`. They are deprecated since SDK 6.16.1.
