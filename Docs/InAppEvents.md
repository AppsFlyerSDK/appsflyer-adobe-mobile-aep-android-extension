# In-app events

In-app events show what users do in your app. Define the events that you want to measure, for example to measure ROI (return on investment) and LTV (lifetime value). For more information, see the [rich in-app events guide](https://support.appsflyer.com/hc/en-us/articles/115005544169-Rich-in-app-events-guide#introduction).

The extension sends Adobe Analytics actions, Adobe Analytics states, and Adobe Edge events to AppsFlyer as in-app events.

## Select the events

In the Adobe Launch configuration of the AppsFlyer extension, open the **SDK 7** tab and set `Bind in-app events for` (key `inAppEventSetting`):

<img src="../gitresources/LaunchAFSettingsSDK7.png" width="550" >

| Setting | Value | Events sent to AppsFlyer |
| --- | --- | --- |
| Action Events | `actions` | `MobileCore.trackAction()` and Edge events |
| State Events | `states` | `MobileCore.trackState()` and Edge events |
| All Events | `all` | `MobileCore.trackAction()`, `MobileCore.trackState()`, and Edge events |
| None | `none` | None |

- A missing or unknown `inAppEventSetting` value means `none`. A value that is not a string also means `none`.
- A later Launch configuration can change the setting. The extension applies the new value from the next Adobe event. 6.x used only the first configuration until the app restarted.
- The extension does not send its own `AppsFlyer Attribution Data` and `AppsFlyer Engagement Data` events to AppsFlyer. 6.x sent its own Edge events back to AppsFlyer.

If your app stops the AppsFlyer SDK, the extension drops the events. To connect the extension again after `start()`, update the Launch configuration after each `stop(...)` call. See [Known limitations](../README.md#known-limitations).

> **Change from 6.x:** 6.x sent Edge events to AppsFlyer when `inAppEventSetting` was missing or unknown. 7.x sends nothing.

## Analytics events

With `All Events` or `Action Events` selected, this call sends the in-app event `testTrackAction` to AppsFlyer:

```kotlin
import com.adobe.marketing.mobile.MobileCore

val eventMap = mapOf(
    "currency" to "ILS",
    "revenue" to "200",
    "freehand" to "param"
)
MobileCore.trackAction("testTrackAction", eventMap)
```

- The event name is the action name or the state name.
- The event values are the context data.
- If the setting allows neither the action nor the state, the extension does not send the event. 6.x sent it with an empty event name.
- For Analytics events, the extension adds `af_revenue` and `af_currency` and keeps the original `revenue` and `currency` keys.

## Edge events

- The event name is `xdm.eventName`. If `xdm.eventName` is not present, the event name is the Adobe event name.
- The event values are the keys of the `xdm` map and the keys of the `data` map, merged into one map at the top level. If both maps have the same key, the `data` value replaces the `xdm` value.
- The extension removes only `eventName` from the `xdm` map. An `eventName` key in the `data` map stays.
- Nested maps stay as they are. The extension does not flatten them.
- For Edge events, the extension replaces `revenue` with `af_revenue` and `currency` with `af_currency`.
- If the event name is empty, the extension does not send the event.

### Adobe Edge Bridge

Adobe Edge Bridge sends a copy of each `trackAction` and `trackState` call as an Edge event named `Edge Bridge Request`, with the call data in `data.__adobe.analytics`. The extension already gets the original call as an Analytics event. So it does not send Edge events that have `data.__adobe.analytics` to AppsFlyer. Each call goes to AppsFlyer once, under the rules in [Analytics events](#analytics-events).

> **Change from 6.x:** 6.x sent both the Analytics event and the `Edge Bridge Request` copy to AppsFlyer.

## Revenue and currency

| Input value | Result |
| --- | --- |
| `revenue` is a number | `af_revenue` is a plain decimal string with a dot, for example `9.99` becomes `"9.99"` and `1.0E7` becomes `"10000000"` |
| `revenue` is a string | `af_revenue` is the same string |
| `revenue` is NaN, infinite, a map, a list, or a boolean | No `af_revenue`. The `revenue` key stays unchanged. The extension logs a warning. |
| `currency` is a string | `af_currency` is the same string |
| `currency` is not a string | `af_currency` is its string form |

The revenue format does not use the device locale. The format has no exponent and always uses a dot as the decimal separator.

> **Change from 6.x:** 6.x accepted only a string `revenue`. For a numeric `revenue`, 6.x sent no `af_revenue` and no `af_currency`. After the update, AppsFlyer shows revenue for these events.

## Events before the Launch configuration

The extension keeps Adobe events that arrive before the first Launch configuration that has `appsFlyerTrackAttrData` or `inAppEventSetting`:

- The extension keeps at most 100 events. It drops each extra event and logs a warning.
- When the configuration arrives, the extension applies `inAppEventSetting` to each kept event. It sends the allowed events in arrival order.
- With `none`, the extension drops all kept events.

## Event names

An in-app event name must have 45 characters or fewer. The AppsFlyer dashboard does not show events with longer names. These events appear only in raw data, Pull API, and Push API.

To send in-app events directly, use the AppsFlyer SDK. See [In-app events](https://dev.appsflyer.com/hc/docs/in-app-events-android).
