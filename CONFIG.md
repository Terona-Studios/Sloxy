# Configuration layout

This documents the config/file-structure redesign that replaced FlameCord's
flat `flamecord.yml` + `modules.yml` + `messages.yml` + `flamecord/*.txt`
layout with a cleaner one. No setting's *behavior* changed — this is purely
about where things live on disk and how they get there automatically.

## Layout

```
Sloxy/
  config.yml                # THE primary proxy config - not a second file.
                            # Contains core BungeeCord's own settings
                            # (servers, listeners, groups, permissions,
                            # timeouts, compression, ip_forward, etc.) merged
                            # with Sloxy's own general settings (logger.*,
                            # balancer.*, maintenance.*, chained-proxy*,
                            # optimistic-exceptions.*, tcp-fast-open,
                            # large-payloads, allow-invalid-names) in the
                            # same file. A fresh install never creates a root
                            # config.yml at all - see below.
  security.yml               # everything that was antibot.* in flamecord.yml
                            # (unchanged key names/nesting)
  motd.yml                   # everything that was custom-motd.* in
                            # flamecord.yml, with that now-redundant prefix
                            # dropped (motd.enabled, protocol.name,
                            # fakeplayers.amount, ...), plus a new `icon`
                            # field (see below)
  messages.yml                # unchanged content, relocated
  icons/                      # empty; drop 64x64 PNGs here, referenced by
                            # filename from motd.yml's `icon` key
  internal/
    waterfall.yml              # Waterfall's own tuning file, relocated
    modules.yml                 # BungeeCord submodule toggles, relocated
  data/
    limbo-ips.txt, limbo-names.txt,
    lockdown-ips.txt, lockdown-names.txt,
    reconnect-ips.txt, reconnect-names.txt,  # antibot whitelist data, relocated
    GeoLite2-Country.mmdb                    # downloaded MaxMind DB, relocated
  whitelist/                  # persistent user whitelist, relocated
  logs/
    latest.log, ...            # proxy log output, relocated (was ./logs/)
```

`plugins/` (created by core BungeeCord's own `PluginManager`, unrelated to
Sloxy) and root `server.jar`/`Sloxy.jar` stay exactly where they are — never
touched, never migrated.

Four items were explicitly requested for this layout but don't exist
anywhere in the codebase (verified by searching every class file and
resource in the original jar): a `.java/` runtime directory, a `libraries/`
directory, `GeoLite2-ASN.mmdb` (only `GeoLite2-Country.mmdb` is real), and
`whitelist.db` (the real mechanism is the `whitelist/whitelists/*.yml`
folder above, not a single `.db` file). Per instruction, none of these were
fabricated — there's no migration logic or placeholder directory for any of
them.

## `SloxyPaths`

[`dev._2lstudios.flamecord.configuration.SloxyPaths`](waterfall-flamecord/src/main/java/dev/_2lstudios/flamecord/configuration/SloxyPaths.java)
is the single place every filesystem path Sloxy touches is declared — both
the new locations above and the legacy root-level ones they replace. Nothing
else in the codebase hardcodes a `new File("...")` for a Sloxy-owned path;
everything goes through a `SloxyPaths` constant. It also carries the two
copy-forward helpers migration uses (`copyLegacyFileIfNeeded`,
`copyLegacyDirIfNeeded`), and `newPrimaryConfigAdapter()` (see below), which
builds the `ConfigurationAdapter` BungeeCord's core uses for `config.yml`.

### How the primary config.yml relocation works

Core BungeeCord's `net.md_5.bungee.conf.YamlConfig` — the class that
actually implements `getServers()`/`getListeners()`/`getGroups()`/etc. and
reads/writes the file — already has a constructor that takes an explicit
`File` (`YamlConfig(File)`); its no-arg constructor is just
`this(new File("config.yml"))`. Nothing about `YamlConfig` itself needed to
change. The one thing that needed changing was `BungeeCord.java`'s
`configurationAdapter` field, which used to read
`new YamlConfig()`; now it's `SloxyPaths.newPrimaryConfigAdapter()`, which
migrates a legacy root `config.yml` forward if needed and then constructs
`new YamlConfig(SloxyPaths.CONFIG)`.

This is safe to share with `FlameCordConfiguration`'s own independent
load/merge/save cycle on the same file (confirmed by reading `YamlConfig`'s
decompiled source): its `config` field is a generic `Map<String, Object>`
populated by a full SnakeYAML parse, and `save()` dumps that whole map back
out — so it round-trips unknown keys exactly like `net.md_5.bungee.config.Configuration`
does. Whichever of the two loads the file first sees whatever the other
already wrote (they run sequentially — core's `this.config.load()` always
runs before `FlameCord.initialize()` in `BungeeCord.start()` — never
concurrently), and neither one's save can clobber the other's keys.

## Migration

There's no separate "migrate on startup" pass to run or forget to run —
migration is built into the same default-filling mechanism every config
class already used (`FlameConfig.setIfUnexistant`). A new
`FlameConfig.migrateIfUnexistant(newKey, javaDefault, newConfig, oldConfig, oldKey)`
does the same job, except: if the new file doesn't have the key yet, it
seeds from the *old* file's value (if present) instead of jumping straight
to the Java-coded default.

Concretely, on boot, each config class:
1. Loads its new file (e.g. `Sloxy/security.yml`) — empty on a fresh
   install.
2. Loads the matching legacy file read-only (e.g. `flamecord.yml`) — empty
   if there was never an old install.
3. For every setting, calls `migrateIfUnexistant`, which fills in the new
   file from the old file's value (falling back to the compiled default if
   neither has it).
4. Saves the new file.

For the plain `.txt` whitelist files, the `whitelist/` directory, and
`GeoLite2-Country.mmdb` (not YAML), `SloxyPaths.copyLegacyFileIfNeeded`/
`copyLegacyDirIfNeeded` do the equivalent: copy forward only if the new
location is empty and the old one isn't. For `GeoLite2-Country.mmdb`
specifically, this means an existing download is reused instead of
re-fetched; on a fresh install with nothing to copy forward, `CountryCheck`
still downloads it fresh into the new location, same as before.

**The log directory is the one exception to the `SloxyPaths` rule.** Log4j
parses `log4j2.xml` and opens the log file before any of our own Java code
runs, so the path can't be read from a `SloxyPaths` constant at runtime —
it's hardcoded directly in `waterfall-flamecord/src/main/resources/log4j2.xml`
(`Sloxy/logs/latest.log`), which replaces the original resource of the same
name bundled in the vendor jar. `SloxyPaths.LOGS` still exists as the
documented source of truth for any Java code that needs to know the log
directory, with a comment pointing at this file. This isn't a migration in
the same sense as the rest — Log4j's rolling-file appender just starts
writing to the new path; nothing needs to be copied forward, and old log
files under `./logs/` are simply left alone as history. (There's a second,
inactive legacy-compat config, `log4j2-bungee.xml`, that logs to a bare
`proxy.log.0` at the root — not a "logs directory" at all, and not the one
actually in use, so it was left untouched.)

This gives you all of the required properties for free, from mechanisms
that already existed:

- **Automatic, no manual step** — runs inside constructors that already run
  every boot.
- **Happens once** — once a key/file exists at the new location, it's never
  overwritten from the old one again.
- **Backups kept** — legacy files are never written to or deleted. They sit
  there, in their original form, for as long as you want to keep them.
- **Graceful if migration can't finish** — if writing the new file fails
  (disk full, permissions), the values are still correctly seeded in memory
  for that run from the old file; next boot just retries the write. The
  proxy never fails to start because of this.

## Left unchanged / not fabricated

- **Redis configuration, `locations.yml`** — don't exist anywhere in the
  codebase. No Redis integration or "locations" concept was ever part of
  FlameCord, so there was nothing to reorganize; fabricating empty
  scaffolding for them would just be misleading.
- **`icon` field** — config support only (`motd.yml` key +
  `FlameCordConfiguration.getIcon()` + the `icons/` folder). No
  favicon-loading/serving code was added — that's a new feature, not a
  layout change.
- **Countdowns** — not implemented, per instruction.
- **Permission nodes** (`flamecord.*`) and **`messages.yml` keys**
  (`flamecord_*`) — unchanged; see [REBRANDING.md](REBRANDING.md).
