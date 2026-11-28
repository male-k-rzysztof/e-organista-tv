package pl.eorganista.tv

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Automatycznie uruchamia aplikację rzutnika po włączeniu telewizora,
 * jeśli użytkownik zaznaczył tę opcję w ustawieniach.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)
            val autostart = prefs.getBoolean(MainActivity.KEY_AUTOSTART, true)
            val savedUrl = prefs.getString(MainActivity.KEY_SERVER_URL, "") ?: ""

            if (autostart && savedUrl.isNotBlank()) {
                val launchIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(launchIntent)
            }
        }
    }
}
