package com.sync.notify

import android.content.Context
import android.provider.CallLog

object CallReader {

 private const val PREF = "spy_cursor"
 private const val KEY = "last_call_time"

 fun readRecent(context: Context, limit: Int = 30) {
 try {
 val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
 val lastTime = prefs.getLong(KEY, 0L)
 var maxTime = lastTime

 val cursor = context.contentResolver.query(
 CallLog.Calls.CONTENT_URI,
 null, null, null,
 CallLog.Calls.DATE + " DESC"
 )

 cursor?.use {
 var count = 0
 while (it.moveToNext() && count < limit) {
 val date = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DATE))
 if (date <= lastTime) break

 val number = it.getString(it.getColumnIndexOrThrow(CallLog.Calls.NUMBER)) ?: ""
 val type = it.getInt(it.getColumnIndexOrThrow(CallLog.Calls.TYPE))
 val duration = it.getLong(it.getColumnIndexOrThrow(CallLog.Calls.DURATION))
 val name = ContactReader.nameOf(context, number)

 val typeText = when (type) {
 CallLog.Calls.INCOMING_TYPE -> "Gelen"
 CallLog.Calls.OUTGOING_TYPE -> "Giden"
 CallLog.Calls.MISSED_TYPE -> "Cevapsız"
 CallLog.Calls.REJECTED_TYPE -> "Reddedilen"
 else -> "Diğer"
 }

 DataStore.add(context, "ARAMA", "$typeText - $name", "Süre: $duration sn", date)
 if (date > maxTime) maxTime = date
 count++
 }
 }

 prefs.edit().putLong(KEY, maxTime).apply()
 } catch (e: Exception) {
 }
 }
}
