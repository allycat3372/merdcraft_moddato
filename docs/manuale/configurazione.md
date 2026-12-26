# Configurazione

[Config.java](esempi/Config.java), registrato con
`ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, Config.SPEC)`.

| Tipo | Per cosa | File |
|---|---|---|
| `SERVER` | regole di gioco; inviato ai client | `<mondo>/serverconfig/<modid>-server.toml` |
| `COMMON` | cose utili prima di aprire un mondo | `config/<modid>-common.toml` |
| `CLIENT` | grafica e suoni personali | `config/<modid>-client.toml` |

- Leggere con `Config.ESPLOSIONI.get()`, solo dopo il caricamento (per `SERVER`:
  a mondo aperto), mai in un campo statico all'avvio.
- Nei punti molto frequenti copiare il valore in un campo all'evento
  `ModConfigEvent` (mod bus).
- Ogni opzione: nome chiaro, commento, limiti, default prudente.
- Forge non offre una schermata grafica di configurazione pronta: si modifica il
  file. I predefiniti per i mondi nuovi vanno in `defaultconfigs/`.
