package io.github.spammino.skyglasspower

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Schermata di prova per capire se qualche codice tasto, oltre a quelli già noti, fa qualcosa
 * sulla TV (per esempio il volume). Invia UN SOLO codice per tocco: niente invii in sequenza
 * automatica, in modo da poter controllare lo schermo della TV tra un tentativo e l'altro.
 */
@Composable
fun ScanScreen(ip: String, onBack: () -> Unit) {
    var codeText by remember { mutableStateOf("0") }
    var lastSent by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    val code = codeText.toIntOrNull()?.coerceIn(0, 255)

    fun sendCurrent() {
        val c = code ?: return
        scope.launch {
            SkyClient.send(ip, c).onSuccess {
                lastSent = c
            }.onFailure {
                snackbar.showSnackbar("Invio fallito")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Prova codici", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Invia un solo codice per volta. Guarda la TV dopo ogni invio: se non succede nulla di " +
                "utile, passa al numero successivo.",
            color = Color(0xFF9E9E9E),
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = codeText,
            onValueChange = { codeText = it.filter(Char::isDigit).take(3) },
            label = { Text("Codice (0–255)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = {
                codeText = ((code ?: 0) - 1).coerceIn(0, 255).toString()
            }) { Text("−1") }
            Button(onClick = ::sendCurrent, enabled = code != null) { Text("Invia") }
            OutlinedButton(onClick = {
                codeText = ((code ?: 0) + 1).coerceIn(0, 255).toString()
            }) { Text("+1") }
        }

        Spacer(Modifier.height(16.dp))
        lastSent?.let { Text("Ultimo codice inviato: $it", color = Color(0xFF6E6E6E)) }

        Spacer(Modifier.height(32.dp))
        TextButton(onClick = onBack) { Text("Torna al telecomando") }

        SnackbarHost(snackbar)
    }
}
