package io.github.spammino.skyglasspower

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Permette ad altre app del telefono (es. NewTube, alla fine di un cast) di mandare alla TV il tasto
 * di accensione/spegnimento, senza aprire questa app. Usa l'IP già salvato.
 *
 * Attenzione: il tasto è lo stesso del telecomando, quindi se la TV è già spenta la accende.
 */
class PowerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_POWER) return
        val appContext = context.applicationContext
        val ip = IpStore(appContext).ip
        if (ip == null) {
            Toast.makeText(appContext, "Sky Glass Power: IP della TV non impostato", Toast.LENGTH_LONG).show()
            return
        }
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SkyClient.send(ip, SkyKey.POWER).onFailure {
                    // i Toast vanno mostrati dal thread principale
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(appContext, "Sky Glass Power: TV non raggiungibile", Toast.LENGTH_LONG).show()
                    }
                }
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_POWER = "io.github.spammino.skyglasspower.POWER"
    }
}
