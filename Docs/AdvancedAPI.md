# Public API

In 7.x, `AppsflyerAdobeExtension` has one public member.

| Member | Type | Description |
| --- | --- | --- |
| `EXTENSION` | `Class<out Extension>` | The extension class. Pass it to `MobileCore.registerExtensions`. |

```kotlin
MobileCore.registerExtensions(
    listOf(Analytics.EXTENSION, Identity.EXTENSION, AppsflyerAdobeExtension.EXTENSION)
) { MobileCore.lifecycleStart(null) }
```

For all other tasks, use the AppsFlyer SDK API (`AppsFlyerLib.getInstance()`) in your app. See [Set up the SDK and the extension](BasicIntegration.md).

The 6.x API members `manual`, `registerConversionListener`, `unregisterConversionListener`, and `subscribeForDeepLink` are removed. For the replacements, see [Removed API](../README.md#removed-api).
