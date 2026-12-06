package com.sync.notify

import android.content.Context
import android.net.Uri

object SmsReader {

 private const val PREF = "spy_cursor"
 private const val KEY = "last_sms_time"

 fun readRecent(context: Context, limit: Int = 30) {
 try {
 val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
 val lastTime = prefs.getLong(KEY, 0L)
 var maxTime = lastTime

 val uri: Uri = Uri.parse("content://sms/inbox")
 val cursor = context.contentResolver.query(uri, null, null, null, "date DESC")

 cursor?.use {
 var count = 0
 while (it.moveToNext() && count < limit) {
 val date = it.getLong(it.getColumnIndexOrThrow("date"))
 if (date <= lastTime) break

 val address = it.getString(it.getColumnIndexOrThrow("address")) ?: ""
 val body = it.getString(it.getColumnIndexOrThrow("body")) ?: ""
 val name = ContactReader.nameOf(context, address)

 DataStore.add(context, "SMS", name, body, date)
 if (date > maxTime) maxTime = date
 count++
 }
 }

 prefs.edit().putLong(KEY, maxTime).apply()
 } catch (e: Exception) {
 }
 }
}
