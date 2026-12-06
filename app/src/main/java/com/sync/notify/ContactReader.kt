package com.sync.notify

import android.content.Context
import android.provider.ContactsContract

object ContactReader {

 private var cache: Map<String, String>? = null

 fun load(context: Context): Map<String, String> {
 val existing = cache
 if (existing != null) return existing

 val map = mutableMapOf<String, String>()
 try {
 val cursor = context.contentResolver.query(
 ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
 arrayOf(
 ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
 ContactsContract.CommonDataKinds.Phone.NUMBER
 ),
 null, null, null
 )
 cursor?.use {
 while (it.moveToNext()) {
 val name = it.getString(0) ?: continue
 val number = it.getString(1) ?: continue
 map[normalize(number)] = name
 }
 }
 } catch (e: Exception) {
 }
 cache = map
 return map
 }

 fun nameOf(context: Context, number: String): String {
 if (number.isEmpty()) return number
 val map = load(context)
 return map[normalize(number)] ?: number
 }

 fun clearCache() {
 cache = null
 }

 private fun normalize(number: String): String {
 var n = number.replace(" ", "")
.replace("-", "")
.replace("(", "")
.replace(")", "")
.replace("+", "")
 if (n.startsWith("90") && n.length > 10) n = n.substring(2)
 if (n.startsWith("0") && n.length > 10) n = n.substring(1)
 return n
 }
}
