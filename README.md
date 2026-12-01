# Sky Glass Power

Telecomando Android minimale per una TV Sky, via Wi-Fi. Nessuna pubblicità, nessuna statistica, nessun account.
Progetto non ufficiale, non affiliato a Sky.

## Come funziona

- Alla prima apertura chiede l'**IP della TV**. Resta salvato sul telefono; si cambia toccando la scritta in fondo.
  L'IP non è mai nel codice.
- Per ogni tasto apre una connessione TCP verso la TV (porta 49160, in alternativa 5900), manda il tasto premuto e rilasciato e chiude.
- Tasti presenti: accensione/spegnimento, canale su/giù, home, indietro, frecce e OK.

> Stato: **non ancora provato su una TV reale**. Non è verificato che uno Sky Glass risponda a questo protocollo
> né che si riaccenda dallo standby.

## Ottenere l'APK

L'APK viene compilato da GitHub Actions a ogni modifica del ramo `main`:
scheda **Actions** → ultima esecuzione di *Build APK* → sezione **Artifacts** → `sky-glass-power-debug`
(serve essere collegati a GitHub per scaricarlo).

L'APK è firmato con una chiave di debug diversa a ogni compilazione: per aggiornare un'installazione
precedente va prima disinstallata.

## Consiglio

Riserva l'IP della TV nel router, così non cambia.
