# local-repo

This is a file-based Maven repository, vendored into the project so the build is
reproducible without any manual setup step or reliance on external SNAPSHOT
artifacts drifting out from under us.

## What's in here and why

`dev._2lstudios:sloxy-vendor:26.1-R0.1-SNAPSHOT` is the **original `FlameCord.jar`**
with three things removed:

- `dev/_2lstudios/flamecord/**`
- `com/arkflame/flamecord/**`
- `net/md_5/bungee/Bootstrap.class`

Those three are the only parts of the jar that were ever FlameCord's own code (the
rest is Waterfall core, Netty, Guava, MySQL Connector/J, Log4j, jline, etc. — a
normal shaded uber-jar). They've been decompiled with Vineflower and now live as
real source under `waterfall-flamecord/src` and `waterfall-bootstrap/src`.

Everything else — the exact bytecode of Waterfall core and every third-party
library — is vendored here untouched, and both modules depend on it at
`provided` scope for compilation.

### Why not just depend on the real `io.github.waterfallmc` artifacts?

That was the first approach tried. It doesn't work: the jar's manifest pins
`Implementation-Version: git:Waterfall-Bootstrap:26.1-R0.1-SNAPSHOT:1ae5ea0`, but
`26.1-R0.1-SNAPSHOT` is a rolling Maven SNAPSHOT — what's published under that
version string today on `repo.papermc.io` is a *later* commit than the one this
jar was built from. Confirmed in practice: the currently-published
`waterfall-chat` no longer has `net.md_5.bungee.chat.ComponentSerializer`, which
FlameCord's code calls directly. Depending on "latest 26.1-R0.1-SNAPSHOT" would
silently compile against a different, incompatible API surface.

Vendoring the exact original bytecode sidesteps that entirely: whatever API
FlameCord's decompiled source calls, it's guaranteed to exist, because it's the
literal dependency closure that produced the jar we started from.

## Regenerating sloxy-vendor

If `FlameCord.jar` changes, rebuild the vendor artifact:

```bash
mkdir /tmp/vendor && cd /tmp/vendor
jar xf /path/to/FlameCord.jar
rm -rf dev/_2lstudios/flamecord com/arkflame/flamecord net/md_5/bungee/Bootstrap.class
jar cf sloxy-vendor.jar .
```

Then copy `sloxy-vendor.jar` here as
`dev/_2lstudios/sloxy-vendor/26.1-R0.1-SNAPSHOT/sloxy-vendor-26.1-R0.1-SNAPSHOT.jar`
(bump the version if appropriate), alongside a matching minimal `.pom` (see the
existing one for the format — no parent, no dependencies, just coordinates).

## Caveat

This makes `mvn compile` and further source-level edits fully reliable, but it
means the *rest* of the eventually-packaged jar (everything outside the
flamecord/bootstrap sources) will come from this vendored snapshot rather than
being independently rebuilt from Waterfall's own source. That's intentional —
we were never supposed to touch that code — but it's worth knowing this project
does not (and cannot, without the real Waterfall source tree) rebuild Waterfall
itself from scratch.
