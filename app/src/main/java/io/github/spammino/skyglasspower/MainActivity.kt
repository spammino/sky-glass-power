package io.github.spammino.skyglasspower

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = IpStore(applicationContext)
        setContent { App(store) }
    }
}

private enum class Screen { Remote, Scan }

@Composable
private fun App(store: IpStore) {
    var savedIp by remember { mutableStateOf(store.ip) }
    var editing by remember { mutableStateOf(false) }
    var screen by remember { mutableStateOf(Screen.Remote) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
            val current = savedIp
            when {
                current == null || editing -> IpScreen(
                    initial = current ?: "",
                    canCancel = current != null,
                    onSave = { value ->
                        store.ip = value
                        savedIp = value
                        editing = false
                    },
                    onCancel = { editing = false },
                )
                screen == Screen.Scan -> ScanScreen(ip = current, onBack = { screen = Screen.Remote })
                else -> RemoteScreen(
                    ip = current,
                    onEditIp = { editing = true },
                    onOpenScan = { screen = Screen.Scan },
                )
            }
        }
    }
}

@Composable
private fun IpScreen(
    initial: String,
    canCancel: Boolean,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var text by remember { mutableStateOf(initial) }
    var showError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Indirizzo IP della TV", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(
            "Lo trovi nell'elenco dei dispositivi del router. Resta salvato su questo telefono.",
            color = Color(0xFF9E9E9E),
        )
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                showError = false
            },
            label = { Text("Es. 192.168.1.50") },
            singleLine = true,
            isError = showError,
            supportingText = { if (showError) Text("Indirizzo non valido") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (canCancel) {
                TextButton(onClick = onCancel) { Text("Annulla") }
            }
            Button(onClick = {
                if (IpStore.isValid(text)) onSave(text.trim()) else showError = true
            }) { Text("Salva") }
        }
    }
}
