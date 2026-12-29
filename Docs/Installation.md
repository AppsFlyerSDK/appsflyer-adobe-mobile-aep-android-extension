# Add the extension to your project

## Prerequisites

- Android `minSdk` 21 or later. The extension, the AppsFlyer SDK 7.1.0, and Adobe Mobile Core 3.x need API level 21.
- Adobe Experience Platform Mobile SDK 3.x.
- Access to the AppsFlyer Maven repository `https://art.af-sdk.io/android/maven/`. The AppsFlyer SDK 7.x is published only to this repository, not to Maven Central.
- A D8 dexer that supports sealed classes. The AppsFlyer SDK 7 contains Java sealed classes. The D8 in older Android Gradle Plugin versions (for example 7.1.3) stops with `Sealed classes are not supported as program classes`. Use AGP 8.2 or later, or add `classpath "com.android.tools:r8:8.2.47"` before the AGP line in the `buildscript` dependencies.

## Add the repository

Add the AppsFlyer repository to the `repositories` block that your project uses (`settings.gradle` or the project `build.gradle`):

```groovy
repositories {
    google()
    mavenCentral()
    maven { url 'https://art.af-sdk.io/android/maven/' }
}
```

## Add the dependencies

Add the dependencies to your app module `build.gradle`:

```groovy
dependencies {
    // Adobe AEP modules that your app uses
    implementation platform('com.adobe.marketing.mobile:sdk-bom:3.+')
    implementation 'com.adobe.marketing.mobile:core'
    implementation 'com.adobe.marketing.mobile:analytics'
    implementation 'com.adobe.marketing.mobile:identity'
    implementation 'com.adobe.marketing.mobile:edge'

    // AppsFlyer SDK 7 through the BOM, and the extension
    implementation platform("com.appsflyer:af-android-sdk-bom:7.1.0")
    implementation "com.appsflyer:af-android-sdk"
    implementation "com.appsflyer:appsflyer-adobe-aep-sdk-extension:7.1.0"

    implementation 'com.android.installreferrer:installreferrer:2.1'
}
```

- The BOM sets the version of `af-android-sdk`. Do not add a version to that line.
- Adobe Edge and Adobe Identity are optional for the extension. Without Edge, the extension does not send Edge events. Without Identity, the extension does not add the ECID to the attribution data.
- The Install Referrer library improves attribution accuracy and fraud protection.

Next step: [Set up the SDK and the extension](BasicIntegration.md).
