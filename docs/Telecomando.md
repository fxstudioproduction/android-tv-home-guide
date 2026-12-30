# Telecomando

Installa tvQuickActions Free dal Play Store e abilita il suo servizio in Impostazioni → Accessibilità. In Buttons & actions scegli Add button, premi Home e assegna Usual action → Single press → App → TV Home. Prova dalla schermata di un'altra app.

Per i tasti pellicola e YouTube abilita TV Home · Pulsante pellicola in Accessibilità. Il primo apre TV Bro Gecko. Il secondo apre SmartTube Stable se installato. I codici sono specifici dei telecomandi provati su TCL G19 e G10. Se il tasto non risponde, usa `adb -s DESTINAZIONE shell getevent -lt` e premi il tasto per osservare gli eventi. Interrompi con Ctrl+C. I codici Linux mostrati da getevent possono differire dai keyCode Android. Confronta gli eventi con FilmButton.java prima di ricompilare.

Per annullare la rimappatura rimuovi l'azione da tvQuickActions e disattiva il servizio TV Home in Accessibilità.

Per il controllo facoltativo del tasto Home consulta [HomeGuard](../optional/home-guard/README.md).
