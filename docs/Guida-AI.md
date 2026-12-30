# Guida tecnica per assistenti AI

## Struttura

- source/Home.java gestisce schermata iniziale, raccolta app, preferiti, collegamento TV Bro e avvio facoltativo di RetroArch.
- source/FilmButton.java gestisce gli eventi del telecomando tramite il servizio di accessibilità.
- source/AndroidManifest.xml dichiara launcher e servizio. source/res contiene icona e configurazione del servizio.
- source/build.sh compila con Android SDK e firma l'APK con una chiave locale.
- tools contiene gli script per scaricare ADB da Google.

## Informazioni da raccogliere

Usa `adb devices -l`, poi `adb -s DESTINAZIONE shell getprop ro.product.model` e `adb -s DESTINAZIONE shell getprop ro.build.version.release`. Controlla l'elenco delle app e l'accessibilità con `adb -s DESTINAZIONE shell dumpsys accessibility`. Non presumere che i componenti TCL siano uguali su tutti i modelli.

## Dipendenze esterne

- Android SDK Platform 34 e Build Tools 34.0.0, JDK con javac, keytool e utility zip per compilare.
- [Platform Tools](https://developer.android.com/tools/releases/platform-tools) per ADB.
- [TV Bro](https://github.com/truefedex/tv-bro/releases) per il browser Gecko. Verifica il nome del pacchetto installato.
- SmartTube Stable, pacchetto org.smarttube.stable, per il tasto YouTube. Se assente, il tasto mantiene il comportamento originale.
- tvQuickActions Free dal Play Store per associare il tasto Home. La mappatura richiede l'abilitazione del servizio di accessibilità sulla TV.
- RetroArch a 32 bit e core mGBA per la scorciatoia Pokémon. L'utente deve procurare legalmente il proprio file `/storage/emulated/0/RetroArch/Giochi/Pokemon-Smeraldo.gba`. Il core deve essere installato nella directory cores di RetroArch. Salvataggi e ROM restano sulla TV. Segui [RetroArch](RetroArch.md) per configurare core, directory e controller, e [Telecomando](Telecomando.md) per la rimappatura.

## Recupero

Conserva la chiave di firma locale per gli aggiornamenti dell'APK. Una firma diversa impedisce l'aggiornamento sopra l'app esistente. Prima di rimappare Home verifica che sia possibile tornare alle impostazioni Android con il telecomando. Prova separatamente ogni tasto fisico. I codici 4057 e 4065 e le scansioni 240 e 245 dipendono dal modello.

HomeGuard è un componente facoltativo in optional/home-guard. Richiede un permesso speciale per ripristinare l’interruttore di accessibilità. Leggi il relativo README prima di abilitarlo.
