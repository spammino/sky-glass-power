# Sky Glass Power

Telecomando Android minimale per una TV Sky, via Wi-Fi. Nessuna pubblicità, nessuna statistica, nessun account.
Progetto non ufficiale, non affiliato a Sky.

## Come funziona

- Alla prima apertura chiede l'**IP della TV**. Resta salvato sul telefono; si cambia toccando la scritta in fondo.
  L'IP non è mai nel codice.
- Per ogni tasto apre una connessione TCP verso la TV (porta 49160, in alternativa 5900), manda il tasto premuto e rilasciato e chiude.
- Tasti presenti: accensione/spegnimento, volume su/giù (tenendo premuto si ripete), home, indietro, frecce e OK.
- Tenendo premuta a lungo la scritta dell'IP in fondo si apre una schermata nascosta per provare altri codici
  tasto sul protocollo (uno alla volta, a mano); è così che sono stati trovati i codici del volume.

> Stato: **provato su una TV reale**. Accensione/spegnimento e volume funzionano. Non sono stati trovati
> codici per cambiare ingresso HDMI.

## Comando da altre app

L'app espone un ricevitore che manda alla TV il tasto di accensione/spegnimento senza aprire la schermata:
azione `io.github.spammino.skyglasspower.POWER`, componente `io.github.spammino.skyglasspower/.PowerReceiver`.
Lo usa NewTube per spegnere la TV dopo aver interrotto il cast. Serve che l'IP sia già stato impostato e che l'app
sia stata aperta almeno una volta (e non "arrestata forzatamente"). Qualsiasi app del telefono può inviare questo comando.
Il tasto è lo stesso del telecomando: se la TV è già spenta, la accende.

## Ottenere l'APK

L'APK viene compilato da GitHub Actions a ogni modifica del ramo `main`:
scheda **Actions** → ultima esecuzione di *Build APK* → sezione **Artifacts** → `sky-glass-power-debug`
(serve essere collegati a GitHub per scaricarlo).

L'APK è firmato con una chiave di debug diversa a ogni compilazione: per aggiornare un'installazione
precedente va prima disinstallata.

## Consiglio

Riserva l'IP della TV nel router, così non cambia.
