# Installazione

Installa un JDK e Android SDK Platform 34 con Build Tools 34.0.0. Imposta ANDROID_SDK_ROOT se il percorso SDK differisce da ~/Library/Android/sdk.

Scarica ADB dalla [pagina Google](https://developer.android.com/tools/releases/platform-tools) oppure usa `bash tools/scarica-adb.sh` su macOS o Linux. Su Windows usa `powershell -NoProfile -File .\\tools\\scarica-adb.ps1`.

Attiva le Opzioni sviluppatore sulla TV premendo più volte Build in Impostazioni → Sistema → Informazioni. Attiva Debug wireless se disponibile. Per associare il computer usa indirizzo e porta mostrati dalla TV con `adb pair IP:PORTA_ASSOCIAZIONE`. Poi esegui `adb connect IP:PORTA_CONNESSIONE` e `adb devices -l`. Su alcuni TCL il debug di rete usa la porta 5555. Autorizza il computer sulla TV.

Dalla radice del progetto esegui `bash source/build.sh`. Il comando crea una chiave locale al primo avvio e ne chiede la password. Conserva la chiave per gli aggiornamenti. Installa con `adb -s DESTINAZIONE install -r source/TvHome.apk` e avvia con `adb -s DESTINAZIONE shell am start -n local.tvhome.launcher/.Home`. Sostituisci DESTINAZIONE con il seriale mostrato da ADB.
