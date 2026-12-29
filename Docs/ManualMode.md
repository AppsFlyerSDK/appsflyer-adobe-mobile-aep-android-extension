# Manual mode (removed in 7.x)

Version 7.x removes manual mode and `AppsflyerAdobeExtension.manual`. The extension never starts the AppsFlyer SDK. Your app always calls `AppsFlyerLib.getInstance().start()`, so you control when the SDK starts. Call `init()` before `MobileCore.registerExtensions`. In the completion callback of `MobileCore.registerExtensions`, call `registerSessionReadyListener` and call `start()` in `onSessionReady()`.

- To set up and start the SDK, see [Set up the SDK and the extension](BasicIntegration.md).
- To migrate from 6.x, see [Migrate from 6.x to 7.x](../README.md#migrate-from-6x-to-7x).
- To delay the start until the user gives consent, see [Send consent for DMA compliance](SendConsentForDMACompliance.md).
