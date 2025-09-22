package com.example.gps_helper

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import android.util.Log


class GpsHelperPlugin : FlutterPlugin, ActivityAware,
    MethodChannel.MethodCallHandler, EventChannel.StreamHandler {

    companion object {
        private const val PERMISSION_REQUEST_CODE = 2001
    }

    private var pendingPermissionResult: MethodChannel.Result? = null
    private lateinit var channel: MethodChannel
    private lateinit var eventChannel: EventChannel
    private var context: Context? = null
    private var activity: Activity? = null
    private var locationManager: LocationManager? = null
    private var locationListener: LocationListener? = null
    private var events: EventChannel.EventSink? = null
    private val routePoints = mutableListOf<Map<String, Double>>()

    private var lastLocation: Location? = null
    private var totalDistance: Float = 0f
    private var startTime: Long = 0L
    private var minTime: Long = 3000L
    private var minDistance: Float = 5f
    private var provider: String = LocationManager.GPS_PROVIDER

    // ===================== ENGINE =====================
    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        context = binding.applicationContext
        channel = MethodChannel(binding.binaryMessenger, "gps_helper")
        channel.setMethodCallHandler(this)

        eventChannel = EventChannel(binding.binaryMessenger, "gps_helper/events")
        eventChannel.setStreamHandler(this)
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
        eventChannel.setStreamHandler(null)
    }

    // ===================== METHOD CALLS =====================
    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        when (call.method) {
            "requestPermissions" -> requestPermissions(result)
            "start" -> {
                val args = call.arguments as? Map<*, *>
                minTime = (args?.get("interval") as? Int)?.toLong() ?: 3000L
                minDistance = (args?.get("distanceFilter") as? Double)?.toFloat() ?: 5f
                provider = args?.get("provider") as? String ?: LocationManager.GPS_PROVIDER

                totalDistance = 0f
                startTime = System.currentTimeMillis()
                startLocationUpdates(result)
            }
            "stop" -> stopLocationUpdates(result)
            else -> result.notImplemented()
        }
    }

    // ===================== PERMISSIONS =====================
    private fun requestPermissions(result: MethodChannel.Result) {

        Log.e("GpsHelperPlugin", "requestPermissions called")

        if (activity == null) {
            result.error("NO_ACTIVITY", "Activity is null, cannot request permissions", null)
            return
        }

        val fineLocation = ContextCompat.checkSelfPermission(
            activity!!,
            Manifest.permission.ACCESS_FINE_LOCATION
        )
        val coarseLocation = ContextCompat.checkSelfPermission(
            activity!!,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fineLocation == PackageManager.PERMISSION_GRANTED ||
            coarseLocation == PackageManager.PERMISSION_GRANTED
        ) {
            result.success(true)
            return
        }

        pendingPermissionResult = result
        ActivityCompat.requestPermissions(
            activity!!,
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            PERMISSION_REQUEST_CODE
        )
    }

    // ===================== LOCATION UPDATES =====================
    private fun startLocationUpdates(result: MethodChannel.Result) {
        routePoints.clear()
        totalDistance = 0f
        startTime = System.currentTimeMillis()
        lastLocation = null

        if (context == null) {
            result.error("NO_CONTEXT", "Context is null", null)
            return
        }

        locationManager = context!!.getSystemService(Context.LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(
                context!!,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            result.error("NO_PERMISSION", "Permission ACCESS_FINE_LOCATION not granted", null)
            return
        }

        if (!locationManager!!.isProviderEnabled(provider)) {
            result.error("NO_PROVIDER", "Provider $provider not enabled", null)
            return
        }

        locationListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                Log.e("GpsHelperPlugin", "Location changed: ${location.latitude}, ${location.longitude}")

                val point = mapOf(
                    "latitude" to location.latitude,
                    "longitude" to location.longitude
                )
                routePoints.add(point)

                lastLocation?.let {
                    totalDistance += it.distanceTo(location)
                }
                lastLocation = location

                val elapsedTimeSec = (System.currentTimeMillis() - startTime) / 1000

                Log.e("GpsHelperPlugin", "Total distance: $totalDistance meters, elapsedTime: $elapsedTimeSec s")
                Log.e("GpsHelperPlugin", "Route points count: ${routePoints.size}")

                events?.success(
                    mapOf(
                        "latitude" to location.latitude,
                        "longitude" to location.longitude,
                        "accuracy" to location.accuracy,
                        "provider" to location.provider,
                        "distanceMeters" to totalDistance,
                        "elapsedTimeSec" to elapsedTimeSec,
                        "route" to routePoints
                    )
                )
            }

            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        locationManager!!.requestLocationUpdates(provider, minTime, minDistance, locationListener!!)
        result.success(true)
    }

    private fun stopLocationUpdates(result: MethodChannel.Result) {
        locationListener?.let {
            locationManager?.removeUpdates(it)
            locationListener = null
            result.success(true)
        } ?: result.success(false)
    }

    // ===================== EVENT CHANNEL =====================
    override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
        Log.e("GpsHelperPlugin", "EventChannel onListen called")
        this.events = events
    }

    override fun onCancel(arguments: Any?) {
        Log.d("GpsHelperPlugin", "EventChannel onCancel called")
        this.events = null
    }

    // ===================== ACTIVITY AWARE =====================
    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
        binding.addRequestPermissionsResultListener { requestCode, permissions, grantResults ->
            if (requestCode == PERMISSION_REQUEST_CODE) {
                val granted = grantResults.isNotEmpty() &&
                        grantResults.any { it == PackageManager.PERMISSION_GRANTED }
                pendingPermissionResult?.success(granted)
                pendingPermissionResult = null
                return@addRequestPermissionsResultListener true
            }
            false
        }
    }

    override fun onDetachedFromActivity() {
        activity = null
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        onAttachedToActivity(binding)
    }

    override fun onDetachedFromActivityForConfigChanges() {
        activity = null
    }
}
