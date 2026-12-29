# Track data with Adobe

This page describes the AppsFlyer data that the extension sends to Adobe: conversion data (attribution) and deep link data (engagement).

- [Attribution flag](#attribution-flag)
- [Attribution flag: 6.x and 7.x](#attribution-flag-6x-and-7x)
- [Data elements](#data-elements)
- [Attribution data tracking](#attribution-data-tracking)
- [Deep link data tracking](#deep-link-data-tracking)
- [ECID](#ecid)

## Attribution flag

The Launch setting `Send attribution data to Adobe Analytics` (key `appsFlyerTrackAttrData`, SDK 7 tab) controls the conversion data output to Adobe. Your app's own conversion listener receives the conversion data in all cases.

- The extension sends conversion data to Adobe only when the flag is enabled.
- The extension sends conversion data only on the first launch (`is_first_launch` is `true`).
- Conversion data can arrive before the Launch configuration. In that case, the extension keeps the latest conversion data. When the configuration arrives, the extension sends it if the flag is enabled. Otherwise, the extension drops it.
- A conversion failure goes only to the log. Adobe receives nothing. A failure that arrives before the Launch configuration also discards the kept conversion data.
- A later Launch configuration can change the flag. The extension uses the latest value.
- A Launch configuration without `appsFlyerTrackAttrData` and without `inAppEventSetting` is not the AppsFlyer configuration. The extension keeps waiting for one that has at least one of these keys.

## Attribution flag: 6.x and 7.x

| Behavior | 6.x | 7.x |
| --- | --- | --- |
| Gate for conversion data to Adobe | `appsFlyerTrackAttrData` is true | Same |
| Launches that send conversion data | First launch only (`is_first_launch` = `true`) | Same |
| Missing `appsFlyerTrackAttrData` | Disabled | Same |
| Accepted true values | Boolean `true` | Same. Other types, such as the string `"true"` or the number `1`, mean disabled. |
| Later Launch configuration | Ignored. The extension used only the first configuration until the app restarted. | Applied. The extension uses the latest value. |
| Conversion data before the Launch configuration | Not possible. The extension started the SDK after the configuration. | Latest data is kept, then sent or dropped. |
| Conversion failure | Logged only | Same |
| Deep link results | Not gated by the flag | Same |

## Data elements

The extension creates an Adobe shared state with the conversion data. It does this on the first launch only, and only when the attribution flag is enabled.

| Name | Key |
| --- | --- |
| AppsFlyer ID | `appsflyer_id` |
| Attribution status | `af_status` |
| Campaign | `campaign` |
| Media source | `media_source` |
| AppsFlyer SDK version | `sdk_version` |
| Agency | `agency` |
| Campaign ID | `campaign_id` |
| Click time | `click_time` |
| Install time | `install_time` |
| Ad ID | `ad_id` |
| Retargeting conversion type | `retargeting_conversion_type` |
| AF keywords | `af_keywords` |

- The shared state contains all conversion data fields except `is_first_launch`.
- If the conversion data has no `media_source`, the value is `organic`.

For more information on the keys, see [Conversion data payloads and scenarios](https://support.appsflyer.com/hc/en-us/articles/360000726098-Conversion-data-payloads-and-scenarios).

## Attribution data tracking

When the attribution flag is enabled, the extension sends the conversion data to Adobe on the first launch:

- Analytics action `AppsFlyer Attribution Data`.
- Context data: each conversion data field as `appsflyer.<key>` with a string value.
- The extension adds `appsflyer.appsflyer_id`, and `appsflyer.ecid` when the ECID is known.
- If Adobe Identity is registered but has no ECID yet, the extension waits up to 5 seconds for it. After 5 seconds, the extension sends the attribution data without `appsflyer.ecid`.
- An Edge event with `data` = `{ "action": "AppsFlyer Attribution Data" }` and `xdm` = the same context data.

Example of the context data for an organic first launch:

```json
{
  "appsflyer.is_first_launch": "true",
  "appsflyer.af_status": "Organic",
  "appsflyer.af_message": "organic install",
  "appsflyer.install_time": "2026-05-18 14:06:19.154",
  "appsflyer.appsflyer_id": "1589810776752-6880051***1087",
  "appsflyer.ecid": "4721***7364"
}
```

The context data contains `appsflyer.is_first_launch`. It does not contain `sdk_version` or the `organic` default for `media_source`. These two values are only in the shared state.

## Deep link data tracking

The extension sends each deep link result to Adobe. The attribution flag does not control this output.

- Analytics action `AppsFlyer Engagement Data`.
- Context data: each field of the deep link click event as `appsflyer.af_engagement_<key>` with a string value.
- An Edge event with `data` = `{ "action": "AppsFlyer Engagement Data" }` and `xdm` = the same context data.

For `NOT_FOUND` and `ERROR`, the Analytics action has no data. The Edge SDK drops the Edge event because its XDM data is empty, and logs a warning. See [Deep linking](DeepLink.md#deep-link-data-in-adobe).

## ECID

The extension does not set the Experience Cloud ID (ECID) as the AppsFlyer customer user ID. The Launch setting `Delay SDK start until ECID is available` (SDK 6 tab, `Wait for ECID` in the old form) has no effect. In 6.x, the extension did this automatically. To keep this behavior, see [Use the ECID as the customer user ID](BasicIntegration.md#use-the-ecid-as-the-customer-user-id).
