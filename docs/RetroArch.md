# Configurare RetroArch per Pokémon Smeraldo

Il collegamento di TV Home usa RetroArch a 32 bit (com.retroarch.ra32) e il core mGBA. È stato usato sulla TCL G19. Su altre TV verifica architettura e disponibilità del core.

1. Installa RetroArch dalla [pagina ufficiale](https://www.retroarch.com/) scegliendo la versione Android compatibile con la TV.
2. In Online Updater → Core Downloader installa Nintendo - Game Boy Advance (mGBA). Se il dispositivo usa una versione a 64 bit, il collegamento nel codice richiede un adattamento del pacchetto.
3. Crea la cartella RetroArch/Giochi nella memoria condivisa della TV. Copia la tua ROM legalmente ottenuta come `/storage/emulated/0/RetroArch/Giochi/Pokemon-Smeraldo.gba`.
4. In RetroArch → Settings → Directory controlla le cartelle dei salvataggi. Per la configurazione usata sulla G19 il salvataggio è `/storage/emulated/0/RetroArch/saves/mGBA/Pokemon-Smeraldo.srm`. Per recuperare una partita, chiudi il gioco dopo aver salvato dal menu e copia il tuo .srm nella cartella configurata.
5. Associa il controller Bluetooth nelle impostazioni Android TV. In RetroArch → Settings → Input → Port 1 Controls verifica i pulsanti. Sulla G19 con controller PS4 Options corrispondeva a Start, Share a Select, cerchio ad A e croce a B.
6. Apri la card Pokémon di TV Home. Se non parte, apri RetroArch, scegli Load Core → mGBA e Load Content → il file .gba. Controlla che il menu del gioco mostri Continua se hai un salvataggio.

Per la G19 ha funzionato il driver video Vulkan con video threaded e buffer audio di 192 ms. Se la TV rallenta, disattiva gli shader in Quick Menu → Shaders e verifica la fluidità. Salva dalla voce del gioco prima di chiudere RetroArch. I salvataggi rapidi dipendono dal core e dalla versione della ROM.

La repository non contiene ROM o salvataggi. Conserva una copia dei tuoi file prima di cambiare versione del gioco.
