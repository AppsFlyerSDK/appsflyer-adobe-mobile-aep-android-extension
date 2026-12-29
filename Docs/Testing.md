# Testing

- [Marketer testing](https://support.appsflyer.com/hc/en-us/articles/360001559405-Test-mobile-SDK-integration-with-the-app#introduction)
- [Developer testing](https://dev.appsflyer.com/hc/docs/testing-android)

To see the SDK logs in Logcat, call `AppsFlyerLib.getInstance().setDebugLog(true)` in your app before `init()`. The extension no longer reads the Launch setting `Debug Mode`.

## Sample app test panel

The sample app (`app` module) has a test panel below the three sample buttons. Use it to check the extension on a device without changes in Adobe Launch.

| Control | What it does | What to check in Logcat |
|---|---|---|
| Launch extras `appsFlyerTrackAttrData`, `inAppEventSetting`, `experienceCloud.org` | Calls `MobileCore.updateConfiguration` with these values when the app opens | Attribution and in-app events follow the override |
| Launch extra `burst` (`--ez burst true`) | Tracks 101 Analytics actions when the app opens | With the app offline: 100 events reported, one warning |
| **Reset configuration override** | Calls `MobileCore.clearUpdatedConfiguration` | The Launch values apply again |
| Event name, revenue, currency fields | Values for the three custom buttons. An empty field is not sent | `reportEvent` with `af_revenue` and `af_currency` |
| **Edge: send revenue as a number** | Sends revenue to Edge as an Int or a Double, for example `10`, `9.99`, `1.0E7`, `NaN` | `af_revenue` as a plain decimal string, or a warning for `NaN` |
| **Track 101 actions** | Tracks 101 Analytics actions | 101 `reportEvent` calls when the configuration is known |
| **Stop / Start AppsFlyer SDK** | Calls `stop(true)`, then `stop(false)` and `start()` | Events while stopped are not reported. If an Adobe event was tracked while the SDK was stopped, the next Adobe event after start registers the extension again (`Adapter listener registered`) and is reported. Without an Adobe event while stopped, the extension stays disconnected (`reporter is inactive`). See [Known limitations](../README.md#known-limitations) |
| **Edge consent: collect = yes / no** | Calls `Consent.update` | Edge requests leave the device only with `yes`. The Launch property needs a datastream (`edge.configId`) |

The app applies launch extras only in a debuggable build and only for a launch that is not a deep link (`android.intent.action.VIEW`). Start the app offline (airplane mode) on a fresh install when you use launch extras. Otherwise Adobe can publish the downloaded Launch configuration before the override, and the extension acts on it first. Turn the network on after the app opens.

Adobe keeps a configuration override across launches. Clear it with **Reset configuration override**, or clear the app data.

Example: a first launch with attribution disabled and in-app events off.

```bash
adb shell pm clear com.appsflyer.adobeextensiontestapp
adb shell cmd connectivity airplane-mode enable
adb shell am start -n com.appsflyer.adobeextensiontestapp/com.appsflyer.adobeextension.MainActivity --ez appsFlyerTrackAttrData false --es inAppEventSetting none
adb shell cmd connectivity airplane-mode disable
```

Pass the flag as a String (`--es appsFlyerTrackAttrData true`) to check that only a Boolean enables it: attribution does not go to Adobe. Pass `--es experienceCloud.org "''"` to check that attribution goes without the ECID after 5 seconds.
