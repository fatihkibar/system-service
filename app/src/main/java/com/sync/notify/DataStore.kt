package com.sync.notify

import android.content.Context
import android.text.format.DateFormat
import org.json.JSONArray
import org.json.JSONObject

data class LogItem(
 val type: String,
 val title: String,
 val text: String,
 val time: Long
)

object DataStore {

 private const val PREF = "spy_store"
 private const val KEY = "logs"
 private const val MAX = 2000

 @Synchronized
 fun add(context: Context, type: String, title: String, text: String, time: Long = System.currentTimeMillis()) {
 try {
 val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
 val arr = JSONArray(prefs.getString(KEY, "[]"))
 val obj = JSONObject()
 obj.put("type", type)
 obj.put("title", title)
 obj.put("text", text)
 obj.put("time", time)
 arr.put(obj)

 val trimmed = JSONArray()
 val start = if (arr.length() > MAX) arr.length() - MAX else 0
 for (i in start until arr.length()) {
 trimmed.put(arr.get(i))
 }
 prefs.edit().putString(KEY, trimmed.toString()).apply()
 } catch (e: Exception) {
 }
 }

 fun getAll(context: Context): List<LogItem> {
 val list = mutableListOf<LogItem>()
 try {
 val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
 val arr = JSONArray(prefs.getString(KEY, "[]"))
 for (i in arr.length() - 1 downTo 0) {
 val o = arr.getJSONObject(i)
 list.add(
 LogItem(
 o.optString("type"),
 o.optString("title"),
 o.optString("text"),
 o.optLong("time")
 )
 )
 }
 } catch (e: Exception) {
 }
 return list
 }

 fun getByType(context: Context, type: String, limit: Int = 50): List<LogItem> {
 return getAll(context).filter { it.type == type }.take(limit)
 }

 @Synchronized
 fun clear(context: Context) {
 context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit().clear().apply()
 }

 fun exportText(context: Context): String {
 val sb = StringBuilder()
 for (item in getAll(context)) {
 sb.append("[${item.type}] ${item.title}\n")
 sb.append("${item.text}\n")
 sb.append("${formatTime(item.time)}\n")
 sb.append("---\n")
 }
 return sb.toString()
 }

 fun formatTime(t: Long): String {
 return DateFormat.format("dd.MM.yyyy HH:mm:ss", t).toString()
 }
}
