package com.scatos.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView

class MainActivity : Activity() {
    private lateinit var web: WebView
    private val REQ = 42
    private var geoOrigin: String? = null
    private var geoCb: GeolocationPermissions.Callback? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            @Suppress("DEPRECATION") settings.setGeolocationEnabled(true)
            addJavascriptInterface(Bridge(), "Android")
            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(m: ConsoleMessage): Boolean {
                    Log.d("ScatWeb", "${m.message()} (line ${m.lineNumber()})"); return true
                }
                override fun onGeolocationPermissionsShowPrompt(origin: String?, cb: GeolocationPermissions.Callback?) {
                    Log.d("ScatWeb", "onGeolocationPermissionsShowPrompt origin=$origin")
                    if (hasLoc()) cb?.invoke(origin, true, false)
                    else { geoOrigin = origin; geoCb = cb
                        requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                                                   Manifest.permission.ACCESS_COARSE_LOCATION), REQ) }
                }
            }
            loadUrl("file:///android_asset/index.html")
        }
        setContentView(web)
    }

    private fun hasLoc() =
        checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    inner class Bridge {
        @JavascriptInterface
        fun requestLocation() {
            Log.d("ScatWeb", "Bridge.requestLocation()")
            runOnUiThread {
                if (hasLoc()) fix()
                else requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION), REQ)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fix() {
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager
        val last = try {
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
        } catch (e: SecurityException) { null }
        if (last != null) send(last)
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0L, 0f, object : LocationListener {
                override fun onLocationChanged(loc: Location) { lm.removeUpdates(this); send(loc) }
                override fun onProviderDisabled(p: String) {}
                override fun onProviderEnabled(p: String) {}
                @Deprecated("legacy") override fun onStatusChanged(p: String?, s: Int, b: Bundle?) {}
            }, mainLooper)
        } catch (e: SecurityException) {}
    }

    private fun send(loc: Location) {
        Log.d("ScatWeb", "send ${loc.latitude},${loc.longitude}")
        val js = "window.onGpsRegion && window.onGpsRegion(${loc.latitude},${loc.longitude})"
        web.post { web.evaluateJavascript(js, null) }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        val granted = requestCode == REQ && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        Log.d("ScatWeb", "permission result granted=$granted")
        val cb = geoCb
        if (cb != null) { cb.invoke(geoOrigin, granted, false); geoCb = null; geoOrigin = null }
        else if (granted) fix()
        else web.evaluateJavascript("window.onGpsError && window.onGpsError('denied')", null)
    }

    @Deprecated("back = im Inhalt zurück, sonst App schließen")
    override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }
}
