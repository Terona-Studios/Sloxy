# Sloxy

Sloxy is a Minecraft proxy fork with built-in anti-bot and security tooling,
forked from [FlameCord](https://flamecord.com), which is itself a fork of
[Waterfall](https://github.com/PaperMC/Waterfall) (a BungeeCord fork).

This repository is a from-source reconstruction of the FlameCord codebase,
rebranded to Sloxy. It preserves FlameCord's package layout, configuration
format, and behavior exactly — only user-facing branding (console output,
commands, version strings, project metadata) has changed. See
[REBRANDING.md](REBRANDING.md) for the full list of what changed and what was
deliberately left alone for compatibility.

## Modules

- **`waterfall-flamecord`** (artifact `waterfall-sloxy`) — the proxy addon
  itself: anti-bot checks, whitelist/firewall management, the `/sloxy`
  command, config loading (including the patched
  `io.github.waterfallmc.waterfall.conf.WaterfallConfiguration`), and
  `SloxyPaths`/`SloxyVersion`. Java packages remain
  `dev._2lstudios.flamecord.*` and `com.arkflame.flamecord.*` — renaming
  them would be a structural change, not a branding one, so package names
  were left untouched.
- **`waterfall-bootstrap`** — the proxy's entry point (`net.md_5.bungee.Bootstrap`),
  patched for the Java-version-check message shown before the JVM can even
  load the rest of the proxy, and the module that shades everything
  (itself + `waterfall-sloxy` + `sloxy-vendor`) into the runnable
  `server.jar`.

## Building

```bash
mvn clean package
```

Produces **`waterfall-bootstrap/target/server.jar`** — a self-contained,
runnable uber jar.

Both modules compile against `dev._2lstudios:sloxy-vendor`, a local artifact
vendored in [`local-repo/`](local-repo/README.md) containing the exact
original bytecode of everything this fork depends on but doesn't own
(Waterfall core, Netty, Guava, etc.). No network access or manual setup step
is required for that part — see that README for why it exists instead of a
normal Maven dependency on upstream Waterfall. (`mvn package` itself does
need network access the first time, to fetch the shade plugin and its
log4j2-cachefile-transformer dependency from Maven Central.)

## Configuration

See [CONFIG.md](CONFIG.md) for the on-disk layout (`Sloxy/config.yml`,
`Sloxy/security.yml`, `Sloxy/motd.yml`, etc.), how existing FlameCord
installs migrate into it automatically on first boot, and what was
deliberately left where it was (permission nodes, message keys, root
`config.yml`).

## Commands

`/sloxy` is the canonical command; `/flamecord` still works as a deprecated
alias so existing scripts, macros, and muscle memory keep working.
