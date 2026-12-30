package com.skydive
import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo

class MicService : Service() {
  override fun onBind(i: Intent?) = null
  override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
    getSystemService(NotificationManager::class.java)
      .createNotificationChannel(NotificationChannel("mic", "SKYDIVE", NotificationManager.IMPORTANCE_LOW))
    startForeground(1, Notification.Builder(this, "mic").setSmallIcon(android.R.drawable.ic_btn_speak_now)
      .setContentTitle("SKYDIVE escuchando").build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
    return START_NOT_STICKY
  }
}
