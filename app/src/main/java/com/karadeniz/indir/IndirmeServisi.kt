package com.karadeniz.indir

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder

/**
 * Yalnız indirme sürerken çalışır; uygulamadan çıkılınca Android indirmeyi yarıda kesmesin diye.
 * İndirmeyi kendisi yapmaz. Başlatılamazsa indirme eskisi gibi, servissiz sürer.
 */
// Mehmet Karadeniz, 2026-2027
class IndirmeServisi : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel(KANAL, "İndirme", NotificationManager.IMPORTANCE_LOW))
            val ac = PendingIntent.getActivity(
                this, 0,
                // Simgeye dokunmakla aynı: açık ekranı öne getirir
                Intent(this, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val bildirim = Notification.Builder(this, KANAL)
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle("İndiriliyor")
                .setContentText("Bitince kendiliğinden kapanır")
                .setProgress(0, 0, true)
                .setOngoing(true)
                .setContentIntent(ac)
                .build()
            startForeground(NO, bildirim, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } catch (e: Exception) {
            // Android arka planda izin vermedi
            stopSelf()
        }
        return START_NOT_STICKY
    }

    /** Android 15 bu tür servise günde 6 saat tanır; süre dolunca kapanmazsa uygulamayı çökertir. */
    override fun onTimeout(startId: Int, fgsType: Int) = stopSelf()

    companion object {
        private const val KANAL = "indirme"
        private const val NO = 1

        // Video ve Instagram sekmesi aynı anda indirebilir; servis ikisi de bitince kapanır
        private val suren = HashSet<Any>()

        /** Ana iş parçacığında çağrılır. */
        fun basla(c: Context, kim: Any) {
            suren.add(kim)
            // startForegroundService değil: servis, bildirimi göstermeden durdurulursa o çağrı uygulamayı çökertir
            try {
                c.startService(Intent(c, IndirmeServisi::class.java))
            } catch (e: IllegalStateException) {
                // uygulama arkada, servis başlatılamaz
            }
        }

        /** Ana iş parçacığında çağrılır. */
        fun bitti(c: Context, kim: Any) {
            suren.remove(kim)
            if (suren.isEmpty()) c.stopService(Intent(c, IndirmeServisi::class.java))
        }
    }
}
