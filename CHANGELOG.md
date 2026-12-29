# Changelog

## 7.1.0

The extension is now a bridge between the AppsFlyer Android SDK 7 and Adobe Experience Platform. To upgrade from 6.x, see [Migrate from 6.x to 7.x](README.md#migrate-from-6x-to-7x).

### Breaking changes

- The host app owns the AppsFlyer SDK. Call `init()` and `start()` in your app. The extension connects through the SDK 7 Adapter API.
- `AppsflyerAdobeExtension` keeps only `EXTENSION`. `manual`, `registerConversionListener`, `unregisterConversionListener` and `subscribeForDeepLink` are removed.
- The extension does not read the Launch settings for dev key, debug and Wait for ECID. Set them in code.
- The extension does not set the Adobe ECID as the AppsFlyer customer user ID. To keep this, call `setCustomerUserId(ecid)` before `start()` on each launch.
- Requires AppsFlyer Android SDK 7.1.0 from `https://art.af-sdk.io/android/maven/`.

### Changes

- AppsFlyer to Adobe: first-launch conversion data (when `appsFlyerTrackAttrData` is on) and each deep link result. The deep link output has the same format as 6.x.
- Adobe to AppsFlyer: Analytics and Edge events are sent as in-app events, filtered by `inAppEventSetting`.
- The extension is published to the AppsFlyer Maven repository `https://art.af-sdk.io/android/maven/`, not Maven Central.
