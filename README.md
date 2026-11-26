# Crystal Optimizer (Fabric 1.21.11, solo client)

Quando colpisci un end crystal, la mod lo rimuove subito anche sul tuo client
(l'attacco parte comunque verso il server). Cosi' puoi piazzare il cristallo
successivo senza aspettare la risposta di rete.

## Build

Servono JDK 21 e connessione internet (per scaricare Gradle e le dipendenze).

    gradle wrapper --gradle-version 9.2.1   # una sola volta, se non hai gradlew
    ./gradlew build

Il jar finale e' in `build/libs/crystaloptimizer-1.0.0.jar` (non quello `-sources`).
Mettilo nella cartella `mods` insieme a Fabric API.

## Uso

- `/crystalopt` o `/crystalopt toggle` attiva/disattiva l'ottimizzazione.

## Se Gradle da errori di versione

Copia i valori aggiornati da https://fabricmc.net/develop in `gradle.properties`
(minecraft_version, yarn_mappings, loader_version, loom_version, fabric_api_version).
