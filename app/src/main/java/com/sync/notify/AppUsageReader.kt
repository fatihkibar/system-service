package com.sync.notify

import android.app.usage.UsageStatsManager
import android.content.Context

object AppUsageReader {

 fun capture(context: Context) {
 try {
 val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
 val end = System.currentTimeMillis()
 val start = end - 24 * 60 * 60 * 1000L

 val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
 if (stats == null || stats.isEmpty()) {
 DataStore.add(
 context,
 "UYGULAMA",
 "Kullanım erişimi yok",
 "Ayarlar > Kullanım erişimi > System Service > Aç"
 )
 return
 }

 val pm = context.packageManager
 val sorted = stats.sortedByDescending { it.totalTimeInForeground }

 var count = 0
 for (s in sorted) {
 if (s.totalTimeInForeground <= 0) continue
 if (count >= 15) break

 val label = try {
 pm.getApplicationLabel(pm.getApplicationInfo(s.packageName, 0)).toString()
 } catch (e: Exception) {
 s.packageName
 }

 val minutes = s.totalTimeInForeground / 60000
 DataStore.add(context, "UYGULAMA", label, "Süre: $minutes dk\nPaket: ${s.packageName}")
 count++
 }
 } catch (e: Exception) {
 }
 }
}
