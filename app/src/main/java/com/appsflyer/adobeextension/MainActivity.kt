package com.appsflyer.adobeextension

import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.adobe.marketing.mobile.Edge
import com.adobe.marketing.mobile.ExperienceEvent
import com.adobe.marketing.mobile.MobileCore
import com.adobe.marketing.mobile.edge.consent.Consent
import com.appsflyer.AppsFlyerLib

private const val TEST_STATE_EVENT = "testTrackState"
private const val TEST_ACTION_EVENT = "testTrackAction"

// Launch keys that the test panel can override with intent extras, for example:
// adb shell am start -n com.appsflyer.adobeextensiontestapp/com.appsflyer.adobeextension.MainActivity \
//     --ez appsFlyerTrackAttrData false --es inAppEventSetting none
private val OVERRIDABLE_CONFIG_KEYS = listOf("appsFlyerTrackAttrData", "inAppEventSetting", "experienceCloud.org")
private const val EXTRA_BURST = "burst"
private const val BURST_SIZE = 101

class MainActivity : AppCompatActivity() {

    private val evtMap = mapOf(
        "currency" to "ILS",
        "revenue" to "200",
        "freehand" to "param"
    )

    private val data = mapOf(
        "customKey1" to "customVal1",
        "customKey2" to "customVal2",
    )

    private val xdmData = mapOf(
        "eventName" to "Appsflyer Edge Event",
        "eventType" to "SampleXDMEvent",
        "eventKey1" to "eventVal1",
        "currency" to "ILS",
        "revenue" to "200",
    )

    private val experienceEvent = ExperienceEvent.Builder().apply {
        setData(data)
        setXdmSchema(xdmData)
    }.build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        onClick(R.id.track_state) { MobileCore.trackState(TEST_STATE_EVENT, evtMap) }
        onClick(R.id.track_action) { MobileCore.trackAction(TEST_ACTION_EVENT, evtMap) }
        onClick(R.id.send_edge_event) { Edge.sendEvent(experienceEvent, null) }

        setUpTestPanel()
        // A recreated activity (for example after rotation) must not apply the launch extras again.
        if (savedInstanceState == null) applyLaunchExtras()
    }

    private fun setUpTestPanel() {
        onClick(R.id.reset_config) {
            MobileCore.clearUpdatedConfiguration()
            showConfigStatus("override cleared")
        }
        onClick(R.id.custom_action) { MobileCore.trackAction(text(R.id.custom_name), customContextData()) }
        onClick(R.id.custom_state) { MobileCore.trackState(text(R.id.custom_name), customContextData()) }
        onClick(R.id.custom_edge) { sendCustomEdgeEvent() }
        onClick(R.id.burst_actions) { trackBurst() }
        onClick(R.id.stop_appsflyer) { AppsFlyerLib.getInstance().stop(true, this) }
        onClick(R.id.start_appsflyer) {
            AppsFlyerLib.getInstance().stop(false, this)
            AppsFlyerLib.getInstance().start()
        }
        onClick(R.id.consent_yes) { updateCollectConsent("y") }
        onClick(R.id.consent_no) { updateCollectConsent("n") }
    }

    // Runs before the Launch configuration arrives from the network, so the override applies to the first configuration.
    // Adobe keeps the override across launches until "Reset configuration override" clears it.
    @Suppress("DEPRECATION")
    private fun applyLaunchExtras() {
        // The activity is exported for deep links: only adb launches of a debuggable build may change the configuration.
        val debuggable = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
        if (!debuggable || intent.action == Intent.ACTION_VIEW) return
        val extras = intent.extras ?: return
        val override = OVERRIDABLE_CONFIG_KEYS.filter { extras.containsKey(it) }.associateWith { extras.get(it) }
        if (override.isNotEmpty()) {
            MobileCore.updateConfiguration(override)
            showConfigStatus("override $override")
        }
        if (extras.getBoolean(EXTRA_BURST)) trackBurst()
    }

    private fun trackBurst() = (1..BURST_SIZE).forEach { MobileCore.trackAction("burst_$it", emptyMap()) }

    private fun customContextData(): Map<String, String> = buildMap {
        text(R.id.custom_revenue).takeIf { it.isNotEmpty() }?.let { put("revenue", it) }
        text(R.id.custom_currency).takeIf { it.isNotEmpty() }?.let { put("currency", it) }
    }

    private fun sendCustomEdgeEvent() {
        val asNumber = findViewById<CheckBox>(R.id.revenue_as_number).isChecked
        // "10" becomes an Int; "9.99", "1.0E7", "NaN" and "Infinity" become a Double.
        val xdm = customContextData().mapValues { (key, value) ->
            if (key == "revenue" && asNumber) value.toIntOrNull() ?: value.toDoubleOrNull() ?: value else value
        } + ("eventName" to text(R.id.custom_name))
        Edge.sendEvent(ExperienceEvent.Builder().setXdmSchema(xdm).build(), null)
    }

    private fun updateCollectConsent(value: String) =
        Consent.update(mapOf("consents" to mapOf("collect" to mapOf("val" to value))))

    private fun showConfigStatus(status: String) {
        findViewById<TextView>(R.id.config_status).text = "Launch configuration: $status"
        Log.d(TAG, "Test panel: Launch configuration $status")
    }

    private fun text(id: Int) = findViewById<EditText>(id).text.toString().trim()

    private fun onClick(id: Int, action: () -> Unit) = findViewById<Button>(id).setOnClickListener { action() }
}
