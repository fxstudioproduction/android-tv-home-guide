# HomeGuard facoltativo

Il servizio controlla ogni 15 secondi se l'interruttore generale di accessibilità è disattivato. Lo riattiva solo quando l'elenco contiene tvQuickActions da solo o insieme al servizio di TV Home. Richiede WRITE_SECURE_SETTINGS e avvia un servizio in primo piano. Valuta il comportamento prima di abilitarlo.

Compila prima TV Home per creare la chiave locale, poi esegui `bash optional/home-guard/build.sh`. Installa con `adb -s DESTINAZIONE install -r optional/home-guard/HomeGuard.apk`. Per concedere il permesso usa `adb -s DESTINAZIONE shell pm grant local.tvhome.homeguard android.permission.WRITE_SECURE_SETTINGS`. Avvia con `adb -s DESTINAZIONE shell am start -n local.tvhome.homeguard/.Setup`.

Verifica dopo il riavvio. Il firmware può impedire l'avvio automatico. Per rimuoverlo usa `adb -s DESTINAZIONE uninstall local.tvhome.homeguard`.
