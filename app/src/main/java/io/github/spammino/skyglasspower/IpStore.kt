package io.github.spammino.skyglasspower

import android.content.Context

/** Salva l'IP della TV sul telefono (resta dopo la chiusura dell'app e il riavvio). */
class IpStore(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var ip: String?
        get() = prefs.getString(KEY_IP, null)
        set(value) {
            prefs.edit().putString(KEY_IP, value).apply()
        }

    companion object {
        private const val KEY_IP = "tv_ip"

        private val IPV4 = Regex("""^(25[0-5]|2[0-4]\d|1?\d?\d)(\.(25[0-5]|2[0-4]\d|1?\d?\d)){3}$""")

        fun isValid(value: String) = IPV4.matches(value.trim())
    }
}
