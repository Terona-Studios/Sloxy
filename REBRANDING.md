# FlameCord → Sloxy rebranding

Branding-only pass over the reconstructed source (see the main
[README](README.md) for how that source was reconstructed). No packages,
public APIs, config formats, file layouts, or behavior were changed —
only text and identifiers that are visible to a server admin or player.

## Files modified

| File | What changed |
|---|---|
| `waterfall-bootstrap/src/main/java/net/md_5/bungee/Bootstrap.java` | Java-version-check error message: "FlameCord requires Java 17..." → "Sloxy requires..." |
| `waterfall-flamecord/.../antibot/LoggerWrapper.java` | Console prefix template rebuilt to the mandated `&5[&bSloxy&5]` (was `GRAY + "[" + RED + "FlameCord" + GRAY + "] "`, now `DARK_PURPLE + "[" + AQUA + "Sloxy" + DARK_PURPLE + "] "`). This is the prefix used on the majority of the proxy's own log lines. |
| `waterfall-flamecord/.../managers/UserWhitelistManager.java` | Two `logger.info`/`logger.warning` calls previously printed a plain, uncolored `[FlameCord]`; added a `LOG_PREFIX` constant using real `ChatColor` codes so console output now matches `&5[&bSloxy&5]` like everywhere else (previously these two lines were the odd ones out with no color at all). |
| `waterfall-flamecord/.../utils/IPUtils.java` | Same treatment: `[FlameCord]` → colored `[Sloxy]` prefix on the `InetAddress` lookup-failure warning. |
| `waterfall-flamecord/.../configuration/MessagesConfiguration.java` | Internal "translation key not found" warning: plain `[FlameCord]` → colored `[Sloxy]` prefix (same reasoning as above). `flamecord_help` command-list text: header "FLAMECORD {0} COMMANDS" → "SLOXY {0} COMMANDS", and every `/flamecord ...` usage example in that block → `/sloxy ...` ("Reloads FlameCord files" → "Reloads Sloxy files"). All 14 antibot kick-screen messages (`antibot_latency`, `antibot_accounts`, `antibot_fastchat`, `antibot_firewall`, `antibot_nickname`, `antibot_password`, `antibot_ratelimit`, `antibot_reconnect_message`, `antibot_country`, `antibot_proxy`, `antibot_lockdown`, `antibot_limbo_kick`, `antibot_limbo_high_latency`, `antibot_limbo_too_big_packet`) and the `antibot_stats` header: "&c&lFlameCord" → "&c&lSloxy". The two `antibot_notify_blocked_*` actionbar messages restyled to the mandated `&5[&bSloxy&5]` prefix (previously their own one-off `&e[FlameCord]` styling). `flamecord_firewall_help` usage hint: `/flamecord firewall ...` → `/sloxy firewall ...`. |
| `waterfall-flamecord/.../configuration/FlameCordConfiguration.java` | Default MOTD/sample-list text: "Default FlameCord server" → "Default Sloxy server" (the `flamecord.yml` filename mentioned in the same string was left as-is — see below). |
| `waterfall-flamecord/.../antibot/LimboFilter.java` | Background worker thread name format `"FlameCord-%d"` → `"Sloxy-%d"` (cosmetic — only visible in thread dumps/profilers). Filter-reload disconnect message: `§c[FlameCord] §aFilter reloading` → `§c[Sloxy] §a...`. |
| `waterfall-flamecord/.../commands/FlameCordCommand.java` | **Command rename**: `super("flamecord")` → `super("sloxy", null, "flamecord")` — `/sloxy` is now the primary command, `/flamecord` keeps working as a deprecated alias (same `Command` object, same `execute()`, so behavior is identical regardless of which name is used). Three hardcoded lockdown-subcommand hints: `/flamecord lockdown start/stop/clear` → `/sloxy lockdown ...`. |
| `waterfall-flamecord/.../commands/FlameCordWhitelistCommand.java` | Two usage-hint strings: `Usage: /flamecord whitelist ...` → `Usage: /sloxy whitelist ...`. |
| `pom.xml` (root) | `<name>` simplified to "Sloxy"; added a `<description>` noting the FlameCord/Waterfall lineage. |
| `waterfall-flamecord/pom.xml` | `<artifactId>` `waterfall-flamecord` → `waterfall-sloxy`; `<name>` → "Waterfall-Sloxy"; `<description>` reworded for Sloxy; added `<finalName>Waterfall-Sloxy</finalName>`. |
| `waterfall-bootstrap/pom.xml` | Added `<finalName>Sloxy</finalName>` — this is the module that produces the actual runnable jar (originally `FlameCord.jar` via the equivalent setting upstream), so the built artifact is now `Sloxy.jar`. |
| `README.md` (new) | Project overview, module layout, build instructions, and a note on why config paths/permissions weren't renamed. |
| `REBRANDING.md` (this file, new) | This summary. |

Module directory names (`waterfall-flamecord/`, `waterfall-bootstrap/`) and
Java package names (`dev._2lstudios.flamecord.*`, `com.arkflame.flamecord.*`)
were **not** changed — see below.

## Left unchanged, on purpose

**Java packages and class names** — `dev._2lstudios.flamecord.*`,
`com.arkflame.flamecord.*`, and the `FlameCord` class itself (used as
`FlameCord.getInstance()` in ~40 files). Renaming these is a structural
refactor, not a branding change, and was explicitly out of scope.

**Permission nodes** — `flamecord.reload`, `flamecord.whitelist`,
`flamecord.stats`, `flamecord.firewall`, `flamecord.accounts`,
`flamecord.lockdown`, `flamecord.notify`, `flamecord.bip`, `flamecord.bkick`,
`flamecord.bplugins`. Any server already running permission plugins
(LuckPerms, etc.) has these exact strings granted to groups/users; renaming
them would silently strip access on upgrade.

**`messages.yml` keys** — every `flamecord_*` key (`flamecord_reload`,
`flamecord_help`, `flamecord_nopermission`, `flamecord_bip*`, `flamecord_bkick*`,
`flamecord_bplugins*`, `flamecord_firewall*`, `flamecord_accounts*`,
`flamecord_lobby_*`, etc.) — only the *values* of these were rebranded where
they contained display text. The keys themselves are the on-disk config
schema; renaming them would orphan any admin's existing customized
`messages.yml` under the old key names.

**File and directory paths** — `./flamecord.yml`, `./modules.yml`,
`./messages.yml`, and the `flamecord/` data directory (`limbo-ips.txt`,
`limbo-names.txt`, `lockdown-ips.txt`, `lockdown-names.txt`,
`reconnect-ips.txt`, `reconnect-names.txt`), plus the `whitelist/` folder.
Renaming these breaks in-place upgrades — existing installs would lose their
config and firewall/whitelist state. The MOTD default string still says
"Edit on flamecord.yml" for the same reason: it's describing the real
filename, which hasn't moved.

**Linux `ipset`/`iptables` identifiers** (`FlameCord.java`, `AddressData.java`)
— the antibot firewall module creates/destroys a kernel ipset literally
named `flamecord` and references it in `iptables` rules. This is
self-consistent (created and destroyed by the same code path within one
run) but is host-level system state, not proxy-owned display text, so it
was left alone rather than guessed at. If you want this renamed too, it's a
safe, mechanical change (`flamecord` → `sloxy` in those 5 command strings)
— flagging it here because a host that upgrades in place could end up with
a stale, empty `flamecord` ipset left over from a previous run; harmless,
but worth a manual `ipset destroy flamecord` if it bothers you.

**Default contact email** — `flamecord@gmail.com` (`FlameCordConfiguration.java`,
the antibot-proxy-detection contact default). Left as-is rather than
inventing a `@sloxy` address that doesn't exist. Update this to a real
address you control if you want it to mean anything.

**External links** — `discord.gg/gF36AT3` (in all 14 kick-screen messages)
and `https://flamecord.com` (in the `/sloxy help` output). Same reasoning:
these point to FlameCord's actual community/site, and fabricating a
`sloxy`-branded replacement would be actively wrong. Replace them once you
have real destinations.

## Verification

`mvn clean compile` — `BUILD SUCCESS` on both modules after every change
in this pass (see the root `pom.xml` / module poms). No decompiler
artifacts, no behavior changes: every edit is either a string literal, a
`super(...)` call's arguments, or `pom.xml` metadata.
