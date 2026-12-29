package com.appsflyer.adobeextension

import android.app.Application
import android.util.Log
import com.adobe.marketing.mobile.AdobeCallbackWithError
import com.adobe.marketing.mobile.AdobeError
import com.adobe.marketing.mobile.Analytics
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.Identity
import com.adobe.marketing.mobile.LoggingMode
import com.adobe.marketing.mobile.MobileCore
import com.adobe.marketing.mobile.edge.consent.Consent
import com.adobe.marketing.mobile.edge.identity.Identity as EdgeIdentity
import com.appsflyer.AppsFlyerLib
import com.appsflyer.share.AppsFlyerConversionListener

const val APP_ID = "APP_ID"
const val DEV_KEY = "DEV_KEY"
const val TAG = "AdobeSample"

// Where the sample gets the ECID for the customer user ID. CLASSIC matches 6.x and the appsflyer.ecid in Adobe.
enum class EcidSource { CLASSIC, EDGE }
val ECID_SOURCE = EcidSource.CLASSIC

class MainApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        MobileCore.setApplication(this)
        MobileCore.setLogLevel(LoggingMode.DEBUG)

        // init() gives the SDK the app context. The SDK drops the in-app events that the extension reports before init().
        initAppsFlyer()

        try {
            MobileCore.configureWithAppID(APP_ID)

            // The extension attaches to AppsFlyer when Adobe creates it, and the SDK does not replay earlier results,
            // so AppsFlyer starts only after Adobe has registered the extensions.
            registerAdobeExtensions { setEcidAsCustomerUserIdAndStart() }

        } catch (ex: Exception) {
            Log.d(TAG, ex.toString())
        }
    }

    private fun registerAdobeExtensions(onRegistered: () -> Unit) {
        val extensions = listOf(
            Analytics.EXTENSION,
            Edge.EXTENSION,
            Consent.EXTENSION,
            Identity.EXTENSION,
            EdgeIdentity.EXTENSION,
            AppsflyerAdobeExtension.EXTENSION
        )
        MobileCore.registerExtensions(extensions) {
            Log.d(TAG, "AEP Mobile SDK is initialized")
            onRegistered()
        }
    }

    private fun initAppsFlyer() {
        val appsFlyer = AppsFlyerLib.getInstance()
        appsFlyer.setDebugLog(true)
        // init() can start the deferred deep link request, so subscribe before it to not miss the result.
        appsFlyer.subscribeForDeepLink { Log.d(TAG, "onDeepLinking: $it") }
        appsFlyer.init(DEV_KEY, object : AppsFlyerConversionListener {
            override fun onConversionDataSuccess(data: MutableMap<String, Any>?) {
                Log.d(TAG, "onConversionDataSuccess: $data")
            }

            override fun onConversionDataFail(error: String?) {
                Log.d(TAG, "onConversionDataFail: $error")
            }
        }, this)
    }

    // 6.x set the ECID as the customer user ID. In 7.x the app does it, on each launch, before start().
    private fun setEcidAsCustomerUserIdAndStart() {
        val callback = object : AdobeCallbackWithError<String> {
            override fun call(ecid: String?) {
                if (!ecid.isNullOrEmpty()) {
                    AppsFlyerLib.getInstance().setCustomerUserId(ecid)
                }
                startAppsFlyer()
            }

            // A lambda gets no call on the 500 ms timeout, and start() never runs.
            override fun fail(error: AdobeError?) {
                Log.d(TAG, "getExperienceCloudId ($ECID_SOURCE) failed: $error. Starting without the customer user ID.")
                startAppsFlyer()
            }
        }
        when (ECID_SOURCE) {
            EcidSource.CLASSIC -> Identity.getExperienceCloudId(callback)
            EcidSource.EDGE -> EdgeIdentity.getExperienceCloudId(callback)
        }
    }

    private fun startAppsFlyer() {
        val appsFlyer = AppsFlyerLib.getInstance()
        // SDK 7: defer start() until the SDK session is ready.
        appsFlyer.registerSessionReadyListener { appsFlyer.start() }
    }
}
