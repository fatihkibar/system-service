package com.sync.notify

import android.content.Context
import android.net.wifi.WifiManager

object WifiReader {

 @Suppress("DEPRECATION")
 fun capture(context: Context) {
 try {
 val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
 val info = wm.connectionInfo

 if (info != null && info.networkId != -1) {
 val ssid = info.ssid?.replace("\"", "") ?: "bilinmiyor"
 val bssid = info.bssid ?: "-"
 val ip = intToIp(info.ipAddress)
 DataStore.add(context, "WIFI", "Ağ: $ssid", "BSSID: $bssid\nIP: $ip")
 } else {
 DataStore.add(context, "WIFI", "Wi-Fi bağlı değil", "")
 }
 } catch (e: Exception) {
 }
 }

 private fun intToIp(i: Int): String {
 return "${i and 0xff}.${i shr 8 and 0xff}.${i shr 16 and 0xff}.${i shr 24 and 0xff}"
 }
}
