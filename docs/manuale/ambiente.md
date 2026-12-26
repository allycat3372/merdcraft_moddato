# Ambiente e Gradle

## Serve
- **JDK 17** (64 bit). Minecraft 1.20.1 usa Java 17; con altre versioni si hanno
  errori strani. Controllo: `java -version`.
- Git e un editor (IntelliJ IDEA Community o VS Code).
- L'**MDK** di Forge, il progetto vuoto ufficiale:
  `https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.16/forge-1.20.1-47.4.16-mdk.zip`
- Alcuni GB liberi; la prima compilazione scarica molto e dura diversi minuti.

## Primi passi
1. Scompattare l'MDK; tenere `build.gradle`, `settings.gradle`,
   `gradle.properties`, `gradlew*`, `gradle/`, `src/`.
2. In `gradle.properties` cambiare `mod_id`, `mod_name`, `mod_license`,
   `mod_version`, `mod_group_id`, `mod_authors`, `mod_description`.
   `minecraft_version=1.20.1`, `forge_version=47.4.16`, `mapping_channel=official`.
3. Non aggiornare a caso il wrapper di Gradle: l'MDK usa Gradle 8.8 con
   ForgeGradle 6.

## Comandi (su Windows `gradlew.bat`)
| Comando | Cosa fa |
|---|---|
| `./gradlew build` | crea il jar in `build/libs/` |
| `./gradlew runClient` | avvia il gioco con la mod |
| `./gradlew runServer` | server dedicato (accettare `run/eula.txt`) |
| `./gradlew runData` | genera i file in `src/generated/resources` |
| `./gradlew genIntellijRuns` | configurazioni di avvio per IntelliJ (`genVSCodeRuns` per VS Code) |

## Installare la mod per giocare
Installare Forge 47.4.16 col suo installer, poi mettere il jar di `build/libs/`
nella cartella `mods/`.

## Problemi tipici
- Download falliti (`429`, "Could not find …jar"): aspettare e rifare con
  `--refresh-dependencies`.
- Memoria: `org.gradle.jvmargs=-Xmx3G` in `gradle.properties`.
- `.gitignore`: `build/`, `.gradle/`, `run/`, `run-data/`, `*.iml`, `.idea/`.
  Versionare invece `src/generated/resources` (senza la cartella `.cache`).
