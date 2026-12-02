package io.github.spammino.skyglasspower

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

/** Codici tasto del protocollo Sky su TCP (stessi valori usati dalle librerie pubbliche per box Sky). */
object SkyKey {
    const val POWER = 0
    const val SELECT = 1
    const val BACK = 2
    const val VOLUME_UP = 3
    const val VOLUME_DOWN = 4
    const val HOME = 11
    const val UP = 16
    const val DOWN = 17
    const val LEFT = 18
    const val RIGHT = 19
}

/**
 * Invia un tasto alla TV. Per ogni pressione apre una connessione, completa lo scambio iniziale,
 * manda "tasto premuto" e "tasto rilasciato" (8 byte ciascuno) e chiude.
 */
object SkyClient {
    private val ports = intArrayOf(49160, 5900)

    suspend fun send(host: String, code: Int): Result<Unit> = withContext(Dispatchers.IO) {
        var last: IOException? = null
        for (port in ports) {
            try {
                sendOnce(host, port, code)
                return@withContext Result.success(Unit)
            } catch (e: IOException) {
                last = e
            }
        }
        Result.failure(last ?: IOException("Errore sconosciuto"))
    }

    private fun sendOnce(host: String, port: Int, code: Int) {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), 1500)
            socket.soTimeout = 2000
            val input = socket.getInputStream()
            val output = socket.getOutputStream()

            // Scambio iniziale: la TV manda dei messaggi, noi ne ripetiamo l'inizio
            // (12 byte la prima volta, poi 1 byte) finché non arriva un messaggio da 24 byte o più.
            val buffer = ByteArray(1024)
            var replyLength = 12
            while (true) {
                val read = input.read(buffer)
                if (read < 0) throw IOException("Connessione chiusa durante lo scambio iniziale")
                if (read >= 24) break
                output.write(buffer, 0, minOf(replyLength, read))
                output.flush()
                replyLength = 1
            }

            val down = byteArrayOf(4, 1, 0, 0, 0, 0, (224 + code / 16).toByte(), (code % 16).toByte())
            val up = down.copyOf().also { it[1] = 0 }
            output.write(down)
            output.write(up)
            output.flush()
        }
    }
}
